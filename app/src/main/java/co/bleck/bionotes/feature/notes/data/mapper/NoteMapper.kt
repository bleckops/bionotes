package co.bleck.bionotes.feature.notes.data.mapper

import co.bleck.bionotes.feature.notes.data.local.NoteEntity
import co.bleck.bionotes.feature.notes.domain.model.Note

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    isFavorite = isFavorite,
    isProtected = isProtected,
    drawingPath = drawingPath,
    imagePath = imagePath,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    content = content,
    isFavorite = isFavorite,
    isProtected = isProtected,
    drawingPath = drawingPath,
    imagePath = imagePath,
    createdAt = createdAt,
    updatedAt = updatedAt
)
