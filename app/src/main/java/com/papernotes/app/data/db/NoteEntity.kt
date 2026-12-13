package com.papernotes.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.papernotes.app.data.Note

/** Room 实体：笔记持久化表。 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val pinned: Boolean,
    val archived: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

fun NoteEntity.toDomain(): Note = Note(id, title, body, pinned, archived, createdAt, updatedAt)

fun Note.toEntity(): NoteEntity = NoteEntity(id, title, body, pinned, archived, createdAt, updatedAt)
