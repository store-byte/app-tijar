package com.tijar.app.core.state

import com.tijar.app.core.error.AppError

/**
 * Explicit UI state model shared across TIJAR ViewModels.
 * Keeps loading, empty, success, and failure states mutually exclusive.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val error: AppError) : UiState<Nothing>
}
