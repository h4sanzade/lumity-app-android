package com.materialdesign.lumity_app_android.data.remote

import com.materialdesign.lumity_app_android.data.remote.dto.AuthTokensDto
import com.materialdesign.lumity_app_android.data.remote.dto.ForgotPasswordRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.LoginRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.RefreshRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.RegisterRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.ResendCodeRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.ResetPasswordRequestDto
import com.materialdesign.lumity_app_android.data.remote.dto.UsernameAvailabilityResponseDto
import com.materialdesign.lumity_app_android.data.remote.dto.VerifyEmailRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Endpoints per CLAUDE.md §7. `refresh` and `username-availability` are not in that documented
 * contract - they're this client's assumption for silent session refresh and the register
 * screen's live availability check; reconcile the path/shape with the backend team.
 */
interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthTokensDto

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto)

    @POST("verify-email")
    suspend fun verifyEmail(@Body body: VerifyEmailRequestDto): AuthTokensDto

    @POST("resend-code")
    suspend fun resendCode(@Body body: ResendCodeRequestDto)

    @POST("forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequestDto)

    @POST("reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequestDto)

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): AuthTokensDto

    @GET("auth/username-availability")
    suspend fun isUsernameAvailable(@Query("username") username: String): UsernameAvailabilityResponseDto
}
