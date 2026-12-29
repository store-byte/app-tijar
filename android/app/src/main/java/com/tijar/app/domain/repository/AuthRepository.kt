package com.tijar.app.domain.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.domain.model.AuthUser
import com.tijar.app.domain.model.SessionState
import com.tijar.app.domain.model.SignUpOutcome
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isConfigured: Boolean
    val sessionState: Flow<SessionState>

    suspend fun signInWithEmail(email: String, password: String): Result<AuthUser>
    suspend fun signUpWithEmail(email: String, password: String): Result<SignUpOutcome>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun refreshSession(): Result<Unit>
    suspend fun signOut(): Result<Unit>
}

sealed class RepositoryResult<out T> {
    data class Success<T>(val data: T) : RepositoryResult<T>()
    data class Failure(val error: AppError) : RepositoryResult<Nothing>()
}
