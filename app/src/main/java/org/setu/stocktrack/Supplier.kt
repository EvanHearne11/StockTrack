
package org.setu.stocktrack

data class Supplier(
    val id: String,
    val name: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val email: String
)
