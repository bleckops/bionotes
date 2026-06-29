package co.bleck.bionotes.feature.notes.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteAttachmentStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun saveDrawing(noteId: Long, bytes: ByteArray): String {
        val noteDir = noteDirectory(noteId).apply { mkdirs() }
        val drawingFile = File(noteDir, DRAWING_FILE_NAME)
        FileOutputStream(drawingFile).use { output -> output.write(bytes) }
        return relativePath(noteId, DRAWING_FILE_NAME)
    }

    fun saveImage(noteId: Long, bytes: ByteArray): String {
        val noteDir = noteDirectory(noteId).apply { mkdirs() }
        val imageFile = File(noteDir, IMAGE_FILE_NAME)
        imageFile.outputStream().use { output -> output.write(bytes) }
        return relativePath(noteId, IMAGE_FILE_NAME)
    }

    fun deleteAttachments(noteId: Long) {
        noteDirectory(noteId).deleteRecursively()
    }

    fun deleteDrawing(noteId: Long) {
        File(noteDirectory(noteId), DRAWING_FILE_NAME).delete()
    }

    fun deleteImage(noteId: Long) {
        File(noteDirectory(noteId), IMAGE_FILE_NAME).delete()
    }

    private fun noteDirectory(noteId: Long): File = File(context.filesDir, "notes/$noteId")

    private fun relativePath(noteId: Long, fileName: String): String = "notes/$noteId/$fileName"

    private companion object {
        const val DRAWING_FILE_NAME = "drawing.png"
        const val IMAGE_FILE_NAME = "image.jpg"
    }
}
