package org.setu.stocktrack

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StockValidatorTest {

    @Test
    fun validStockReturnsTrue() {
        assertTrue(StockValidator.isValidStock(10, 5))
    }

    @Test
    fun negativeQuantityReturnsFalse() {
        assertFalse(StockValidator.isValidStock(-1, 5))
    }

    @Test
    fun negativeMinimumStockReturnsFalse() {
        assertFalse(StockValidator.isValidStock(10, -1))
    }

    @Test
    fun quantityBelowMinimumIsLowStock() {
        assertTrue(StockValidator.isLowStock(3, 10))
    }

    @Test
    fun quantityAtMinimumIsLowStock() {
        assertTrue(StockValidator.isLowStock(10, 10))
    }

    @Test
    fun quantityAboveMinimumIsNotLowStock() {
        assertFalse(StockValidator.isLowStock(15, 10))
    }
}
