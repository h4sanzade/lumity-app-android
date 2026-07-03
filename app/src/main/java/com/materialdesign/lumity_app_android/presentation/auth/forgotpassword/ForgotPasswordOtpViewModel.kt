package com.materialdesign.lumity_app_android.presentation.auth.forgotpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.util.countdownFlow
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

/**
 * Only checks the code is 6 digits locally - there is no separate verify-reset-code endpoint
 * in the API contract (CLAUDE.md §7), so the code's actual validity is confirmed server-side
 * when [com.materialdesign.lumity_app_android.presentation.auth.forgotpassword.ForgotPasswordNewPasswordViewModel]
 * calls reset-password with it.
 */
@HiltViewModel
class ForgotPasswordOtpViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
) : ViewModel() {

    private val email: String = checkNotNull(savedStateHandle["email"])

    private val _uiState = MutableStateFlow(ForgotPasswordOtpUiState(email = email))
    val uiState: StateFlow<ForgotPasswordOtpUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ForgotPasswordOtpEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ForgotPasswordOtpEvent> = _events.asSharedFlow()

    init {
        startResendCountdown()
    }

    fun onCodeChanged(code: String) = _uiState.update { it.copy(code = code) }

    fun onContinueClicked() {
        val state = _uiState.value
        if (!state.canContinue) return
        viewModelScope.launch {
            _events.emit(ForgotPasswordOtpEvent.NavigateToNewPassword(email, state.code))
        }
    }

    fun onResendClicked() {
        if (!_uiState.value.canResend) return
        _uiState.update { it.copy(isResending = true) }
        viewModelScope.launch {
            when (val result = forgotPasswordUseCase(email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isResending = false) }
                    _events.emit(ForgotPasswordOtpEvent.ShowMessage(R.string.message_code_resent))
                    startResendCountdown()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isResending = false) }
                    _events.emit(ForgotPasswordOtpEvent.ShowMessage(result.code.toMessageRes()))
                }
            }
        }
    }

    private fun startResendCountdown() {
        viewModelScope.launch {
            countdownFlow(RESEND_COOLDOWN_SECONDS).collect { remaining ->
                _uiState.update { it.copy(resendSecondsRemaining = remaining) }
            }
        }
    }

    private companion object {
        const val RESEND_COOLDOWN_SECONDS = 60
    }
}
