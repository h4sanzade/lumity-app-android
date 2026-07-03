package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.annotation.StringRes
import com.materialdesign.lumity_app_android.core.validation.PasswordStrength

data class ForgotPasswordNewPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val confirmPasswordError: Int? = null,
    val passwordStrength: PasswordStrength = PasswordStrength.WEAK,
    val isLoading: Boolean = false,
) {
    val isFormEnabled: Boolean get() = !isLoading
}

sealed interface ForgotPasswordNewPasswordEvent {
    data class ShowError(@param:StringRes val messageRes: Int) : ForgotPasswordNewPasswordEvent
    data object NavigateToSuccess : ForgotPasswordNewPasswordEvent
}
