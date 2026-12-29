package com.tijar.app.presentation.auth

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tijar.app.R
import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.domain.model.SessionState
import com.tijar.app.domain.model.SignUpOutcome
import com.tijar.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    @StringRes val errorMessageRes: Int? = null,
    @StringRes val infoMessageRes: Int? = null,
    val isConfigured: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.sessionState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = if (authRepository.isConfigured) {
                SessionState.Initializing
            } else {
                SessionState.Unconfigured
            }
        )

    private val _uiState = MutableStateFlow(AuthUiState(isConfigured = authRepository.isConfigured))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessageRes = null, infoMessageRes = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessageRes = null, infoMessageRes = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessageRes = null, infoMessageRes = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessageRes = null, infoMessageRes = null) }
    }

    fun signIn() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        if (emailError != null) {
            _uiState.update { it.copy(errorMessageRes = emailError, infoMessageRes = null) }
            return
        }
        if (current.password.length < MIN_PASSWORD_LENGTH) {
            _uiState.update {
                it.copy(errorMessageRes = R.string.validation_password_short, infoMessageRes = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null, infoMessageRes = null) }
            val result = authRepository.signInWithEmail(current.email, current.password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, password = "", confirmPassword = "") }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessageRes = extractMessageRes(throwable))
                    }
                }
            )
        }
    }

    fun signUp() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        if (emailError != null) {
            _uiState.update { it.copy(errorMessageRes = emailError, infoMessageRes = null) }
            return
        }
        if (current.password.length < MIN_PASSWORD_LENGTH) {
            _uiState.update {
                it.copy(errorMessageRes = R.string.validation_password_short, infoMessageRes = null)
            }
            return
        }
        if (current.password != current.confirmPassword) {
            _uiState.update {
                it.copy(errorMessageRes = R.string.validation_passwords_mismatch, infoMessageRes = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null, infoMessageRes = null) }
            val result = authRepository.signUpWithEmail(current.email, current.password)
            result.fold(
                onSuccess = { outcome ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            confirmPassword = "",
                            infoMessageRes = if (outcome == SignUpOutcome.CONFIRMATION_REQUIRED) {
                                R.string.auth_signup_confirmation
                            } else {
                                null
                            }
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessageRes = extractMessageRes(throwable))
                    }
                }
            )
        }
    }

    fun sendPasswordReset() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        if (emailError != null) {
            _uiState.update { it.copy(errorMessageRes = emailError, infoMessageRes = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null, infoMessageRes = null) }
            val result = authRepository.sendPasswordResetEmail(current.email)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, infoMessageRes = R.string.auth_reset_sent)
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessageRes = extractMessageRes(throwable))
                    }
                }
            )
        }
    }

    fun retrySessionRefresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            val result = authRepository.refreshSession()
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessageRes = extractMessageRes(throwable))
                    }
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null, infoMessageRes = null) }
            val result = authRepository.signOut()
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, password = "", confirmPassword = "")
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessageRes = extractMessageRes(throwable))
                    }
                }
            )
        }
    }

    private fun validateEmail(email: String): Int? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            R.string.validation_email_invalid
        } else {
            null
        }
    }

    @StringRes
    private fun extractMessageRes(throwable: Throwable): Int =
        if (throwable is AppErrorException) {
            throwable.appError.messageResId
        } else {
            AppError.Unknown.messageResId
        }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                "Unsupported ViewModel class: ${modelClass.name}"
            }
            return AuthViewModel(authRepository) as T
        }
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 6
    }
}
