package com.materialdesign.lumity_app_android.domain.model

data class RegisterParams(
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val password: String,
    val country: String?,
    val roles: List<String>,
)
