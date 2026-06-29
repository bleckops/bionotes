package co.bleck.bionotes.feature.notes.presentation.detail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteDetailUiStateTest {
    @Test
    fun canSaveIsFalseWhenTitleIsBlank() {
        assertFalse(NoteDetailUiState(title = "").canSave)
        assertFalse(NoteDetailUiState(title = "   ").canSave)
    }

    @Test
    fun canSaveIsFalseWhileSaving() {
        assertFalse(NoteDetailUiState(title = "Valid title", isSaving = true).canSave)
    }

    @Test
    fun canSaveIsTrueWhenTitleIsPresentAndNotSaving() {
        assertTrue(NoteDetailUiState(title = "Valid title").canSave)
    }
}
