package co.bleck.bionotes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.bleck.bionotes.feature.notes.presentation.detail.NoteDetailScreen
import co.bleck.bionotes.feature.notes.presentation.list.NotesListScreen

@Composable
fun BionotesNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NotesListDestination.ROUTE
    ) {
        composable(NotesListDestination.ROUTE) {
            NotesListScreen(
                onAddNote = { navController.navigate(NoteDetailDestination.createRoute(-1L)) },
                onNoteClick = { id -> navController.navigate(NoteDetailDestination.createRoute(id)) }
            )
        }
        composable(
            route = NoteDetailDestination.ROUTE_WITH_ARG,
            arguments = listOf(
                navArgument(NoteDetailDestination.ARG_NOTE_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            NoteDetailScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
