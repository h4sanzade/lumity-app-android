package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.validation.AuthValidators
import com.materialdesign.lumity_app_android.domain.usecase.ForgotPasswordUseCase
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
class ForgotPasswordEmailViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordEmailUiState())
    val uiState: StateFlow<ForgotPasswordEmailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ForgotPasswordEmailEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ForgotPasswordEmailEvent> = _events.asSharedFlow()

    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value, emailError = null) }

    fun onContinueClicked() {
        val state = _uiState.value
        if (!state.isFormEnabled) return

        if (!AuthValidators.isEmailValid(state.email)) {
            _uiState.update { it.copy(emailError = R.string.error_field_invalid_email) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val email = state.email.trim()
            when (val result = forgotPasswordUseCase(email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ForgotPasswordEmailEvent.NavigateToOtp(email))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ForgotPasswordEmailEvent.ShowError(result.code.toMessageRes()))
                }
            }
        }
    }
}
