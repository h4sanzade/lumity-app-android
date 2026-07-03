package com.materialdesign.lumity_app_android.data.local

/**
 * Persists the current session's access/refresh tokens. Never back this with plain
 * SharedPreferences - see [EncryptedTokenStorage] for the Keystore-backed implementation.
 */
interface TokenStorage {
    fun saveTokens(accessToken: String, refreshToken: String)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun clearTokens()

    /** True if an access token is present locally. This is a local presence check only -
     * it does not confirm the token is unexpired or still valid server-side; that is
     * confirmed by the silent-refresh call on the API itself. */
    fun hasSession(): Boolean
}
