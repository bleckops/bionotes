package co.bleck.bionotes.feature.notes.data.repository

import co.bleck.bionotes.feature.notes.data.local.NoteAttachmentStorage
import co.bleck.bionotes.feature.notes.data.local.NoteDao
import co.bleck.bionotes.feature.notes.data.local.NoteEntity
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteRepositoryImplTest {
    private val dao = mockk<NoteDao>()
    private val attachmentStorage = mockk<NoteAttachmentStorage>()
    private val repository = NoteRepositoryImpl(dao, attachmentStorage)

    @Test
    fun getNotesMapsEntitiesToDomainNotes() = runTest {
        every { dao.getAll() } returns flowOf(listOf(noteEntity(id = 1, title = "Stored")))

        val notes = repository.getNotes().first()

        assertEquals(listOf(note(id = 1, title = "Stored")), notes)
    }

    @Test
    fun getNoteByIdReturnsMappedNote() = runTest {
        coEvery { dao.getById(4) } returns noteEntity(id = 4, title = "Found")

        assertEquals(note(id = 4, title = "Found"), repository.getNoteById(4))
    }

    @Test
    fun saveNoteInsertsNewNoteAndReturnsGeneratedId() = runTest {
        coEvery { dao.insert(match { it.id == 0L && it.title == "New" && it.createdAt > 0L }) } returns 9

        val id = repository.saveNote(
            note = note(title = "New"),
            attachmentPayload = NoteAttachmentPayload()
        )

        assertEquals(9, id)
        coVerify(exactly = 1) { dao.insert(any()) }
        coVerify(exactly = 0) { dao.update(any()) }
    }

    @Test
    fun saveNoteUpdatesExistingNoteAndReturnsExistingId() = runTest {
        coJustRun { dao.update(match { it.id == 12L && it.title == "Existing" && it.updatedAt > 0L }) }

        val id = repository.saveNote(
            note = note(id = 12, title = "Existing"),
            attachmentPayload = NoteAttachmentPayload()
        )

        assertEquals(12, id)
        coVerify(exactly = 1) { dao.update(any()) }
    }

    @Test
    fun saveNoteStoresDrawingAndPersistsUpdatedPath() = runTest {
        val drawingBytes = byteArrayOf(1, 2, 3)
        coEvery { dao.insert(any()) } returns 15
        coJustRun { dao.update(match { it.id == 15L && it.drawingPath == "notes/15/drawing.png" }) }
        every { attachmentStorage.saveDrawing(15, drawingBytes) } returns "notes/15/drawing.png"

        val id = repository.saveNote(
            note = note(title = "With drawing"),
            attachmentPayload = NoteAttachmentPayload(
                drawingBytes = drawingBytes,
                keepDrawing = true
            )
        )

        assertEquals(15, id)
        verify { attachmentStorage.saveDrawing(15, drawingBytes) }
        coVerify { dao.update(match { it.drawingPath == "notes/15/drawing.png" }) }
    }

    @Test
    fun saveNoteDeletesDrawingWhenItIsNotKept() = runTest {
        coJustRun { dao.update(any()) }
        every { attachmentStorage.deleteDrawing(8) } just runs

        repository.saveNote(
            note = note(id = 8, drawingPath = "notes/8/drawing.png"),
            attachmentPayload = NoteAttachmentPayload(keepDrawing = false)
        )

        verify { attachmentStorage.deleteDrawing(8) }
        coVerify { dao.update(match { it.id == 8L && it.drawingPath == null }) }
    }

    @Test
    fun saveNoteStoresImageAndPersistsUpdatedPath() = runTest {
        val imageBytes = byteArrayOf(4, 5, 6)
        coEvery { dao.insert(any()) } returns 20
        coJustRun { dao.update(match { it.id == 20L && it.imagePath == "notes/20/image.jpg" }) }
        every { attachmentStorage.saveImage(20, imageBytes) } returns "notes/20/image.jpg"

        repository.saveNote(
            note = note(title = "With image"),
            attachmentPayload = NoteAttachmentPayload(
                imageBytes = imageBytes,
                keepImage = true
            )
        )

        verify { attachmentStorage.saveImage(20, imageBytes) }
        coVerify { dao.update(match { it.imagePath == "notes/20/image.jpg" }) }
    }

    @Test
    fun saveNoteDeletesImageWhenItIsNotKept() = runTest {
        coJustRun { dao.update(any()) }
        every { attachmentStorage.deleteImage(11) } just runs

        repository.saveNote(
            note = note(id = 11, imagePath = "notes/11/image.jpg"),
            attachmentPayload = NoteAttachmentPayload(keepImage = false)
        )

        verify { attachmentStorage.deleteImage(11) }
        coVerify { dao.update(match { it.id == 11L && it.imagePath == null }) }
    }

    @Test
    fun deleteNoteDeletesRowAndAttachments() = runTest {
        coJustRun { dao.deleteById(6) }
        every { attachmentStorage.deleteAttachments(6) } just runs

        repository.deleteNote(6)

        coVerify { dao.deleteById(6) }
        verify { attachmentStorage.deleteAttachments(6) }
    }

    @Test
    fun toggleFavoriteDelegatesToDao() = runTest {
        coJustRun { dao.updateFavorite(3, true) }

        repository.toggleFavorite(id = 3, isFavorite = true)

        coVerify { dao.updateFavorite(3, true) }
    }

    private fun note(
        id: Long = 0,
        title: String = "Title",
        content: String = "Content",
        isFavorite: Boolean = false,
        isProtected: Boolean = false,
        drawingPath: String? = null,
        imagePath: String? = null,
        createdAt: Long = 100,
        updatedAt: Long = 200
    ) = Note(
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

    private fun noteEntity(
        id: Long = 0,
        title: String = "Title",
        content: String = "Content",
        isFavorite: Boolean = false,
        isProtected: Boolean = false,
        drawingPath: String? = null,
        imagePath: String? = null,
        createdAt: Long = 100,
        updatedAt: Long = 200
    ) = NoteEntity(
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
}
