package com.materialdesign.lumity_app_android.presentation.auth.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.core.util.countdownFlow
import com.materialdesign.lumity_app_android.domain.usecase.ResendVerificationCodeUseCase
import com.materialdesign.lumity_app_android.domain.usecase.VerifyEmailUseCase
import com.materialdesign.lumity_app_android.presentation.common.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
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
class VerifyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val resendVerificationCodeUseCase: ResendVerificationCodeUseCase,
) : ViewModel() {

    private val email: String = checkNotNull(savedStateHandle["email"])

    private val _uiState = MutableStateFlow(VerifyUiState(email = email))
    val uiState: StateFlow<VerifyUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<VerifyEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<VerifyEvent> = _events.asSharedFlow()

    init {
        startResendCountdown()
    }

    fun onCodeChanged(code: String) {
        _uiState.update { it.copy(code = code, otpError = null) }
    }

    fun onVerifyClicked() {
        val state = _uiState.value
        if (!state.canSubmit) return

        _uiState.update { it.copy(isVerifying = true, otpError = null) }
        viewModelScope.launch {
            when (val result = verifyEmailUseCase(email, state.code)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isVerifying = false, showSuccess = true) }
                    delay(SUCCESS_ANIMATION_DELAY_MS)
                    _events.emit(VerifyEvent.NavigateHome)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isVerifying = false, otpError = result.code.toMessageRes())
                }
            }
        }
    }

    fun onResendClicked() {
        if (!_uiState.value.canResend) return
        _uiState.update { it.copy(isResending = true) }
        viewModelScope.launch {
            when (val result = resendVerificationCodeUseCase(email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isResending = false) }
                    _events.emit(VerifyEvent.ShowMessage(R.string.message_code_resent))
                    startResendCountdown()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isResending = false) }
                    _events.emit(VerifyEvent.ShowMessage(result.code.toMessageRes()))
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
        const val SUCCESS_ANIMATION_DELAY_MS = 1_200L
    }
}
