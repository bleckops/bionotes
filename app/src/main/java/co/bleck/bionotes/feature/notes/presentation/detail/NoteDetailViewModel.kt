package co.bleck.bionotes.feature.notes.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import co.bleck.bionotes.feature.notes.domain.usecase.DeleteNoteUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.GetNoteByIdUseCase
import co.bleck.bionotes.feature.notes.domain.usecase.SaveNoteUseCase
import co.bleck.bionotes.R
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthPurpose
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthResult
import co.bleck.bionotes.feature.security.domain.usecase.CheckBiometricAvailabilityUseCase
import co.bleck.bionotes.navigation.NoteDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val checkBiometricAvailabilityUseCase: CheckBiometricAvailabilityUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val noteId: Long = savedStateHandle[NoteDetailDestination.ARG_NOTE_ID] ?: -1L

    private val _uiState = MutableStateFlow(
        NoteDetailUiState(
            isNew = noteId <= 0L,
            isBiometricUnlocked = noteId <= 0L
        )
    )
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<NoteDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _biometricEffects = Channel<BiometricAuthEffect>(Channel.BUFFERED)
    val biometricEffects = _biometricEffects.receiveAsFlow()

    private var selectedImageBytes: ByteArray? = null

    init {
        if (noteId > 0L) loadNote(noteId)
    }

    private fun loadNote(id: Long) {
        viewModelScope.launch {
            val note = getNoteByIdUseCase(id) ?: return@launch
            _uiState.update {
                it.copy(
                    noteId = note.id,
                    title = note.title,
                    content = note.content,
                    isFavorite = note.isFavorite,
                    isProtected = note.isProtected,
                    includeDrawing = note.drawingPath != null,
                    includeImage = note.imagePath != null,
                    drawingPath = note.drawingPath,
                    imagePath = note.imagePath,
                    selectedImageUri = null,
                    isBiometricUnlocked = !note.isProtected,
                    isNew = false
                )
            }
            if (note.isProtected) {
                requestUnlock(navigateBackOnUnavailable = true, navigateBackOnCancel = true)
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }

    fun onContentChange(value: String) = _uiState.update { it.copy(content = value) }

    fun onFavoriteToggle() = _uiState.update { state ->
        state.copy(isFavorite = !state.isFavorite)
    }

    fun onProtectedToggle() = _uiState.update { state ->
        val nextValue = !state.isProtected
        state.copy(
            isProtected = nextValue,
            isBiometricUnlocked = true
        )
    }

    fun onProtectionToggleRequested() {
        val state = _uiState.value
        requestBiometricAuth(
            purpose = BiometricAuthPurpose.ToggleProtection,
            titleRes = if (state.isProtected) R.string.disable_protection else R.string.protect_note,
            subtitleRes = R.string.confirm_identity_protection,
            navigateBackOnUnavailable = false,
            navigateBackOnCancel = false
        )
    }

    fun onUnlockRequested() {
        requestUnlock(navigateBackOnUnavailable = true, navigateBackOnCancel = true)
    }

    fun onBiometricResult(
        purpose: BiometricAuthPurpose,
        result: BiometricAuthResult,
        navigateBackOnCancel: Boolean
    ) {
        when (result) {
            BiometricAuthResult.Success -> {
                _uiState.update { it.copy(biometricMessageRes = null) }
                when (purpose) {
                    BiometricAuthPurpose.UnlockNote -> onBiometricSuccess()
                    BiometricAuthPurpose.ToggleProtection -> onProtectedToggle()
                }
            }
            is BiometricAuthResult.Failure -> {
                if (result.isCancellation && navigateBackOnCancel) {
                    viewModelScope.launch { _biometricEffects.send(BiometricAuthEffect.NavigateBack) }
                } else {
                    _uiState.update {
                        it.copy(biometricMessageRes = R.string.auth_failed_retry)
                    }
                }
            }
            BiometricAuthResult.Unavailable -> handleBiometricUnavailable(navigateBackOnCancel)
        }
    }

    fun onIncludeDrawingChange(value: Boolean) = _uiState.update { state ->
        state.copy(
            includeDrawing = value,
            drawingPath = if (value) state.drawingPath else null
        )
    }

    fun onIncludeImageChange(value: Boolean) = _uiState.update { state ->
        if (!value) {
            selectedImageBytes = null
        }
        state.copy(
            includeImage = value,
            imagePath = if (value) state.imagePath else null,
            selectedImageUri = if (value) state.selectedImageUri else null
        )
    }

    fun onImagePicked(uri: String?, imageBytes: ByteArray?) = _uiState.update { state ->
        selectedImageBytes = imageBytes
        state.copy(
            selectedImageUri = uri,
            includeImage = uri != null || state.imagePath != null || imageBytes != null
        )
    }

    fun onBiometricSuccess() = _uiState.update { it.copy(isBiometricUnlocked = true) }

    fun onSave(drawingBytes: ByteArray?) {
        val state = _uiState.value
        if (!state.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val baseNote = Note(
                id = state.noteId,
                title = state.title.trim(),
                content = state.content.trim(),
                isFavorite = state.isFavorite,
                isProtected = state.isProtected,
                drawingPath = state.drawingPath,
                imagePath = state.imagePath,
                createdAt = 0,
                updatedAt = 0
            )
            saveNoteUseCase(
                note = baseNote,
                attachmentPayload = NoteAttachmentPayload(
                    drawingBytes = if (state.includeDrawing) drawingBytes else null,
                    imageBytes = if (state.includeImage) selectedImageBytes else null,
                    keepDrawing = state.includeDrawing,
                    keepImage = state.includeImage
                )
            )
            _events.send(NoteDetailEvent.Saved)
        }
    }

    fun onDelete() {
        val state = _uiState.value
        if (state.isNew) return
        viewModelScope.launch {
            deleteNoteUseCase(state.noteId)
            _events.send(NoteDetailEvent.Deleted)
        }
    }

    private fun requestUnlock(navigateBackOnUnavailable: Boolean, navigateBackOnCancel: Boolean) {
        requestBiometricAuth(
            purpose = BiometricAuthPurpose.UnlockNote,
            titleRes = R.string.unlock_note,
            subtitleRes = R.string.verify_identity_protected,
            navigateBackOnUnavailable = navigateBackOnUnavailable,
            navigateBackOnCancel = navigateBackOnCancel
        )
    }

    private fun requestBiometricAuth(
        purpose: BiometricAuthPurpose,
        @androidx.annotation.StringRes titleRes: Int,
        @androidx.annotation.StringRes subtitleRes: Int,
        navigateBackOnUnavailable: Boolean,
        navigateBackOnCancel: Boolean
    ) {
        viewModelScope.launch {
            if (!checkBiometricAvailabilityUseCase()) {
                handleBiometricUnavailable(navigateBackOnUnavailable || navigateBackOnCancel)
                return@launch
            }
            _biometricEffects.send(
                BiometricAuthEffect.ShowPrompt(
                    purpose = purpose,
                    titleRes = titleRes,
                    subtitleRes = subtitleRes,
                    navigateBackOnCancel = navigateBackOnCancel
                )
            )
        }
    }

    private fun handleBiometricUnavailable(navigateBack: Boolean) {
        _uiState.update {
            it.copy(biometricMessageRes = R.string.biometric_unavailable)
        }
        if (navigateBack) {
            viewModelScope.launch { _biometricEffects.send(BiometricAuthEffect.NavigateBack) }
        }
    }
}

sealed interface NoteDetailEvent {
    data object Saved : NoteDetailEvent
    data object Deleted : NoteDetailEvent
}
