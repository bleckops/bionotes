package co.bleck.bionotes.feature.security.domain.repository

interface BiometricAuthRepository {
    fun isBiometricAvailable(): Boolean
}
