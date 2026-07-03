package com.materialdesign.lumity_app_android.presentation.home

import androidx.lifecycle.ViewModel
import com.materialdesign.lumity_app_android.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    fun logout() = logoutUseCase()
}
