package org.setu.stocktrack

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button

class MainActivity : Activity() {

    private val products = InventoryStore.products
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView =
            findViewById<RecyclerView>(R.id.productRecyclerView)

        productAdapter = ProductAdapter(products) { product ->
            val intent = Intent(this, AddProductActivity::class.java)
            intent.putExtra("product_id", product.id)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = productAdapter

        findViewById<Button>(R.id.addProductButton).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        if (::productAdapter.isInitialized) {
            productAdapter.notifyDataSetChanged()
        }
    }
}
