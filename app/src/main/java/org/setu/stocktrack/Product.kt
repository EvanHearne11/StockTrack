package org.setu.stocktrack

data class Product(
    val id: Long,
    val name: String,
    val sku: String,
    val category: String,
    val quantity: Int,
    val minimumStock: Int,
    val barcode: String = "",
    val imagePath: String = ""
)