package com.tijar.app.core.error

import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.exception.AuthSessionMissingException
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import java.io.IOException
import kotlinx.coroutines.CancellationException

/**
 * Maps SDK, HTTP, and I/O throwables to localized [AppError] instances.
 * Always rethrows [CancellationException] so coroutine structured concurrency is preserved.
 */
object ErrorMapper {

    fun map(throwable: Throwable): AppError {
        if (throwable is CancellationException) throw throwable

        return when (throwable) {
            is AuthWeakPasswordException -> AppError.WeakPassword
            is AuthSessionMissingException -> AppError.SessionExpired
            is AuthRestException -> mapAuthRestError(throwable)
            is RestException -> mapHttpStatus(throwable.statusCode)
            is HttpRequestException -> AppError.Network
            is IOException -> AppError.Network
            else -> AppError.Unknown
        }
    }

    private fun mapAuthRestError(error: AuthRestException): AppError {
        val code = error.errorCode?.name?.lowercase().orEmpty()
        val message = error.message.orEmpty().lowercase()

        return when {
            code.contains("invalid_credentials") || code.contains("invalidcredentials") ||
                message.contains("invalid login credentials") ->
                AppError.InvalidCredentials
            code.contains("email_not_confirmed") || code.contains("emailnotconfirmed") ||
                message.contains("email not confirmed") ->
                AppError.EmailNotConfirmed
            code.contains("user_already_exists") || code.contains("useralreadyexists") ||
                code.contains("email_exists") || code.contains("emailexists") ||
                message.contains("already registered") ->
                AppError.UserAlreadyExists
            code.contains("weak_password") || code.contains("weakpassword") ->
                AppError.WeakPassword
            code.contains("session_expired") || code.contains("sessionexpired") ||
                code.contains("refresh_token") || code.contains("refreshtoken") ->
                AppError.SessionExpired
            else -> mapHttpStatus(error.statusCode)
        }
    }

    private fun mapHttpStatus(statusCode: Int): AppError = when (statusCode) {
        400, 422 -> AppError.Validation
        401 -> AppError.Unauthorized
        403 -> AppError.Forbidden
        409 -> AppError.DuplicateOperation
        in 500..599 -> AppError.Server
        else -> AppError.Unknown
    }
}
