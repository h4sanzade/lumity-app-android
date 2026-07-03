package com.materialdesign.lumity_app_android.presentation.common

import androidx.annotation.StringRes
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.domain.model.AuthErrorCode

/** The one place an [AuthErrorCode] becomes user-facing text - the server's raw `message` is
 * never shown (CLAUDE.md §7). */
@StringRes
fun AuthErrorCode.toMessageRes(): Int = when (this) {
    AuthErrorCode.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
    AuthErrorCode.ACCOUNT_UNVERIFIED -> R.string.error_account_unverified
    AuthErrorCode.RATE_LIMITED -> R.string.error_rate_limited
    AuthErrorCode.INVALID_CODE -> R.string.error_invalid_code
    AuthErrorCode.CODE_EXPIRED -> R.string.error_code_expired
    AuthErrorCode.EMAIL_TAKEN -> R.string.error_email_taken
    AuthErrorCode.USERNAME_TAKEN -> R.string.error_username_taken
    AuthErrorCode.VALIDATION_ERROR -> R.string.error_validation
    AuthErrorCode.NETWORK_ERROR -> R.string.error_network
    AuthErrorCode.UNKNOWN -> R.string.error_unknown
}
