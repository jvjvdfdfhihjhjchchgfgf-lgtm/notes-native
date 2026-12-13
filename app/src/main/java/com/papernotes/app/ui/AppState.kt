package com.papernotes.app.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.papernotes.app.data.FakeNotes
import com.papernotes.app.data.Note

sealed interface Screen {
    data object Home : Screen
    data class Detail(val id: Long) : Screen
    data class Editor(val id: Long?) : Screen
    data object Search : Screen
    data object Archive : Screen
}

/** 批量操作类型，先弹确认再执行。 */
enum class BatchAction { Pin, Archive, Delete }

/** 应用状态机 + 内存数据源。0.4.0 会换成 ViewModel + Room Flow。 */
class AppState {
    var screen: Screen by mutableStateOf(Screen.Home)
    val notes = mutableStateListOf<Note>().apply { addAll(FakeNotes.all) }
    var selectionMode: Boolean by mutableStateOf(false)
    val selected = mutableStateListOf<Long>()
    var justDeleted: List<Note> by mutableStateOf(emptyList())
    var showMotionSettings: Boolean by mutableStateOf(false)

    /** 批量操作的待确认动作；非空时显示确认弹窗。 */
    var pendingAction: BatchAction? by mutableStateOf(null)

    /** 首页离开时的滚动位置，返回时恢复。 */
    var homeScrollIndex by mutableStateOf(0)

    /** 卡片在窗口内的位置，供详情页做纸张 morph（自实现，替代共享元素 API）。 */
    val cardBounds = mutableStateMapOf<Long, Rect>()

    fun openDetail(id: Long) { screen = Screen.Detail(id) }

    fun delete(id: Long) {
        val note = notes.firstOrNull { it.id == id } ?: return
        notes.remove(note)
        justDeleted = (justDeleted + note).takeLast(8)
        selectionMode = false
        selected.clear()
        screen = Screen.Home
    }

    fun undoDelete() {
        notes.addAll(0, justDeleted)
        justDeleted = emptyList()
    }

    fun dismissUndo() {
        justDeleted = emptyList()
    }

    fun archive(id: Long) {
        val i = notes.indexOfFirst { it.id == id }
        if (i >= 0) notes[i] = notes[i].copy(archived = true)
    }

    fun togglePin(id: Long) {
        val i = notes.indexOfFirst { it.id == id }
        if (i >= 0) notes[i] = notes[i].copy(pinned = !notes[i].pinned)
    }

    fun saveNote(title: String, body: String, pinned: Boolean, archived: Boolean, id: Long?) {
        if (id == null) {
            val newId = (notes.maxOfOrNull { it.id } ?: 0L) + 1
            notes.add(0, Note(newId, title.ifBlank { "无题" }, body, pinned, archived, System.currentTimeMillis(), System.currentTimeMillis()))
        } else {
            val i = notes.indexOfFirst { it.id == id }
            if (i >= 0) notes[i] = notes[i].copy(title = title.ifBlank { "无题" }, body = body, pinned = pinned, archived = archived, updatedAt = System.currentTimeMillis())
        }
        screen = Screen.Detail(id ?: notes.first().id)
    }

    fun noteById(id: Long): Note? = notes.firstOrNull { it.id == id }

    fun exitSelection() {
        selectionMode = false
        selected.clear()
    }

    fun pinSelected() {
        val ids = selected.toList()
        if (ids.isEmpty()) return
        val allPinned = ids.all { id -> notes.firstOrNull { it.id == id }?.pinned == true }
        for (i in notes.indices) {
            val n = notes[i]
            if (n.id in ids) notes[i] = n.copy(pinned = !allPinned)
        }
        exitSelection()
    }

    fun archiveSelected() {
        val ids = selected.toList()
        if (ids.isEmpty()) return
        for (i in notes.indices) {
            val n = notes[i]
            if (n.id in ids) notes[i] = n.copy(archived = true)
        }
        exitSelection()
    }

    fun deleteSelected() {
        val ids = selected.toSet()
        val removed = notes.filter { it.id in ids }
        if (removed.isEmpty()) return
        notes.removeAll { it.id in ids }
        justDeleted = (justDeleted + removed).takeLast(8)
        exitSelection()
    }

    fun applyBatch(action: BatchAction) {
        when (action) {
            BatchAction.Pin -> pinSelected()
            BatchAction.Archive -> archiveSelected()
            BatchAction.Delete -> deleteSelected()
        }
        pendingAction = null
    }
}
