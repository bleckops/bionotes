package co.bleck.bionotes.core.testing

object BionotesTestTags {
    const val AddNoteFab = "add_note_fab"
    const val NotesEmptyState = "notes_empty_state"
    const val NoteTitleField = "note_title_field"
    const val NoteContentField = "note_content_field"
    const val NoteSaveButton = "note_save_button"
    const val NoteFavoriteButton = "note_favorite_button"

    fun noteCard(id: Long): String = "note_card_$id"
}
