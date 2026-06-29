package co.bleck.bionotes.feature.notes.domain.repository

import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun saveNote(note: Note, attachmentPayload: NoteAttachmentPayload = NoteAttachmentPayload()): Long
    suspend fun deleteNote(id: Long)
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)
}
