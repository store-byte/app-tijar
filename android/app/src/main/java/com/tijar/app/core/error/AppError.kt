package com.tijar.app.core.error

import androidx.annotation.StringRes
import com.tijar.app.R

/**
 * Centralized typed error hierarchy for TIJAR.
 * Errors are never silently swallowed and never expose secrets or raw SQL tokens.
 */
sealed class AppError(@StringRes val messageResId: Int) {
    data object Network : AppError(R.string.error_network)
    data object Unauthorized : AppError(R.string.error_unauthorized)
    data object InvalidCredentials : AppError(R.string.error_invalid_credentials)
    data object EmailNotConfirmed : AppError(R.string.error_email_not_confirmed)
    data object WeakPassword : AppError(R.string.error_weak_password)
    data object UserAlreadyExists : AppError(R.string.error_user_exists)
    data object SessionExpired : AppError(R.string.error_session_expired)
    data object Forbidden : AppError(R.string.error_forbidden)
    data object ConfigurationMissing : AppError(R.string.error_config_missing)
    data object Validation : AppError(R.string.error_validation)
    data object DuplicateOperation : AppError(R.string.error_duplicate)
    data object BackendSchemaPending : AppError(R.string.error_schema_pending)
    data object Server : AppError(R.string.error_server)
    data object Unknown : AppError(R.string.error_unknown)
}
