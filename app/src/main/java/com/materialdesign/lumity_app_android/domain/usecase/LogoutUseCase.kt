package com.materialdesign.lumity_app_android.domain.usecase

import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.logout()
}
