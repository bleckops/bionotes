package co.bleck.bionotes.feature.notes.domain.usecase

import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(id: Long, isFavorite: Boolean) {
        repository.toggleFavorite(id, isFavorite)
    }
}
