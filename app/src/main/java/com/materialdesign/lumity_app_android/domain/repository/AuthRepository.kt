package com.materialdesign.lumity_app_android.domain.repository

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.model.RegisterParams

/** Pure-Kotlin contract for the auth feature - no Android/Retrofit types leak through here. */
interface AuthRepository {

    suspend fun login(email: String, password: String, rememberMe: Boolean): AppResult<Unit>

    suspend fun register(params: RegisterParams): AppResult<Unit>

    suspend fun verifyEmail(email: String, code: String): AppResult<Unit>

    suspend fun resendVerificationCode(email: String): AppResult<Unit>

    suspend fun forgotPassword(email: String): AppResult<Unit>

    suspend fun resetPassword(email: String, code: String, newPassword: String): AppResult<Unit>

    suspend fun isUsernameAvailable(username: String): AppResult<Boolean>

    /** Silently exchanges the stored refresh token for a fresh session. Used by Splash to decide
     * Home vs Welcome without forcing the user to log in again every launch. */
    suspend fun refreshSession(): AppResult<Unit>

    fun hasSession(): Boolean

    fun logout()
}
