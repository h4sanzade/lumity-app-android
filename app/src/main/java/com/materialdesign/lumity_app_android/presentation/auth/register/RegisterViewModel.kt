package com.materialdesign.lumity_app_android.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.validation.AuthValidators
import com.materialdesign.lumity_app_android.core.validation.calculatePasswordStrength
import com.materialdesign.lumity_app_android.domain.model.RegisterParams
import com.materialdesign.lumity_app_android.domain.usecase.CheckUsernameAvailabilityUseCase
import com.materialdesign.lumity_app_android.domain.usecase.RegisterUseCase
import com.materialdesign.lumity_app_android.presentation.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<RegisterEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<RegisterEvent> = _events.asSharedFlow()

    private val usernameQueries = MutableStateFlow("")

    init {
        viewModelScope.launch {
            usernameQueries
                .debounce(USERNAME_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest(::checkUsernameAvailability)
        }
    }

    fun onFirstNameChanged(value: String) = _uiState.update { it.copy(firstName = value, firstNameError = null) }
    fun onLastNameChanged(value: String) = _uiState.update { it.copy(lastName = value, lastNameError = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value, emailError = null) }
    fun onCountrySelected(value: String) = _uiState.update { it.copy(country = value) }
    fun onTermsAcceptedChanged(checked: Boolean) =
        _uiState.update { it.copy(termsAccepted = checked, termsError = null) }

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null) }
        usernameQueries.value = value
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                passwordStrength = calculatePasswordStrength(value),
                confirmPasswordError = if (it.confirmPassword.isEmpty()) it.confirmPasswordError else null,
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) =
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }

    fun onRoleToggled(role: String, selected: Boolean) {
        _uiState.update { state ->
            val roles = if (selected) state.selectedRoles + role else state.selectedRoles - role
            state.copy(selectedRoles = roles, rolesError = null)
        }
    }

    private suspend fun checkUsernameAvailability(username: String) {
        if (username.length < MIN_USERNAME_LENGTH) {
            _uiState.update { it.copy(usernameAvailability = UsernameAvailability.IDLE) }
            return
        }
        _uiState.update { it.copy(usernameAvailability = UsernameAvailability.CHECKING) }
        when (val result = checkUsernameAvailabilityUseCase(username)) {
            is AppResult.Success -> _uiState.update {
                it.copy(
                    usernameAvailability = if (result.data) {
                        UsernameAvailability.AVAILABLE
                    } else {
                        UsernameAvailability.TAKEN
                    },
                )
            }
            is AppResult.Error -> _uiState.update { it.copy(usernameAvailability = UsernameAvailability.ERROR) }
        }
    }

    fun onRegisterClicked() {
        val state = _uiState.value
        if (!state.isFormEnabled) return

        val validated = validate(state)
        if (validated != null) {
            _uiState.value = validated
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val params = RegisterParams(
                firstName = state.firstName.trim(),
                lastName = state.lastName.trim(),
                username = state.username.trim(),
                email = state.email.trim(),
                password = state.password,
                country = state.country,
                roles = state.selectedRoles.toList(),
            )
            when (val result = registerUseCase(params)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(RegisterEvent.NavigateToVerify(params.email))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(RegisterEvent.ShowError(result.code.toMessageRes()))
                }
            }
        }
    }

    /** Returns the state with field errors populated if invalid, or null if the form may submit. */
    private fun validate(state: RegisterUiState): RegisterUiState? {
        val firstNameError = if (state.firstName.isBlank()) R.string.error_field_required else null
        val lastNameError = if (state.lastName.isBlank()) R.string.error_field_required else null
        val usernameError = when {
            state.username.length < MIN_USERNAME_LENGTH -> R.string.error_field_required
            state.usernameAvailability == UsernameAvailability.TAKEN -> R.string.error_username_taken
            state.usernameAvailability != UsernameAvailability.AVAILABLE -> R.string.error_username_not_confirmed
            else -> null
        }
        val emailError = if (!AuthValidators.isEmailValid(state.email)) R.string.error_field_invalid_email else null
        val passwordError =
            if (!AuthValidators.isPasswordValid(state.password)) R.string.error_field_invalid_password else null
        val confirmPasswordError =
            if (!AuthValidators.doPasswordsMatch(state.password, state.confirmPassword)) {
                R.string.error_field_passwords_dont_match
            } else {
                null
            }
        val rolesError = if (state.selectedRoles.isEmpty()) R.string.error_select_at_least_one_role else null
        val termsError = if (!state.termsAccepted) R.string.error_must_accept_terms else null

        val hasError = listOf(
            firstNameError, lastNameError, usernameError, emailError,
            passwordError, confirmPasswordError, rolesError, termsError,
        ).any { it != null }

        return if (hasError) {
            state.copy(
                firstNameError = firstNameError,
                lastNameError = lastNameError,
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
                rolesError = rolesError,
                termsError = termsError,
            )
        } else {
            null
        }
    }

    private companion object {
        const val USERNAME_DEBOUNCE_MS = 300L
        const val MIN_USERNAME_LENGTH = 3
    }
}
