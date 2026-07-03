package com.materialdesign.lumity_app_android.presentation.common

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.materialdesign.lumity_app_android.R
import com.materialdesign.lumity_app_android.core.validation.PasswordStrength

/** Shared by Register and Forgot-Password's new-password screen, which both render the same
 * live strength meter for the same [PasswordStrength] scale. */
data class PasswordStrengthPresentation(
    @param:StringRes val labelRes: Int,
    @param:ColorRes val colorRes: Int,
    val progress: Int,
)

private const val PROGRESS_WEAK = 1
private const val PROGRESS_MEDIUM = 2
private const val PROGRESS_STRONG = 3
private const val PROGRESS_VERY_STRONG = 4

fun PasswordStrength.toPresentation(): PasswordStrengthPresentation = when (this) {
    PasswordStrength.WEAK ->
        PasswordStrengthPresentation(R.string.password_strength_weak, R.color.danger, PROGRESS_WEAK)
    PasswordStrength.MEDIUM ->
        PasswordStrengthPresentation(R.string.password_strength_medium, R.color.warning, PROGRESS_MEDIUM)
    PasswordStrength.STRONG ->
        PasswordStrengthPresentation(R.string.password_strength_strong, R.color.success, PROGRESS_STRONG)
    PasswordStrength.VERY_STRONG ->
        PasswordStrengthPresentation(R.string.password_strength_very_strong, R.color.success, PROGRESS_VERY_STRONG)
}
