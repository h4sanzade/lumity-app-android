package com.materialdesign.lumity_app_android.domain.model

/**
 * Domain-level classification of everything that can go wrong in the auth flow. The backend's
 * `{ code, message }` error envelope (CLAUDE.md §7) is mapped into one of these in the data
 * layer; presentation maps each case to a localized string - the server's raw `message` is
 * never shown to the user.
 *
 * The exact wire `code` strings below (e.g. "INVALID_CREDENTIALS") are this client's assumption
 * pending the real backend contract; keep [com.materialdesign.lumity_app_android.data.remote.mapWireCode]
 * as the single place to reconcile them once the API is final.
 */
enum class AuthErrorCode {
    INVALID_CREDENTIALS,
    ACCOUNT_UNVERIFIED,
    RATE_LIMITED,
    INVALID_CODE,
    CODE_EXPIRED,
    EMAIL_TAKEN,
    USERNAME_TAKEN,
    VALIDATION_ERROR,
    NETWORK_ERROR,
    UNKNOWN,
}
