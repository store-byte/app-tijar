package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.core.error.ErrorMapper
import com.tijar.app.domain.repository.ProductRepository
import com.tijar.app.domain.repository.ProductSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Reads active products scoped to a business; RLS remains the tenant boundary. */
class ProductRepositoryImpl(private val supabaseClient: SupabaseClient?) : ProductRepository {
    override suspend fun fetchActiveProducts(businessId: String): Result<List<ProductSummary>> {
        val client = supabaseClient
            ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))
        if (businessId.isBlank()) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            val rows = client.from("products").select {
                filter {
                    eq("business_id", businessId)
                    eq("is_active", true)
                }
            }.decodeList<ProductRow>()
            Result.success(rows.map { row ->
                ProductSummary(row.id, row.name, row.barcode, row.sellingPrice, row.stockQuantity, row.minimumStockQuantity, row.unit)
            })
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    @Serializable
    private data class ProductRow(
        val id: String,
        val name: String,
        val barcode: String? = null,
        @SerialName("selling_price") val sellingPrice: Double,
        @SerialName("stock_quantity") val stockQuantity: Double,
        @SerialName("min_stock_quantity") val minimumStockQuantity: Double,
        val unit: String
    )
}
