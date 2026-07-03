package com.materialdesign.lumity_app_android.domain.usecase

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, rememberMe: Boolean): AppResult<Unit> =
        repository.login(email, password, rememberMe)
}
