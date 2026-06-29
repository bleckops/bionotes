package co.bleck.bionotes.feature.security.data

import android.content.Context
import androidx.biometric.BiometricManager
import co.bleck.bionotes.feature.security.domain.repository.BiometricAuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricAuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BiometricAuthRepository {

    override fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }
}
