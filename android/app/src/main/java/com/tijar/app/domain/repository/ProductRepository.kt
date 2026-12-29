package com.tijar.app.domain.repository

/** Product operations scoped to a business; backend RLS enforces tenant isolation. */
interface ProductRepository {
    suspend fun fetchActiveProducts(businessId: String): Result<List<ProductSummary>>
    suspend fun createProduct(
        businessId: String,
        name: String,
        barcode: String?,
        purchasePrice: Double,
        sellingPrice: Double,
        stockQuantity: Double,
        minimumStockQuantity: Double,
        unit: String
    ): Result<Unit>
}

data class ProductSummary(
    val id: String,
    val name: String,
    val barcode: String?,
    val sellingPrice: Double,
    val stockQuantity: Double,
    val minimumStockQuantity: Double,
    val unit: String
)
