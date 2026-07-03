package com.materialdesign.lumity_app_android.domain.usecase

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.model.RegisterParams
import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(params: RegisterParams): AppResult<Unit> = repository.register(params)
}
