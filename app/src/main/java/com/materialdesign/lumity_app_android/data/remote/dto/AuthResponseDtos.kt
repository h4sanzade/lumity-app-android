package com.materialdesign.lumity_app_android.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthTokensDto(val accessToken: String, val refreshToken: String)

@Serializable
data class UsernameAvailabilityResponseDto(val available: Boolean)

/** Standard error envelope per CLAUDE.md §7: `{ code, message }`. */
@Serializable
data class ApiErrorDto(val code: String, val message: String)
