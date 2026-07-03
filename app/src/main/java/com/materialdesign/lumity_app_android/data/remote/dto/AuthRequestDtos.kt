package com.materialdesign.lumity_app_android.data.remote.dto

import kotlinx.serialization.Serializable

// Field naming assumes the Spring Boot backend serializes with Jackson's default camelCase
// (CLAUDE.md: "Backend: Spring Boot (Java)"). Adjust here if the real contract uses snake_case.

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class RegisterRequestDto(
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val password: String,
    val country: String?,
    val roles: List<String>,
)

@Serializable
data class VerifyEmailRequestDto(val email: String, val code: String)

@Serializable
data class ResendCodeRequestDto(val email: String)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ResetPasswordRequestDto(val email: String, val code: String, val newPassword: String)

@Serializable
data class RefreshRequestDto(val refreshToken: String)
