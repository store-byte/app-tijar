
package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.core.error.ErrorMapper
import com.tijar.app.domain.model.AuthUser
import com.tijar.app.domain.model.SessionState
import com.tijar.app.domain.model.SignUpOutcome
import com.tijar.app.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Real Supabase Auth implementation backed by supabase-kt v3 [Auth].
 * Never generates mock users or fake sessions.
 */
class AuthRepositoryImpl(
    private val supabaseClient: SupabaseClient?
) : AuthRepository {

    override val isConfigured: Boolean
        get() = supabaseClient != null

    override val sessionState: Flow<SessionState>
        get() {
            val client = supabaseClient
                ?: return flowOf(SessionState.Unconfigured)

            return client.auth.sessionStatus.map { status ->
                when (status) {
                    is SessionStatus.Initializing ->
                        SessionState.Initializing

                    is SessionStatus.Authenticated -> {
                        val user = status.session.user

                        if (user != null) {
                            SessionState.Authenticated(
                                AuthUser(
                                    id = user.id,
                                    email = user.email
                                )
                            )
                        } else {
                            SessionState.NotAuthenticated
                        }
                    }

                    is SessionStatus.NotAuthenticated ->
                        SessionState.NotAuthenticated

                    is SessionStatus.RefreshFailure ->
                        SessionState.SessionExpired
                }
            }
        }

    override suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<AuthUser> {
        val client = supabaseClient
            ?: return Result.failure(
                AppErrorException(AppError.ConfigurationMissing)
            )

        return try {
            client.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }

            val user = client.auth.currentUserOrNull()
                ?: return Result.failure(
                    AppErrorException(AppError.Unauthorized)
                )

            Result.success(
                AuthUser(
                    id = user.id,
                    email = user.email
                )
            )
        } catch (t: Throwable) {
            Result.failure(
                AppErrorException(ErrorMapper.map(t))
            )
        }
    }

    override suspend fun signUpWithEmail(
        email: String,
        password: String
    ): Result<SignUpOutcome> {
        val client = supabaseClient
            ?: return Result.failure(
                AppErrorException(AppError.ConfigurationMissing)
            )

        return try {
            client.auth.signUpWith(
                Email,
                redirectUrl = AUTH_REDIRECT_URL
            ) {
                this.email = email.trim()
                this.password = password
            }

            val activeUser = client.auth.currentUserOrNull()

            if (activeUser != null) {
                Result.success(SignUpOutcome.SIGNED_IN)
            } else {
                Result.success(SignUpOutcome.CONFIRMATION_REQUIRED)
            }
        } catch (t: Throwable) {
            Result.failure(
                AppErrorException(ErrorMapper.map(t))
            )
        }
    }

    override suspend fun sendPasswordResetEmail(
        email: String
    ): Result<Unit> {
        val client = supabaseClient
            ?: return Result.failure(
                AppErrorException(AppError.ConfigurationMissing)
            )

        return try {
            client.auth.resetPasswordForEmail(
                email = email.trim(),
                redirectUrl = PASSWORD_RESET_REDIRECT_URL
            )

            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                AppErrorException(ErrorMapper.map(t))
            )
        }
    }

    override suspend fun refreshSession(): Result<Unit> {
        val client = supabaseClient
            ?: return Result.failure(
                AppErrorException(AppError.ConfigurationMissing)
            )

        return try {
            client.auth.refreshCurrentSession()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                AppErrorException(ErrorMapper.map(t))
            )
        }
    }

    override suspend fun signOut(): Result<Unit> {
        val client = supabaseClient
            ?: return Result.failure(
                AppErrorException(AppError.ConfigurationMissing)
            )

        return try {
            client.auth.signOut()
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(
                AppErrorException(ErrorMapper.map(t))
            )
        }
    }

    companion object {
        private const val AUTH_REDIRECT_URL =
            "com.tijar.app://auth-callback"

        private const val PASSWORD_RESET_REDIRECT_URL =
            AUTH_REDIRECT_URL
    }
}
