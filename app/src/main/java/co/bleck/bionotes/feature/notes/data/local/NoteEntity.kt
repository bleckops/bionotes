package co.bleck.bionotes.feature.notes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val isFavorite: Boolean,
    val isProtected: Boolean,
    val drawingPath: String?,
    val imagePath: String?,
    val createdAt: Long,
    val updatedAt: Long
)
