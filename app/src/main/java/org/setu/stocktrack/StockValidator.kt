
package org.setu.stocktrack

object StockValidator {

    fun isValidStock(quantity: Int, minimumStock: Int): Boolean {
        return quantity >= 0 && minimumStock >= 0
    }

    fun isLowStock(quantity: Int, minimumStock: Int): Boolean {
        return quantity <= minimumStock
    }
}
