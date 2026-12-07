
package org.setu.stocktrack

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val products = InventoryStore.products
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Timber.plant(Timber.DebugTree())
        Timber.d("StockTrack started")

        setContentView(R.layout.activity_main)

        InventoryStore.load(this)
        InventoryStore.loadMovements(this)

        val recyclerView =
            findViewById<RecyclerView>(R.id.productRecyclerView)

        productAdapter = ProductAdapter(products) { product ->
            val intent = Intent(this, AddProductActivity::class.java)
            intent.putExtra("product_id", product.id)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = productAdapter

        val searchInput = findViewById<EditText>(R.id.searchInput)

        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                productAdapter.filter(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<Button>(R.id.addProductButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, AddProductActivity::class.java)
                )
            }

        findViewById<Button>(R.id.stockHistoryButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, StockHistoryActivity::class.java)
                )
            }

        findViewById<Button>(R.id.mapsButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, MapsActivity::class.java)
                )
            }

        updateDashboard()
    }

    override fun onResume() {
        super.onResume()

        if (::productAdapter.isInitialized) {
            productAdapter.refresh()
            updateDashboard()
        }
    }

    private fun updateDashboard() {

        val totalProducts = products.size

        val totalUnits = products.sumOf {
            it.quantity
        }

        val lowStock = products.count {
            StockValidator.isLowStock(
                it.quantity,
                it.minimumStock
            )
        }

        val totalMovements = InventoryStore.movements.size

        findViewById<TextView>(R.id.totalProducts).text =
            "Products\n$totalProducts"

        findViewById<TextView>(R.id.totalUnits).text =
            "Total Units\n$totalUnits"

        findViewById<TextView>(R.id.lowStockCount).text =
            "Low Stock\n$lowStock"

        findViewById<TextView>(R.id.movementCount).text =
            "Movements\n$totalMovements"

        // Inventory by category
        val categories = products
            .groupBy { it.category }
            .toSortedMap()

        val categoryText = if (categories.isEmpty()) {
            "No inventory available"
        } else {
            categories.map { (category, categoryProducts) ->
                val units = categoryProducts.sumOf {
                    it.quantity
                }

                "$category: ${categoryProducts.size} products, $units units"
            }.joinToString("\n")
        }

        findViewById<TextView>(R.id.categoryBreakdown).text =
            categoryText

        // Recent stock movements
        val dateFormat = SimpleDateFormat(
            "dd MMM, HH:mm",
            Locale.getDefault()
        )

        val recentMovements = InventoryStore.movements
            .sortedByDescending { it.timestamp }
            .take(3)

        val movementText = if (recentMovements.isEmpty()) {
            "No recent movements"
        } else {
            recentMovements.joinToString("\n") { movement ->

                val change = if (movement.change > 0) {
                    "+${movement.change}"
                } else {
                    movement.change.toString()
                }

                val date = dateFormat.format(
                    Date(movement.timestamp)
                )

                "${movement.productName}: $change units ($date)"
            }
        }

        findViewById<TextView>(R.id.recentMovements).text =
            movementText

        Timber.d("Dashboard updated")
    }
}
