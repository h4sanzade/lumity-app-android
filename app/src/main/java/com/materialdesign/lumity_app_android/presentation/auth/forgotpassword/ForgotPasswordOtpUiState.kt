package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.annotation.StringRes

data class ForgotPasswordOtpUiState(
    val email: String,
    val code: String = "",
    val resendSecondsRemaining: Int = 0,
    val isResending: Boolean = false,
) {
    val canResend: Boolean get() = resendSecondsRemaining == 0 && !isResending
    val canContinue: Boolean get() = code.length == OTP_LENGTH

    private companion object {
        const val OTP_LENGTH = 6
    }
}

sealed interface ForgotPasswordOtpEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : ForgotPasswordOtpEvent
    data class NavigateToNewPassword(val email: String, val code: String) : ForgotPasswordOtpEvent
}
