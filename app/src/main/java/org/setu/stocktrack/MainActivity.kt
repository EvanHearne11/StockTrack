package org.setu.stocktrack

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import timber.log.Timber

class MainActivity : Activity() {

    private val products = InventoryStore.products
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.plant(Timber.DebugTree())
        Timber.d("StockTrack started")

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
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                productAdapter.filter(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<Button>(R.id.addProductButton).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        findViewById<Button>(R.id.stockHistoryButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, StockHistoryActivity::class.java)
                )
            }
    }

    override fun onResume() {
        super.onResume()

        if (::productAdapter.isInitialized) {
            productAdapter.refresh()
        }
    }
}
