package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.core.error.ErrorMapper
import com.tijar.app.domain.repository.BusinessRepository
import com.tijar.app.domain.repository.BusinessSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.result.decodeList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Loads only businesses owned by the currently authenticated user.
 * The owner_id predicate is explicit even though the table is also protected by RLS.
 */
class BusinessRepositoryImpl(
    private val supabaseClient: SupabaseClient?
) : BusinessRepository {

    override suspend fun fetchOwnedBusinesses(): Result<List<BusinessSummary>> {
        val client = supabaseClient
            ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))

        val userId = client.auth.currentUserOrNull()?.id
            ?: return Result.failure(AppErrorException(AppError.Unauthorized))

        return try {
            val rows = client.from("businesses")
                .select {
                    filter {
                        eq("owner_id", userId)
                    }
                }
                .decodeList<BusinessRow>()

            Result.success(
                rows.map { row ->
                    BusinessSummary(
                        id = row.id,
                        displayName = row.businessName.ifBlank { "Business" }
                    )
                }
            )
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    @Serializable
    private data class BusinessRow(
        val id: String,
        @SerialName("business_name") val businessName: String
    )
}
