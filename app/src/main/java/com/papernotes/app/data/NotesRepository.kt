package com.papernotes.app.data

import com.papernotes.app.data.db.NoteDao
import com.papernotes.app.data.db.toDomain
import com.papernotes.app.data.db.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 笔记仓库：Room 读写 + 首次启动示例数据。 */
class NotesRepository(private val dao: NoteDao) {

    fun observeNotes(): Flow<List<Note>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun search(q: String): List<Note> =
        dao.search(q).map { it.toDomain() }

    suspend fun insert(note: Note): Long = dao.upsert(note.toEntity())

    suspend fun update(note: Note) {
        dao.upsert(note.toEntity())
    }

    suspend fun delete(id: Long) {
        dao.delete(id)
    }

    suspend fun deleteByIds(ids: List<Long>) {
        dao.deleteByIds(ids)
    }

    suspend fun insertAll(notes: List<Note>) {
        dao.upsertAll(notes.map { it.toEntity() })
    }

    suspend fun setPinned(ids: List<Long>, pinned: Boolean) {
        dao.setPinned(ids, pinned)
    }

    suspend fun setArchived(ids: List<Long>, archived: Boolean) {
        dao.setArchived(ids, archived)
    }

    /** 首次启动时写入示例笔记，之后不再插入。 */
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.upsertAll(FakeNotes.all.map { it.toEntity() })
        }
    }
}
