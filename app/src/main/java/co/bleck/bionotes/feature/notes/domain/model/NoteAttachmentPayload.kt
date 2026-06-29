package co.bleck.bionotes.feature.notes.domain.model

data class NoteAttachmentPayload(
    val drawingBytes: ByteArray? = null,
    val imageBytes: ByteArray? = null,
    val keepDrawing: Boolean = false,
    val keepImage: Boolean = false
)
