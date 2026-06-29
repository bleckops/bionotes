package co.bleck.bionotes.feature.notes.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: NoteDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        dao = database.noteDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetByIdReturnsNote() = runTest {
        val id = dao.insert(noteEntity(title = "Stored"))

        val stored = dao.getById(id)

        assertEquals("Stored", stored?.title)
    }

    @Test
    fun getAllOrdersFavoritesFirstThenByUpdatedAtDescending() = runTest {
        val olderFavorite = noteEntity(id = 1, title = "Older favorite", isFavorite = true, updatedAt = 100)
        val newerFavorite = noteEntity(id = 2, title = "Newer favorite", isFavorite = true, updatedAt = 300)
        val newestNonFavorite = noteEntity(id = 3, title = "Newest non favorite", isFavorite = false, updatedAt = 500)
        dao.insert(newestNonFavorite)
        dao.insert(olderFavorite)
        dao.insert(newerFavorite)

        val notes = dao.getAll().first()

        assertEquals(listOf("Newer favorite", "Older favorite", "Newest non favorite"), notes.map { it.title })
    }

    @Test
    fun updateFavoriteTogglesFavoriteFlag() = runTest {
        val id = dao.insert(noteEntity(isFavorite = false))

        dao.updateFavorite(id, true)

        assertEquals(true, dao.getById(id)?.isFavorite)
    }

    @Test
    fun deleteByIdRemovesNote() = runTest {
        val id = dao.insert(noteEntity())

        dao.deleteById(id)

        assertNull(dao.getById(id))
    }

    private fun noteEntity(
        id: Long = 0,
        title: String = "Title",
        content: String = "Content",
        isFavorite: Boolean = false,
        isProtected: Boolean = false,
        drawingPath: String? = null,
        imagePath: String? = null,
        createdAt: Long = 100,
        updatedAt: Long = 200
    ) = NoteEntity(
        id = id,
        title = title,
        content = content,
        isFavorite = isFavorite,
        isProtected = isProtected,
        drawingPath = drawingPath,
        imagePath = imagePath,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
