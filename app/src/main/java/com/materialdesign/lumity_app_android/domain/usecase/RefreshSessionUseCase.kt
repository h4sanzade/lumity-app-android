package com.materialdesign.lumity_app_android.domain.usecase

import com.materialdesign.lumity_app_android.core.result.AppResult
import com.materialdesign.lumity_app_android.domain.model.AuthErrorCode
import com.materialdesign.lumity_app_android.domain.repository.AuthRepository
import javax.inject.Inject

/** Used by Splash to decide Home vs Welcome: a local token alone doesn't prove the session is
 * still valid server-side, so this exchanges it before routing the user anywhere. */
class RefreshSessionUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): AppResult<Unit> {
        if (!repository.hasSession()) return AppResult.Error(AuthErrorCode.INVALID_CREDENTIALS)
        return repository.refreshSession()
    }
}
