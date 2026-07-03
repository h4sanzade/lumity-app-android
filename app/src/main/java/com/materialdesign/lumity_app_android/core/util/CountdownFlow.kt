package com.materialdesign.lumity_app_android.core.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

/**
 * Emits the remaining seconds once per second, from [totalSeconds] down to 0 inclusive.
 *
 * Shared by every screen with a "resend code" countdown (email verification, forgot-password
 * OTP step) so the 60s timing behavior lives in exactly one place.
 */
private const val ONE_SECOND_MS = 1_000L

fun countdownFlow(totalSeconds: Int) = flow {
    for (remaining in totalSeconds downTo 0) {
        emit(remaining)
        if (remaining > 0) delay(ONE_SECOND_MS)
    }
}
