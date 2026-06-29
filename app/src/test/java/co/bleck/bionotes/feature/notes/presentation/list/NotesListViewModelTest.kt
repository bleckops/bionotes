package co.bleck.bionotes.feature.notes.presentation.list

import app.cash.turbine.test
import co.bleck.bionotes.core.testing.MainDispatcherRule
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import co.bleck.bionotes.feature.notes.domain.usecase.DeleteNoteUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.GetNotesUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.ToggleFavoriteUseCase
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NotesListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val noteRepository = mockk<NoteRepository>()

    @Test
    fun notesFlowMapsToLoadedUiState() = runTest {
        val note = note(id = 1, title = "First")
        every { noteRepository.getNotes() } returns flowOf(listOf(note))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(NotesListUiState(notes = listOf(note), isLoading = false), awaitItem())
        }
    }

    @Test
    fun deleteNoteInvokesUseCase() = runTest {
        every { noteRepository.getNotes() } returns flowOf(emptyList())
        coJustRun { noteRepository.deleteNote(4) }
        val viewModel = createViewModel()

        viewModel.onDeleteNote(4)

        coVerify { noteRepository.deleteNote(4) }
    }

    @Test
    fun toggleFavoriteInvokesUseCase() = runTest {
        every { noteRepository.getNotes() } returns flowOf(emptyList())
        coJustRun { noteRepository.toggleFavorite(8, true) }
        val viewModel = createViewModel()

        viewModel.onToggleFavorite(id = 8, isFavorite = true)

        coVerify { noteRepository.toggleFavorite(8, true) }
    }

    private fun createViewModel(): NotesListViewModel = NotesListViewModel(
        getNotesUseCase = GetNotesUseCase(noteRepository),
        deleteNoteUseCase = DeleteNoteUseCase(noteRepository),
        toggleFavoriteUseCase = ToggleFavoriteUseCase(noteRepository)
    )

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
