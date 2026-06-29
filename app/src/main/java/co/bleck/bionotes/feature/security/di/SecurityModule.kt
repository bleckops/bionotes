package co.bleck.bionotes.feature.security.di

import co.bleck.bionotes.feature.security.data.BiometricAuthRepositoryImpl
import co.bleck.bionotes.feature.security.domain.repository.BiometricAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {

    @Binds
    @Singleton
    abstract fun bindBiometricAuthRepository(impl: BiometricAuthRepositoryImpl): BiometricAuthRepository
}
