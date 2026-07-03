package com.materialdesign.lumity_app_android.presentation.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.usecase.RefreshSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashDestination {
    data object Welcome : SplashDestination
    data object Home : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val refreshSessionUseCase: RefreshSessionUseCase,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            // The silent refresh and the minimum splash duration run concurrently so a fast
            // local check never cuts the splash short, and a slow network round trip never
            // extends it further than the refresh call itself needs.
            coroutineScope {
                val refreshDeferred = async { refreshSessionUseCase() }
                delay(MIN_SPLASH_DURATION_MS)
                _destination.value = when (refreshDeferred.await()) {
                    is AppResult.Success -> SplashDestination.Home
                    is AppResult.Error -> SplashDestination.Welcome
                }
            }
        }
    }

    private companion object {
        const val MIN_SPLASH_DURATION_MS = 2_000L
    }
}
