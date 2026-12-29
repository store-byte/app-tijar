package com.tijar.app.core.error

/**
 * Lightweight exception wrapper carrying a typed [AppError] across repository boundaries.
 */
class AppErrorException(val appError: AppError) : Exception()
