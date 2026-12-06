package org.setu.stocktrack

data class StockMovement(
    val productId: Long,
    val productName: String,
    val sku: String,
    val change: Int,
    val previousQuantity: Int,
    val newQuantity: Int,
    val timestamp: Long
)