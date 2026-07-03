package com.materialdesign.lumity_app_android.presentation.auth.register

import androidx.annotation.StringRes
import com.materialdesign.lumity_app_android.core.validation.PasswordStrength

enum class UsernameAvailability { IDLE, CHECKING, AVAILABLE, TAKEN, ERROR }

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val country: String? = null,
    val selectedRoles: Set<String> = emptySet(),
    val termsAccepted: Boolean = false,
    @param:StringRes val firstNameError: Int? = null,
    @param:StringRes val lastNameError: Int? = null,
    @param:StringRes val usernameError: Int? = null,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val confirmPasswordError: Int? = null,
    @param:StringRes val rolesError: Int? = null,
    @param:StringRes val termsError: Int? = null,
    val usernameAvailability: UsernameAvailability = UsernameAvailability.IDLE,
    val passwordStrength: PasswordStrength = PasswordStrength.WEAK,
    val isLoading: Boolean = false,
) {
    val isFormEnabled: Boolean get() = !isLoading
}

sealed interface RegisterEvent {
    data class ShowError(@param:StringRes val messageRes: Int) : RegisterEvent
    data class NavigateToVerify(val email: String) : RegisterEvent
}
