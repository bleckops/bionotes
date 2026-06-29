package co.bleck.bionotes.feature.notes.data.di

import co.bleck.bionotes.feature.notes.data.repository.NoteRepositoryImpl
import co.bleck.bionotes.feature.notes.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository
}
