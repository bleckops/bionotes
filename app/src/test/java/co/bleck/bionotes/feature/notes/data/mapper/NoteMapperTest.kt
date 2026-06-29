package co.bleck.bionotes.feature.notes.data.mapper

import co.bleck.bionotes.feature.notes.data.local.NoteEntity
import co.bleck.bionotes.feature.notes.domain.model.Note
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteMapperTest {
    @Test
    fun entityToDomainMapsAllFields() {
        val entity = NoteEntity(
            id = 42,
            title = "Title",
            content = "Content",
            isFavorite = true,
            isProtected = true,
            drawingPath = "notes/42/drawing.png",
            imagePath = "notes/42/image.jpg",
            createdAt = 100,
            updatedAt = 200
        )

        val note = entity.toDomain()

        assertEquals(
            Note(
                id = 42,
                title = "Title",
                content = "Content",
                isFavorite = true,
                isProtected = true,
                drawingPath = "notes/42/drawing.png",
                imagePath = "notes/42/image.jpg",
                createdAt = 100,
                updatedAt = 200
            ),
            note
        )
    }

    @Test
    fun domainToEntityMapsAllFields() {
        val note = Note(
            id = 7,
            title = "Mapped",
            content = "Body",
            isFavorite = false,
            isProtected = true,
            drawingPath = null,
            imagePath = "notes/7/image.jpg",
            createdAt = 300,
            updatedAt = 400
        )

        val entity = note.toEntity()

        assertEquals(
            NoteEntity(
                id = 7,
                title = "Mapped",
                content = "Body",
                isFavorite = false,
                isProtected = true,
                drawingPath = null,
                imagePath = "notes/7/image.jpg",
                createdAt = 300,
                updatedAt = 400
            ),
            entity
        )
    }
}
