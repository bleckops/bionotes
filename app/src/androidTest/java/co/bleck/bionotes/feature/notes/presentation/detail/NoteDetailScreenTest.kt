package co.bleck.bionotes.feature.notes.presentation.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import co.bleck.bionotes.core.testing.BionotesTestTags
import co.bleck.bionotes.core.testing.FakeNoteRepository
import co.bleck.bionotes.core.ui.theme.BionotesTheme
import co.bleck.bionotes.feature.notes.domain.usecase.DeleteNoteUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.GetNoteByIdUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.SaveNoteUseCase
import co.bleck.bionotes.feature.security.domain.repository.BiometricAuthRepository
import co.bleck.bionotes.feature.security.domain.usecase.CheckBiometricAvailabilityUseCase
import co.bleck.bionotes.navigation.NoteDetailDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NoteDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun newNoteScreenDisplaysEditableFields() {
        setContent()

        composeRule.onNodeWithText("Nueva nota").assertIsDisplayed()
        composeRule.onNodeWithTag(BionotesTestTags.NoteTitleField).assertIsDisplayed()
        composeRule.onNodeWithTag(BionotesTestTags.NoteContentField).assertIsDisplayed()
    }

    @Test
    fun saveButtonIsDisabledWhenTitleIsEmpty() {
        setContent()

        composeRule.onNodeWithTag(BionotesTestTags.NoteSaveButton).assertIsNotEnabled()
    }

    @Test
    fun enteringTitleEnablesSaveButton() {
        setContent()

        composeRule.onNodeWithTag(BionotesTestTags.NoteTitleField).performTextInput("A note")

        composeRule.onNodeWithTag(BionotesTestTags.NoteSaveButton).assertIsEnabled()
    }

    @Test
    fun savePersistsNoteAndNavigatesBack() {
        val repository = FakeNoteRepository()
        var navigatedBack = false
        setContent(
            repository = repository,
            onNavigateBack = { navigatedBack = true }
        )

        composeRule.onNodeWithTag(BionotesTestTags.NoteTitleField).performTextInput("Saved note")
        composeRule.onNodeWithTag(BionotesTestTags.NoteContentField).performTextInput("Saved content")
        composeRule.onNodeWithTag(BionotesTestTags.NoteSaveButton).performClick()

        composeRule.waitUntil {
            repository.savedNotes.isNotEmpty() && navigatedBack
        }
        composeRule.runOnIdle {
            assertEquals("Saved note", repository.savedNotes.single().title)
            assertEquals("Saved content", repository.savedNotes.single().content)
            assertTrue(navigatedBack)
        }
    }

    private fun setContent(
        repository: FakeNoteRepository = FakeNoteRepository(),
        onNavigateBack: () -> Unit = {}
    ) {
        val viewModel = NoteDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NoteDetailDestination.ARG_NOTE_ID to -1L)),
            checkBiometricAvailabilityUseCase = CheckBiometricAvailabilityUseCase(
                object : BiometricAuthRepository {
                    override fun isBiometricAvailable(): Boolean = true
                }
            ),
            getNoteByIdUseCase = GetNoteByIdUseCase(repository),
            saveNoteUseCase = SaveNoteUseCase(repository),
            deleteNoteUseCase = DeleteNoteUseCase(repository)
        )

        composeRule.setContent {
            BionotesTheme {
                NoteDetailScreen(
                    onNavigateBack = onNavigateBack,
                    viewModel = viewModel
                )
            }
        }
    }
}
