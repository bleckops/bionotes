package co.bleck.bionotes.feature.notes.data.di

import android.content.Context
import androidx.room.Room
import co.bleck.bionotes.feature.notes.data.local.AppDatabase
import co.bleck.bionotes.feature.notes.data.local.MIGRATION_1_2
import co.bleck.bionotes.feature.notes.data.local.NoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "bionotes.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideNoteDao(database: AppDatabase): NoteDao = database.noteDao()
}
