package com.papernotes.app.ui

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.papernotes.app.data.Note
import com.papernotes.app.data.NotesRepository
import com.papernotes.app.data.db.PaperNotesDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data class Detail(val id: Long) : Screen
    data class Editor(val id: Long?) : Screen
    data object Search : Screen
    data object Archive : Screen
}

/** 批量操作类型，先弹确认再执行。 */
enum class BatchAction { Pin, Archive, Delete }

/** UI 状态机 + Room 仓库。0.4.0 起数据落盘，Flow 驱动列表。 */
class AppState(context: Context) {
    private val repo = NotesRepository(PaperNotesDatabase.get(context).noteDao())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    var screen: Screen by mutableStateOf(Screen.Home)
    val notes = mutableStateListOf<Note>()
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

    init {
        scope.launch {
            repo.seedIfEmpty()
            repo.observeNotes().collect { list ->
                notes.clear()
                notes.addAll(list)
            }
        }
    }

    fun openDetail(id: Long) { screen = Screen.Detail(id) }

    fun delete(id: Long) {
        val note = notes.firstOrNull { it.id == id } ?: return
        scope.launch { repo.delete(id) }
        justDeleted = (justDeleted + note).takeLast(8)
        selectionMode = false
        selected.clear()
        screen = Screen.Home
    }

    fun undoDelete() {
        val restore = justDeleted
        if (restore.isEmpty()) return
        justDeleted = emptyList()
        scope.launch { repo.insertAll(restore) }
    }

    fun dismissUndo() {
        justDeleted = emptyList()
    }

    fun archive(id: Long) {
        scope.launch { repo.setArchived(listOf(id), true) }
    }

    fun unarchive(id: Long) {
        scope.launch { repo.setArchived(listOf(id), false) }
    }

    fun togglePin(id: Long) {
        val note = notes.firstOrNull { it.id == id } ?: return
        scope.launch { repo.setPinned(listOf(id), !note.pinned) }
    }

    /** 编辑器显式保存：新建后跳转详情，编辑后留在详情。 */
    fun saveNote(title: String, body: String, pinned: Boolean, archived: Boolean, id: Long?) {
        val now = System.currentTimeMillis()
        val cleanTitle = title.ifBlank { "无题" }
        if (id == null) {
            val note = Note(0, cleanTitle, body, pinned, archived, now, now)
            scope.launch {
                val newId = repo.insert(note)
                screen = Screen.Detail(newId)
            }
        } else {
            val existing = notes.firstOrNull { it.id == id } ?: return
            val updated = existing.copy(
                title = cleanTitle,
                body = body,
                pinned = pinned,
                archived = archived,
                updatedAt = now,
            )
            scope.launch {
                repo.update(updated)
                screen = Screen.Detail(id)
            }
        }
    }

    /** 自动保存：只更新内容，不跳转页面。 */
    fun updateNote(id: Long, title: String, body: String, pinned: Boolean, archived: Boolean) {
        val existing = notes.firstOrNull { it.id == id } ?: return
        val updated = existing.copy(
            title = title.ifBlank { "无题" },
            body = body,
            pinned = pinned,
            archived = archived,
            updatedAt = System.currentTimeMillis(),
        )
        scope.launch { repo.update(updated) }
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
        scope.launch { repo.setPinned(ids, !allPinned) }
        exitSelection()
    }

    fun archiveSelected() {
        val ids = selected.toList()
        if (ids.isEmpty()) return
        scope.launch { repo.setArchived(ids, true) }
        exitSelection()
    }

    fun deleteSelected() {
        val ids = selected.toList()
        val removed = notes.filter { it.id in ids }
        if (removed.isEmpty()) return
        scope.launch { repo.deleteByIds(ids) }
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
