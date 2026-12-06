package org.setu.stocktrack

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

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
}
