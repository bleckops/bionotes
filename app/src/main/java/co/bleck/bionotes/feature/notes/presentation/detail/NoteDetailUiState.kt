package co.bleck.bionotes.feature.notes.presentation.detail

import androidx.annotation.StringRes

data class NoteDetailUiState(
    val noteId: Long = 0,
    val title: String = "",
    val content: String = "",
    val isFavorite: Boolean = false,
    val isProtected: Boolean = false,
    val includeDrawing: Boolean = false,
    val includeImage: Boolean = false,
    val drawingPath: String? = null,
    val imagePath: String? = null,
    val selectedImageUri: String? = null,
    val isBiometricUnlocked: Boolean = true,
    @StringRes val biometricMessageRes: Int? = null,
    val isNew: Boolean = true,
    val isSaving: Boolean = false
) {
    val canSave: Boolean get() = title.isNotBlank() && !isSaving
}
