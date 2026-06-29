package co.bleck.bionotes.feature.notes.presentation.list

import co.bleck.bionotes.feature.notes.domain.model.Note

data class NotesListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true
)
