package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.annotation.StringRes

data class ForgotPasswordEmailUiState(
    val email: String = "",
    @param:StringRes val emailError: Int? = null,
    val isLoading: Boolean = false,
) {
    val isFormEnabled: Boolean get() = !isLoading
}

sealed interface ForgotPasswordEmailEvent {
    data class ShowError(@param:StringRes val messageRes: Int) : ForgotPasswordEmailEvent
    data class NavigateToOtp(val email: String) : ForgotPasswordEmailEvent
}
