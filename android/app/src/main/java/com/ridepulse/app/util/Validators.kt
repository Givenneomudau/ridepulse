package com.ridepulse.app.util

/**
 * Client-side input validation. This mirrors (but does not replace) the
 * server-side validation in the REST API — validating early gives instant
 * feedback and stops obviously-invalid requests from ever crashing a screen
 * or hitting the network.
 */
object Validators {

    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun emailError(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !EMAIL_REGEX.matches(email.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun passwordError(password: String): String? = when {
        password.isBlank() -> "Password is required"
        password.length < 8 -> "Password must be at least 8 characters"
        password.none { it.isDigit() } -> "Password must include at least one number"
        else -> null
    }

    fun nameError(name: String): String? = when {
        name.isBlank() -> "Name is required"
        name.trim().length < 2 -> "Name must be at least 2 characters"
        else -> null
    }

    fun confirmPasswordError(password: String, confirm: String): String? = when {
        confirm.isBlank() -> "Please confirm your password"
        confirm != password -> "Passwords do not match"
        else -> null
    }
}
