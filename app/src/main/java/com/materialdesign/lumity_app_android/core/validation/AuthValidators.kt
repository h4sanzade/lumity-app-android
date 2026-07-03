package com.materialdesign.lumity_app_android.core.validation

import android.util.Patterns

/**
 * Client-side field validation shared by Login/Register/Forgot-Password. This is a UX layer
 * only - the server always re-validates (CLAUDE.md §3.4) - so these rules exist to give
 * immediate feedback, not to enforce security.
 */
object AuthValidators {

    private const val PASSWORD_MIN_LENGTH = 8
    private const val PASSWORD_MAX_LENGTH = 64

    fun isEmailValid(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun isPasswordValid(password: String): Boolean =
        password.length in PASSWORD_MIN_LENGTH..PASSWORD_MAX_LENGTH

    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean =
        password.isNotEmpty() && password == confirmPassword
}

enum class PasswordStrength { WEAK, MEDIUM, STRONG, VERY_STRONG }

private const val STRENGTH_LENGTH_THRESHOLD = 8
private const val STRENGTH_LONG_LENGTH_THRESHOLD = 12
private const val STRENGTH_WEAK_MAX_SCORE = 1
private const val STRENGTH_MEDIUM_SCORE = 2
private const val STRENGTH_STRONG_MAX_SCORE = 4

/** Simple composite scoring: length + character-class variety. Used for the live strength
 * indicator on Register/Reset-Password - not a security boundary, just UX feedback. */
fun calculatePasswordStrength(password: String): PasswordStrength {
    if (password.isEmpty()) return PasswordStrength.WEAK

    var score = 0
    if (password.length >= STRENGTH_LENGTH_THRESHOLD) score++
    if (password.length >= STRENGTH_LONG_LENGTH_THRESHOLD) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++

    return when {
        score <= STRENGTH_WEAK_MAX_SCORE -> PasswordStrength.WEAK
        score == STRENGTH_MEDIUM_SCORE -> PasswordStrength.MEDIUM
        score in (STRENGTH_MEDIUM_SCORE + 1)..STRENGTH_STRONG_MAX_SCORE -> PasswordStrength.STRONG
        else -> PasswordStrength.VERY_STRONG
    }
}
