package com.tijar.app.domain.repository

import com.tijar.app.core.error.AppError

/**
 * Placeholder contract for authenticated business lookup & selection.
 *
 * No columns on `businesses` or `profiles` are queried until the actual SQL
 * schema export is provided and verified (prevents guessing schema fields).
 */
interface BusinessRepository {
    suspend fun fetchOwnedBusinesses(): Result<List<BusinessSummary>>
}

data class BusinessSummary(
    val id: String,
    val displayName: String
)

class SchemaAuditPendingException(val error: AppError = AppError.BackendSchemaPending) : Exception()
