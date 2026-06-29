package co.bleck.bionotes.feature.notes.domain.model

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false,
    val isProtected: Boolean = false,
    val drawingPath: String? = null,
    val imagePath: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
