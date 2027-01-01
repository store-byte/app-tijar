package com.tijar.app.domain.repository

/** Product operations scoped to a business; backend RLS remains the tenant boundary. */
interface ProductRepository {
    suspend fun fetchActiveProducts(businessId: String): Result<List<ProductSummary>>
    suspend fun updateProduct(
        businessId: String,
        productId: String,
        name: String,
        barcode: String?,
        purchasePrice: Double,
        sellingPrice: Double,
        minimumStockQuantity: Double,
        unit: String
    ): Result<Unit>
    suspend fun archiveProduct(businessId: String, productId: String): Result<Unit>
    suspend fun adjustStock(businessId: String, productId: String, movementType: String, quantity: Double, note: String?): Result<Unit>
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
    val purchasePrice: Double,
    val sellingPrice: Double,
    val stockQuantity: Double,
    val minimumStockQuantity: Double,
    val unit: String
)
