package com.materialdesign.lumity_app_android.data.remote

import com.materialdesign.lumity_app_android.core.network.SessionExpiredNotifier
import com.materialdesign.lumity_app_android.data.local.TokenStorage
import com.materialdesign.lumity_app_android.data.remote.dto.RefreshRequestDto
import com.materialdesign.lumity_app_android.di.RefreshApi
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

/**
 * On a 401, exchanges the refresh token for a new session exactly once and retries the original
 * request; if that fails, clears the session and notifies [SessionExpiredNotifier] so the UI can
 * force a logout (CLAUDE.md §3.3).
 *
 * [refreshApi] is built from a plain OkHttpClient with no [AuthInterceptor]/[AuthAuthenticator]
 * attached - calling through the authenticated client here would recurse into this authenticator.
 */
class AuthAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    @param:RefreshApi private val refreshApi: AuthApi,
    private val sessionExpiredNotifier: SessionExpiredNotifier,
) : Authenticator {

    @Suppress("ReturnCount") // Guard-clause early returns here read clearer than nesting.
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= MAX_RETRY_ATTEMPTS) return null

        val refreshToken = tokenStorage.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            sessionExpiredNotifier.notifySessionExpired()
            return null
        }

        // Authenticator is a synchronous OkHttp callback; runBlocking is the standard bridge to
        // the suspend Retrofit call here, not a general-purpose pattern to reuse elsewhere.
        val newTokens = runCatching {
            runBlocking { refreshApi.refresh(RefreshRequestDto(refreshToken)) }
        }.getOrNull()

        if (newTokens == null) {
            tokenStorage.clearTokens()
            sessionExpiredNotifier.notifySessionExpired()
            return null
        }

        tokenStorage.saveTokens(newTokens.accessToken, newTokens.refreshToken)
        return response.request.newBuilder()
            .header("Authorization", "Bearer ${newTokens.accessToken}")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }

    private companion object {
        const val MAX_RETRY_ATTEMPTS = 2
    }
}
