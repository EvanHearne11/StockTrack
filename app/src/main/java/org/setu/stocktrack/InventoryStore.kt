package org.setu.stocktrack

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date
object InventoryStore {

    val products = mutableListOf<Product>()

    private const val FILE_NAME = "inventory.json"

    fun load(context: Context) {
        val file = File(context.filesDir, FILE_NAME)

        products.clear()

        if (!file.exists()) {
            products.addAll(SampleData.products)
            save(context)
            return
        }

        try {
            val json = JSONArray(file.readText())

            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)

                products.add(
                    Product(
                        id = item.getLong("id"),
                        name = item.getString("name"),
                        sku = item.getString("sku"),
                        category = item.getString("category"),
                        quantity = item.getInt("quantity"),
                        minimumStock = item.getInt("minimumStock"),
                        barcode = item.optString("barcode", ""),
                        imagePath = item.optString("imagePath", "")
                    )
                )
            }
        } catch (e: Exception) {
            products.clear()
            products.addAll(SampleData.products)
            save(context)
        }
    }

    fun save(context: Context) {
        val json = JSONArray()

        for (product in products) {
            val item = JSONObject().apply {
                put("id", product.id)
                put("name", product.name)
                put("sku", product.sku)
                put("category", product.category)
                put("quantity", product.quantity)
                put("minimumStock", product.minimumStock)
                put("barcode", product.barcode)
                put("imagePath", product.imagePath)
            }

            json.put(item)
        }

        File(context.filesDir, FILE_NAME).writeText(json.toString(2))
    }

    val movements = mutableListOf<StockMovement>()

    private const val MOVEMENTS_FILE = "stock_movements.json"


    fun recordMovement(
        context: Context,
        product: Product,
        previousQuantity: Int,
        newQuantity: Int
    ) {
        val difference = newQuantity - previousQuantity

        if (difference == 0) return

        val movement = StockMovement(
            productId = product.id,
            productName = product.name,
            sku = product.sku,
            change = difference,
            previousQuantity = previousQuantity,
            newQuantity = newQuantity,
            timestamp = System.currentTimeMillis()
        )

        movements.add(movement)
        saveMovements(context)
    }

    fun saveMovements(context: Context) {
        val json = JSONArray()

        for (movement in movements) {
            val item = JSONObject().apply {
                put("productId", movement.productId)
                put("productName", movement.productName)
                put("sku", movement.sku)
                put("change", movement.change)
                put("previousQuantity", movement.previousQuantity)
                put("newQuantity", movement.newQuantity)
                put("timestamp", movement.timestamp)
            }

            json.put(item)
        }

        File(context.filesDir, MOVEMENTS_FILE)
            .writeText(json.toString(2))
    }

    fun loadMovements(context: Context) {
        val file = File(context.filesDir, MOVEMENTS_FILE)

        movements.clear()

        if (!file.exists()) return

        try {
            val json = JSONArray(file.readText())

            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)

                movements.add(
                    StockMovement(
                        productId = item.getLong("productId"),
                        productName = item.getString("productName"),
                        sku = item.getString("sku"),
                        change = item.getInt("change"),
                        previousQuantity = item.getInt("previousQuantity"),
                        newQuantity = item.getInt("newQuantity"),
                        timestamp = item.getLong("timestamp")
                    )
                )
            }
        } catch (e: Exception) {
            movements.clear()
        }
    }

}
