
package org.setu.stocktrack

object SampleData {

    val products = listOf(
        Product(
            id = 1L,
            name = "Wireless Mouse",
            sku = "ELEC-001",
            category = "Electronics",
            quantity = 25,
            minimumStock = 5
        ),
        Product(
            id = 2L,
            name = "USB-C Cable",
            sku = "ELEC-002",
            category = "Electronics",
            quantity = 3,
            minimumStock = 10
        ),
        Product(
            id = 3L,
            name = "Notebook",
            sku = "STAT-001",
            category = "Stationery",
            quantity = 40,
            minimumStock = 10
        )
    )
}
