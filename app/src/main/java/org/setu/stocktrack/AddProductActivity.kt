package org.setu.stocktrack

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import timber.log.Timber

class AddProductActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val skuInput = findViewById<EditText>(R.id.skuInput)
        val categoryInput = findViewById<EditText>(R.id.categoryInput)
        val quantityInput = findViewById<EditText>(R.id.quantityInput)
        val minimumStockInput =
            findViewById<EditText>(R.id.minimumStockInput)

        val saveButton = findViewById<Button>(R.id.saveProductButton)
        val deleteButton = findViewById<Button>(R.id.deleteProductButton)

        val productId = intent.getLongExtra("product_id", -1L)

        val existingProduct = InventoryStore.products
            .find { it.id == productId }

        if (existingProduct != null) {
            title = "Edit Product"

            nameInput.setText(existingProduct.name)
            skuInput.setText(existingProduct.sku)
            categoryInput.setText(existingProduct.category)
            quantityInput.setText(existingProduct.quantity.toString())
            minimumStockInput.setText(
                existingProduct.minimumStock.toString()
            )

            saveButton.text = "Update Product"
            deleteButton.visibility = View.VISIBLE

            deleteButton.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Delete product")
                    .setMessage(
                        "Are you sure you want to delete ${existingProduct.name}?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ ->
                InventoryStore.products.removeAll {
                    it.id == existingProduct.id
                }

                        InventoryStore.save(this)
                        Timber.d("Product deleted: %s", existingProduct.name)
                        finish()
            }
                    .show()
            }
        } else {
            title = "Add Product"
            deleteButton.visibility = View.GONE
        }

        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val sku = skuInput.text.toString().trim()
            val category = categoryInput.text.toString().trim()
            val quantity = quantityInput.text.toString().toIntOrNull()
            val minimumStock =
                minimumStockInput.text.toString().toIntOrNull()

            if (name.isBlank() || sku.isBlank() || category.isBlank()) {
                Toast.makeText(
                    this,
                    "Please complete all product details",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (quantity == null || minimumStock == null ||
                !StockValidator.isValidStock(quantity, minimumStock)
            ) {
                Toast.makeText(
                    this,
                    "Enter valid, non-negative stock values",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val updatedProduct = Product(
                id = existingProduct?.id ?: System.currentTimeMillis(),
                name = name,
                sku = sku,
                category = category,
                quantity = quantity,
                minimumStock = minimumStock
            )

            if (existingProduct == null) {
                InventoryStore.products.add(updatedProduct)
            } else {
                val index = InventoryStore.products.indexOfFirst {
                    it.id == existingProduct.id
                }

                if (index != -1) {
                    InventoryStore.products[index] = updatedProduct
                }
            }

            InventoryStore.save(this)
            Timber.d("Product saved: %s", updatedProduct.name)
            finish()
        }
    }
}
