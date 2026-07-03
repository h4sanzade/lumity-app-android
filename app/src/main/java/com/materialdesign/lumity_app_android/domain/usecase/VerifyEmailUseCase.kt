package com.materialdesign.lumity_app_android.domain.usecase

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyEmailUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, code: String): AppResult<Unit> =
        repository.verifyEmail(email, code)
}
