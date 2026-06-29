package co.bleck.bionotes.feature.notes.presentation.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import co.bleck.bionotes.core.testing.BionotesTestTags
import co.bleck.bionotes.core.testing.FakeNoteRepository
import co.bleck.bionotes.core.ui.theme.BionotesTheme
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.usecase.DeleteNoteUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.GetNotesUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.ToggleFavoriteUseCase
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotesListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyStateIsDisplayedWhenThereAreNoNotes() {
        setContent()

        composeRule.onNodeWithTag(BionotesTestTags.NotesEmptyState).assertIsDisplayed()
        composeRule.onNodeWithText("Aún no hay notas").assertIsDisplayed()
    }

    @Test
    fun populatedListDisplaysNoteCard() {
        val note = note(id = 7, title = "Visible note")

        setContent(notes = listOf(note))

        composeRule.onNodeWithTag(BionotesTestTags.noteCard(7)).assertIsDisplayed()
        composeRule.onNodeWithText("Visible note").assertIsDisplayed()
    }

    @Test
    fun fabClickInvokesAddNoteCallback() {
        var addClicked = false
        setContent(onAddNote = { addClicked = true })

        composeRule.onNodeWithTag(BionotesTestTags.AddNoteFab).performClick()

        composeRule.runOnIdle {
            assertTrue(addClicked)
        }
    }

    private fun setContent(
        notes: List<Note> = emptyList(),
        onAddNote: () -> Unit = {},
        onNoteClick: (Long) -> Unit = {}
    ) {
        val repository = FakeNoteRepository(notes)
        val viewModel = NotesListViewModel(
            getNotesUseCase = GetNotesUseCase(repository),
            deleteNoteUseCase = DeleteNoteUseCase(repository),
            toggleFavoriteUseCase = ToggleFavoriteUseCase(repository)
        )

        composeRule.setContent {
            BionotesTheme {
                NotesListScreen(
                    onAddNote = onAddNote,
                    onNoteClick = onNoteClick,
                    viewModel = viewModel
                )
            }
        }
    }

    private fun note(
        id: Long,
        title: String,
        content: String = "Content",
        createdAt: Long = 100,
        updatedAt: Long = 200
    ) = Note(
        id = id,
        title = title,
        content = content,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
