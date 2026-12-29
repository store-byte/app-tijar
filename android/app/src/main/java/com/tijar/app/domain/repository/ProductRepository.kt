package com.tijar.app.domain.repository

/** Read-only product queries; writes remain behind audited server RPC signatures. */
interface ProductRepository {
    suspend fun fetchActiveProducts(businessId: String): Result<List<ProductSummary>>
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
