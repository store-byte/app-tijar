package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.data.remote.BackendContractRegistry
import com.tijar.app.domain.repository.BusinessRepository
import com.tijar.app.domain.repository.BusinessSummary

/**
 * Intentionally blocked from querying `businesses` / `profiles` until the actual
 * SQL schema export is audited and exact column names + RLS policies are verified.
 */
class BusinessRepositoryImpl : BusinessRepository {
    override suspend fun fetchOwnedBusinesses(): Result<List<BusinessSummary>> {
        if (!BackendContractRegistry.SCHEMA_AUDIT_COMPLETE) {
            return Result.failure(AppErrorException(AppError.BackendSchemaPending))
        }
        return Result.success(emptyList())
    }
}
