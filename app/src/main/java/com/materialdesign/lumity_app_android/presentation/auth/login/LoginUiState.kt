package com.materialdesign.lumity_app_android.presentation.auth.login

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    val isLoading: Boolean = false,
) {
    val isFormEnabled: Boolean get() = !isLoading
}

sealed interface LoginEvent {
    data class ShowError(@param:StringRes val messageRes: Int) : LoginEvent
    data object NavigateHome : LoginEvent
}
