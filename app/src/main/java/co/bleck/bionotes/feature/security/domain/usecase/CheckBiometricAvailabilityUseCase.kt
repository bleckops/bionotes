package co.bleck.bionotes.feature.security.domain.usecase

import co.bleck.bionotes.feature.security.domain.repository.BiometricAuthRepository
import javax.inject.Inject

class CheckBiometricAvailabilityUseCase @Inject constructor(
    private val biometricAuthRepository: BiometricAuthRepository
) {
    operator fun invoke(): Boolean = biometricAuthRepository.isBiometricAvailable()
}
