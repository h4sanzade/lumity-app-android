package com.materialdesign.lumity_app_android.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.validation.AuthValidators
import com.materialdesign.lumity_app_android.domain.usecase.LoginUseCase
import com.materialdesign.lumity_app_android.presentation.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<LoginEvent> = _events.asSharedFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onRememberMeChanged(checked: Boolean) {
        _uiState.update { it.copy(rememberMe = checked) }
    }

    fun onLoginClicked() {
        val state = _uiState.value
        if (!state.isFormEnabled) return

        val emailError = if (!AuthValidators.isEmailValid(state.email)) R.string.error_field_invalid_email else null
        val passwordError =
            if (!AuthValidators.isPasswordValid(state.password)) R.string.error_field_invalid_password else null
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = loginUseCase(state.email.trim(), state.password, state.rememberMe)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(LoginEvent.NavigateHome)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(LoginEvent.ShowError(result.code.toMessageRes()))
                }
            }
        }
    }
}
