package co.bleck.bionotes.feature.notes.domain.usecase

import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> = repository.getNotes()
}
