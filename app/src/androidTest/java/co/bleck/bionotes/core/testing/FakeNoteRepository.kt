package co.bleck.bionotes.core.testing

import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNoteRepository(
    initialNotes: List<Note> = emptyList()
) : NoteRepository {
    private val notes = MutableStateFlow(initialNotes)

    val savedNotes = mutableListOf<Note>()
    val deletedIds = mutableListOf<Long>()
    val favoriteUpdates = mutableListOf<Pair<Long, Boolean>>()

    override fun getNotes(): Flow<List<Note>> = notes

    override suspend fun getNoteById(id: Long): Note? = notes.value.firstOrNull { it.id == id }

    override suspend fun saveNote(note: Note, attachmentPayload: NoteAttachmentPayload): Long {
        savedNotes += note
        return if (note.id == 0L) 1L else note.id
    }

    override suspend fun deleteNote(id: Long) {
        deletedIds += id
    }

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        favoriteUpdates += id to isFavorite
    }
}
