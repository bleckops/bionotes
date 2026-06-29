package co.bleck.bionotes.feature.notes.domain.usecase

import co.bleck.bionotes.feature.notes.domain.model.Note
import co.bleck.bionotes.feature.notes.domain.model.NoteAttachmentPayload
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import javax.inject.Inject

class SaveNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(
        note: Note,
        attachmentPayload: NoteAttachmentPayload = NoteAttachmentPayload()
    ): Long = repository.saveNote(note, attachmentPayload)
}
