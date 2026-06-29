package co.bleck.bionotes.feature.notes.data.repository

import co.bleck.bionotes.feature.notes.data.local.NoteDao
import co.bleck.bionotes.feature.notes.data.local.NoteAttachmentStorage
import co.bleck.bionotes.feature.notes.data.mapper.toDomain
import co.bleck.bionotes.feature.notes.data.mapper.toEntity
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao,
    private val attachmentStorage: NoteAttachmentStorage
) : NoteRepository {

    override fun getNotes(): Flow<List<Note>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): Note? =
        dao.getById(id)?.toDomain()

    override suspend fun saveNote(note: Note, attachmentPayload: NoteAttachmentPayload): Long {
        val now = System.currentTimeMillis()
        val savedId = if (note.id == 0L) {
            dao.insert(note.copy(createdAt = now, updatedAt = now).toEntity())
        } else {
            dao.update(note.copy(updatedAt = now).toEntity())
            note.id
        }

        var drawingPath = note.drawingPath
        var imagePath = note.imagePath

        if (attachmentPayload.keepDrawing) {
            if (attachmentPayload.drawingBytes != null) {
                drawingPath = attachmentStorage.saveDrawing(savedId, attachmentPayload.drawingBytes)
            }
        } else if (drawingPath != null) {
            attachmentStorage.deleteDrawing(savedId)
            drawingPath = null
        }

        if (attachmentPayload.keepImage) {
            if (attachmentPayload.imageBytes != null) {
                imagePath = attachmentStorage.saveImage(savedId, attachmentPayload.imageBytes)
            }
        } else if (imagePath != null) {
            attachmentStorage.deleteImage(savedId)
            imagePath = null
        }

        if (drawingPath != note.drawingPath || imagePath != note.imagePath) {
            dao.update(
                note.copy(
                    id = savedId,
                    drawingPath = drawingPath,
                    imagePath = imagePath,
                    updatedAt = System.currentTimeMillis()
                ).toEntity()
            )
        }

        return savedId
    }

    override suspend fun deleteNote(id: Long) {
        dao.deleteById(id)
        attachmentStorage.deleteAttachments(id)
    }

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }
}
