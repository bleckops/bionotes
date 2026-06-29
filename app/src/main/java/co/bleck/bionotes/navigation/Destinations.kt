package co.bleck.bionotes.navigation

object NotesListDestination {
    const val ROUTE = "notes"
}

object NoteDetailDestination {
    const val ARG_NOTE_ID = "noteId"
    const val ROUTE = "note"
    const val ROUTE_WITH_ARG = "$ROUTE/{$ARG_NOTE_ID}"

    fun createRoute(noteId: Long): String = "$ROUTE/$noteId"
}
