package com.tijar.app.domain.model

/**
 * Authenticated user projection exposed to the domain and presentation layers.
 * Contains no access tokens or refresh tokens.
 */
data class AuthUser(
    val id: String,
    val email: String?
)

/**
 * Explicit session lifecycle state driven by Supabase Auth [SessionStatus].
 */
sealed interface SessionState {
    data object Unconfigured : SessionState
    data object Initializing : SessionState
    data class Authenticated(val user: AuthUser) : SessionState
    data object NotAuthenticated : SessionState
    data object SessionExpired : SessionState
}

/**
 * Result of sign-up when email confirmation may be required by backend settings.
 */
enum class SignUpOutcome {
    SIGNED_IN,
    CONFIRMATION_REQUIRED
}
