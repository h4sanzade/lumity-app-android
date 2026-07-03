package com.materialdesign.lumity_app_android.data.repository

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.data.local.TokenStorage
import com.materialdesign.lumity_app_android.data.remote.AuthApi
import com.materialdesign.lumity_app_android.data.remote.dto.ApiErrorDto
import com.materialdesign.lumity_app_android.data.remote.dto.ForgotPasswordRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.LoginRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.RefreshRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.RegisterRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.ResendCodeRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.ResetPasswordRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.VerifyEmailRequestDto
import com.materialdesign.lumity_app_android.domain.model.AuthErrorCode
import com.materialdesign.lumity_app_android.domain.model.RegisterParams
import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStorage: TokenStorage,
    private val json: Json,
) : AuthRepository {

    override suspend fun login(email: String, password: String, rememberMe: Boolean): AppResult<Unit> =
        safeCall {
            val tokens = api.login(LoginRequestDto(email, password))
            // Tokens are always persisted: every subsequent authenticated call in this same
            // session reads from TokenStorage via AuthInterceptor, so skipping the save when
            // rememberMe is false would break the session the user is currently in, not just
            // future cold starts. There is no server-issued "session-only" token variant to
            // honor rememberMe more precisely than that without backend support.
            tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
        }

    override suspend fun register(params: RegisterParams): AppResult<Unit> = safeCall {
        api.register(
            RegisterRequestDto(
                firstName = params.firstName,
                lastName = params.lastName,
                username = params.username,
                email = params.email,
                password = params.password,
                country = params.country,
                roles = params.roles,
            ),
        )
    }

    override suspend fun verifyEmail(email: String, code: String): AppResult<Unit> = safeCall {
        val tokens = api.verifyEmail(VerifyEmailRequestDto(email, code))
        tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
    }

    override suspend fun resendVerificationCode(email: String): AppResult<Unit> = safeCall {
        api.resendCode(ResendCodeRequestDto(email))
    }

    override suspend fun forgotPassword(email: String): AppResult<Unit> = safeCall {
        api.forgotPassword(ForgotPasswordRequestDto(email))
    }

    override suspend fun resetPassword(email: String, code: String, newPassword: String): AppResult<Unit> =
        safeCall {
            api.resetPassword(ResetPasswordRequestDto(email, code, newPassword))
        }

    override suspend fun isUsernameAvailable(username: String): AppResult<Boolean> = safeCall {
        api.isUsernameAvailable(username).available
    }

    override suspend fun refreshSession(): AppResult<Unit> {
        val refreshToken = tokenStorage.getRefreshToken()
            ?: return AppResult.Error(AuthErrorCode.INVALID_CREDENTIALS)
        return safeCall {
            val tokens = api.refresh(RefreshRequestDto(refreshToken))
            tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
        }
    }

    override fun hasSession(): Boolean = tokenStorage.hasSession()

    override fun logout() = tokenStorage.clearTokens()

    private suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> = try {
        AppResult.Success(block())
    } catch (e: HttpException) {
        AppResult.Error(mapHttpErrorCode(e), debugMessage = e.message())
    } catch (e: IOException) {
        AppResult.Error(AuthErrorCode.NETWORK_ERROR, debugMessage = e.message)
    }

    private fun mapHttpErrorCode(exception: HttpException): AuthErrorCode {
        val wireCode = runCatching {
            exception.response()?.errorBody()?.string()
                ?.let { json.decodeFromString(ApiErrorDto.serializer(), it) }
                ?.code
        }.getOrNull()
        return mapWireCode(wireCode, httpStatus = exception.code())
    }
}

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_BAD_REQUEST = 400
private const val HTTP_UNPROCESSABLE_ENTITY = 422
private const val HTTP_TOO_MANY_REQUESTS = 429

/** Maps the backend's `code` string (assumed values, see [AuthErrorCode]) to the domain enum,
 * falling back to a status-code-based guess when the body is missing or code is unrecognized. */
fun mapWireCode(wireCode: String?, httpStatus: Int): AuthErrorCode = when (wireCode) {
    "INVALID_CREDENTIALS" -> AuthErrorCode.INVALID_CREDENTIALS
    "ACCOUNT_UNVERIFIED" -> AuthErrorCode.ACCOUNT_UNVERIFIED
    "RATE_LIMITED" -> AuthErrorCode.RATE_LIMITED
    "INVALID_CODE" -> AuthErrorCode.INVALID_CODE
    "CODE_EXPIRED" -> AuthErrorCode.CODE_EXPIRED
    "EMAIL_TAKEN" -> AuthErrorCode.EMAIL_TAKEN
    "USERNAME_TAKEN" -> AuthErrorCode.USERNAME_TAKEN
    "VALIDATION_ERROR" -> AuthErrorCode.VALIDATION_ERROR
    else -> when (httpStatus) {
        HTTP_UNAUTHORIZED -> AuthErrorCode.INVALID_CREDENTIALS
        HTTP_TOO_MANY_REQUESTS -> AuthErrorCode.RATE_LIMITED
        HTTP_UNPROCESSABLE_ENTITY, HTTP_BAD_REQUEST -> AuthErrorCode.VALIDATION_ERROR
        else -> AuthErrorCode.UNKNOWN
    }
}
