package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.core.error.ErrorMapper
import com.tijar.app.domain.repository.ProductRepository
import com.tijar.app.domain.repository.ProductSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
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

    override suspend fun createProduct(
        businessId: String,
        name: String,
        barcode: String?,
        purchasePrice: Double,
        sellingPrice: Double,
        stockQuantity: Double,
        minimumStockQuantity: Double,
        unit: String
    ): Result<Unit> {
        val client = supabaseClient
            ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))
        if (businessId.isBlank() || name.isBlank() || purchasePrice < 0 || sellingPrice < 0 ||
            stockQuantity < 0 || minimumStockQuantity < 0 || unit.isBlank()
        ) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            client.from("products").insert(
                ProductInsert(
                    businessId = businessId,
                    name = name.trim(),
                    barcode = barcode?.trim()?.takeIf { it.isNotEmpty() },
                    purchasePrice = purchasePrice,
                    sellingPrice = sellingPrice,
                    stockQuantity = stockQuantity,
                    minimumStockQuantity = minimumStockQuantity,
                    unit = unit.trim(),
                    isActive = true
                )
            )
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    @Serializable
    private data class ProductInsert(
        @SerialName("business_id") val businessId: String,
        val name: String,
        val barcode: String?,
        @SerialName("purchase_price") val purchasePrice: Double,
        @SerialName("selling_price") val sellingPrice: Double,
        @SerialName("stock_quantity") val stockQuantity: Double,
        @SerialName("min_stock_quantity") val minimumStockQuantity: Double,
        val unit: String,
        @SerialName("is_active") val isActive: Boolean
    )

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
