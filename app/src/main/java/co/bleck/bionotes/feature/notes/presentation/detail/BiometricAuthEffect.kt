package co.bleck.bionotes.feature.notes.presentation.detail

import androidx.annotation.StringRes
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthPurpose

sealed interface BiometricAuthEffect {
    data class ShowPrompt(
        val purpose: BiometricAuthPurpose,
        @StringRes val titleRes: Int,
        @StringRes val subtitleRes: Int,
        val navigateBackOnCancel: Boolean
    ) : BiometricAuthEffect

    data object NavigateBack : BiometricAuthEffect
}
