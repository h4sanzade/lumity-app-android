package com.materialdesign.lumity_app_android.data.remote

import com.materialdesign.lumity_app_android.data.local.TokenStorage
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/** Attaches the bearer token to every request except the public auth endpoints below, which
 * are called before a session exists. */
class AuthInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (isPublicAuthEndpoint(request.url.encodedPath)) {
            return chain.proceed(request)
        }
        val accessToken = tokenStorage.getAccessToken()
        val authenticated = if (accessToken.isNullOrBlank()) {
            request
        } else {
            request.newBuilder().header("Authorization", "Bearer $accessToken").build()
        }
        return chain.proceed(authenticated)
    }

    private fun isPublicAuthEndpoint(path: String): Boolean =
        PUBLIC_PATH_SUFFIXES.any { path.endsWith(it) }

    private companion object {
        val PUBLIC_PATH_SUFFIXES = listOf(
            "auth/login",
            "auth/register",
            "verify-email",
            "resend-code",
            "forgot-password",
            "reset-password",
            "auth/refresh",
            "auth/username-availability",
        )
    }
}
