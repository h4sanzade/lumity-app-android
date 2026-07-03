package com.materialdesign.lumity_app_android.core.result

import com.materialdesign.lumity_app_android.domain.model.AuthErrorCode

/** Every repository/use-case call returns this instead of throwing - callers never see a raw
 * exception, and the UI never shows raw server text (see CLAUDE.md §3.4, §7). */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val code: AuthErrorCode, val debugMessage: String? = null) : AppResult<Nothing>
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T> AppResult<T>.onError(action: (AuthErrorCode) -> Unit): AppResult<T> {
    if (this is AppResult.Error) action(code)
    return this
}
