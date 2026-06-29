package co.bleck.bionotes.feature.security.domain.model

sealed interface BiometricAuthResult {
    data object Success : BiometricAuthResult
    data class Failure(val isCancellation: Boolean) : BiometricAuthResult
    data object Unavailable : BiometricAuthResult
}
