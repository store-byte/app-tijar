package com.tijar.app.data.repository

import com.tijar.app.core.error.AppError
import com.tijar.app.core.error.AppErrorException
import com.tijar.app.core.error.ErrorMapper
import com.tijar.app.domain.repository.ProductRepository
import com.tijar.app.domain.repository.ProductSummary
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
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
                ProductSummary(row.id, row.name, row.categoryId, row.barcode, row.description, row.purchasePrice, row.sellingPrice, row.stockQuantity, row.minimumStockQuantity, row.unit)
            })
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    override suspend fun updateProduct(
        businessId: String,
        productId: String,
        categoryId: String?,
        description: String?,
        name: String,
        barcode: String?,
        purchasePrice: Double,
        sellingPrice: Double,
        minimumStockQuantity: Double,
        unit: String
    ): Result<Unit> {
        val client = supabaseClient ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))
        if (businessId.isBlank() || productId.isBlank() || name.isBlank() || !purchasePrice.isFinite() ||
            !sellingPrice.isFinite() || !minimumStockQuantity.isFinite() || purchasePrice < 0 ||
            sellingPrice < 0 || minimumStockQuantity < 0 || unit.isBlank()
        ) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            client.postgrest.rpc("update_product", buildJsonObject {
                put("p_business_id", businessId)
                put("p_product_id", productId)
                put("p_category_id", categoryId)
                put("p_name", name.trim())
                put("p_barcode", barcode?.trim()?.takeIf { it.isNotEmpty() })
                put("p_description", description)
                put("p_purchase_price", purchasePrice)
                put("p_selling_price", sellingPrice)
                put("p_min_stock_quantity", minimumStockQuantity)
                put("p_unit", unit.trim())
            })
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    override suspend fun archiveProduct(businessId: String, productId: String): Result<Unit> {
        val client = supabaseClient ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))
        if (businessId.isBlank() || productId.isBlank()) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            client.postgrest.rpc("archive_product", buildJsonObject {
                put("p_business_id", businessId)
                put("p_product_id", productId)
            })
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    override suspend fun adjustStock(
        businessId: String,
        productId: String,
        movementType: String,
        quantity: Double,
        note: String?
    ): Result<Unit> {
        val client = supabaseClient ?: return Result.failure(AppErrorException(AppError.ConfigurationMissing))
        if (businessId.isBlank() || productId.isBlank() || movementType !in setOf("in", "out") ||
            quantity <= 0 || !quantity.isFinite()
        ) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            client.postgrest.rpc("adjust_stock", buildJsonObject {
                put("p_business_id", businessId)
                put("p_product_id", productId)
                put("p_movement_type", movementType)
                put("p_quantity", quantity)
                put("p_note", note?.trim()?.takeIf { it.isNotEmpty() })
            })
            Result.success(Unit)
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
        if (businessId.isBlank() || name.isBlank() || !purchasePrice.isFinite() ||
            !sellingPrice.isFinite() || !stockQuantity.isFinite() || !minimumStockQuantity.isFinite() ||
            purchasePrice < 0 || sellingPrice < 0 || stockQuantity < 0 || minimumStockQuantity < 0 || unit.isBlank()
        ) return Result.failure(AppErrorException(AppError.Validation))
        return try {
            val created = client.postgrest.rpc(
                "create_product",
                buildJsonObject {
                    put("p_business_id", businessId)
                    put("p_category_id", null as String?)
                    put("p_name", name.trim())
                    put("p_barcode", barcode?.trim()?.takeIf { it.isNotEmpty() })
                    put("p_description", null as String?)
                    put("p_purchase_price", purchasePrice)
                    put("p_selling_price", sellingPrice)
                    put("p_min_stock_quantity", minimumStockQuantity)
                    put("p_unit", unit.trim())
                }
            )
            if (stockQuantity > 0) {
                val createdJson = kotlinx.serialization.json.Json.parseToJsonElement(created.data)
                val productId = when (createdJson) {
                    is kotlinx.serialization.json.JsonObject -> createdJson["id"]?.toString()?.trim('"')
                        ?: createdJson["product_id"]?.toString()?.trim('"')
                    is kotlinx.serialization.json.JsonPrimitive -> createdJson.content
                    else -> null
                } ?: throw IllegalStateException("Product creation did not return a product id.")
                client.postgrest.rpc(
                    "adjust_stock",
                    buildJsonObject {
                        put("p_business_id", businessId)
                        put("p_product_id", productId)
                        put("p_movement_type", "in")
                        put("p_quantity", stockQuantity)
                        put("p_note", "Initial stock")
                    }
                )
            }
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(AppErrorException(ErrorMapper.map(throwable)))
        }
    }

    @Serializable
    private data class ProductRow(
        val id: String,
        val name: String,
        @SerialName("category_id") val categoryId: String? = null,
        val barcode: String? = null,
        val description: String? = null,
        @SerialName("purchase_price") val purchasePrice: Double,
        @SerialName("selling_price") val sellingPrice: Double,
        @SerialName("stock_quantity") val stockQuantity: Double,
        @SerialName("min_stock_quantity") val minimumStockQuantity: Double,
        val unit: String
    )
}
