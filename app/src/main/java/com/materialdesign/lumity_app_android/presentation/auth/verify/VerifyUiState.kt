package com.materialdesign.lumity_app_android.presentation.auth.verify

import androidx.annotation.StringRes

data class VerifyUiState(
    val email: String,
    val code: String = "",
    val isVerifying: Boolean = false,
    @param:StringRes val otpError: Int? = null,
    val resendSecondsRemaining: Int = 0,
    val isResending: Boolean = false,
    val showSuccess: Boolean = false,
) {
    val canResend: Boolean get() = resendSecondsRemaining == 0 && !isResending
    val canSubmit: Boolean get() = !isVerifying && code.length == OTP_LENGTH

    private companion object {
        const val OTP_LENGTH = 6
    }
}

sealed interface VerifyEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : VerifyEvent
    data object NavigateHome : VerifyEvent
}
