package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.validation.AuthValidators
import com.materialdesign.lumity_app_android.core.validation.calculatePasswordStrength
import com.materialdesign.lumity_app_android.domain.usecase.ResetPasswordUseCase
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
class ForgotPasswordNewPasswordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val resetPasswordUseCase: ResetPasswordUseCase,
) : ViewModel() {

    private val email: String = checkNotNull(savedStateHandle["email"])
    private val resetCode: String = checkNotNull(savedStateHandle["resetCode"])

    private val _uiState = MutableStateFlow(ForgotPasswordNewPasswordUiState())
    val uiState: StateFlow<ForgotPasswordNewPasswordUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ForgotPasswordNewPasswordEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ForgotPasswordNewPasswordEvent> = _events.asSharedFlow()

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

    fun onResetClicked() {
        val state = _uiState.value
        if (!state.isFormEnabled) return

        val passwordError =
            if (!AuthValidators.isPasswordValid(state.password)) R.string.error_field_invalid_password else null
        val confirmPasswordError =
            if (!AuthValidators.doPasswordsMatch(state.password, state.confirmPassword)) {
                R.string.error_field_passwords_dont_match
            } else {
                null
            }
        if (passwordError != null || confirmPasswordError != null) {
            _uiState.update { it.copy(passwordError = passwordError, confirmPasswordError = confirmPasswordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = resetPasswordUseCase(email, resetCode, state.password)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ForgotPasswordNewPasswordEvent.NavigateToSuccess)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ForgotPasswordNewPasswordEvent.ShowError(result.code.toMessageRes()))
                }
            }
        }
    }
}
