package co.bleck.bionotes.feature.notes.presentation.detail

import app.cash.turbine.test
import co.bleck.bionotes.core.testing.MainDispatcherRule
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import co.bleck.bionotes.feature.notes.domain.usecase.DeleteNoteUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.GetNoteByIdUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.SaveNoteUseCase
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthPurpose
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthResult
import co.bleck.bionotes.feature.security.domain.repository.BiometricAuthRepository
import co.bleck.bionotes.feature.security.domain.usecase.CheckBiometricAvailabilityUseCase
import co.bleck.bionotes.R
import co.bleck.bionotes.navigation.NoteDetailDestination
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import androidx.lifecycle.SavedStateHandle

class NoteDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val noteRepository = mockk<NoteRepository>()
    private val biometricRepository = mockk<BiometricAuthRepository>()

    @Test
    fun newNoteStartsUnlocked() {
        val viewModel = createViewModel(noteId = -1)

        val state = viewModel.uiState.value

        assertTrue(state.isNew)
        assertTrue(state.isBiometricUnlocked)
    }

    @Test
    fun loadExistingNotePopulatesState() = runTest {
        coEvery { noteRepository.getNoteById(3) } returns note(id = 3, title = "Loaded", content = "Body")

        val viewModel = createViewModel(noteId = 3)

        assertEquals("Loaded", viewModel.uiState.value.title)
        assertEquals("Body", viewModel.uiState.value.content)
        assertFalse(viewModel.uiState.value.isNew)
    }

    @Test
    fun loadProtectedNoteRequestsUnlock() = runTest {
        coEvery { noteRepository.getNoteById(9) } returns note(id = 9, isProtected = true)
        every { biometricRepository.isBiometricAvailable() } returns true

        val viewModel = createViewModel(noteId = 9)

        viewModel.biometricEffects.test {
            val effect = awaitItem() as BiometricAuthEffect.ShowPrompt

            assertEquals(BiometricAuthPurpose.UnlockNote, effect.purpose)
            assertEquals(R.string.unlock_note, effect.titleRes)
            assertTrue(effect.navigateBackOnCancel)
        }
    }

    @Test
    fun titleAndContentChangesUpdateState() {
        val viewModel = createViewModel(noteId = -1)

        viewModel.onTitleChange("Title")
        viewModel.onContentChange("Content")

        assertEquals("Title", viewModel.uiState.value.title)
        assertEquals("Content", viewModel.uiState.value.content)
    }

    @Test
    fun saveWithBlankTitleDoesNothing() = runTest {
        val viewModel = createViewModel(noteId = -1)

        viewModel.onSave(drawingBytes = null)

        coVerify(exactly = 0) { noteRepository.saveNote(any(), any()) }
    }

    @Test
    fun saveWithValidTitleSavesTrimmedNoteAndEmitsSavedEvent() = runTest {
        coEvery { noteRepository.saveNote(any(), any()) } returns 22
        val viewModel = createViewModel(noteId = -1)
        viewModel.onTitleChange("  Saved title  ")
        viewModel.onContentChange("  Saved body  ")

        viewModel.events.test {
            viewModel.onSave(drawingBytes = null)

            assertEquals(NoteDetailEvent.Saved, awaitItem())
            coVerify {
                noteRepository.saveNote(
                    match { it.title == "Saved title" && it.content == "Saved body" },
                    match { it.keepDrawing.not() && it.keepImage.not() }
                )
            }
        }
    }

    @Test
    fun successfulUnlockMarksNoteUnlocked() {
        val viewModel = createViewModel(noteId = -1)
        viewModel.onProtectedToggle()
        viewModel.onBiometricResult(
            purpose = BiometricAuthPurpose.UnlockNote,
            result = BiometricAuthResult.Success,
            navigateBackOnCancel = true
        )

        assertTrue(viewModel.uiState.value.isBiometricUnlocked)
    }

    @Test
    fun cancelledBiometricFailureCanNavigateBack() = runTest {
        val viewModel = createViewModel(noteId = -1)

        viewModel.biometricEffects.test {
            viewModel.onBiometricResult(
                purpose = BiometricAuthPurpose.UnlockNote,
                result = BiometricAuthResult.Failure(isCancellation = true),
                navigateBackOnCancel = true
            )

            assertEquals(BiometricAuthEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun deleteExistingNoteDeletesAndEmitsDeletedEvent() = runTest {
        coEvery { noteRepository.getNoteById(5) } returns note(id = 5)
        coJustRun { noteRepository.deleteNote(5) }
        val viewModel = createViewModel(noteId = 5)

        viewModel.events.test {
            viewModel.onDelete()

            assertEquals(NoteDetailEvent.Deleted, awaitItem())
            coVerify { noteRepository.deleteNote(5) }
        }
    }

    private fun createViewModel(noteId: Long): NoteDetailViewModel {
        every { biometricRepository.isBiometricAvailable() } returns true
        return NoteDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NoteDetailDestination.ARG_NOTE_ID to noteId)),
            checkBiometricAvailabilityUseCase = CheckBiometricAvailabilityUseCase(biometricRepository),
            getNoteByIdUseCase = GetNoteByIdUseCase(noteRepository),
            saveNoteUseCase = SaveNoteUseCase(noteRepository),
            deleteNoteUseCase = DeleteNoteUseCase(noteRepository)
        )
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
}
