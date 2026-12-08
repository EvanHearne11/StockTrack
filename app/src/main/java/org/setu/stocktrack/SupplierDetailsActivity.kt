package org.setu.stocktrack

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class SupplierDetailsActivity : Activity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_supplier_details)

        val supplierName = intent.getStringExtra("supplierName")
        val supplierDescription = intent.getStringExtra("supplierDescription")
        val supplierPhone = intent.getStringExtra("supplierPhone")
        val supplierEmail = intent.getStringExtra("supplierEmail")

        findViewById<TextView>(R.id.supplierNameText).text =
            supplierName ?: "Unknown Supplier"

        findViewById<TextView>(R.id.supplierDescriptionText).text =
            "Category: ${supplierDescription ?: "Not available"}"

        findViewById<TextView>(R.id.supplierPhoneText).text =
            "Phone: ${supplierPhone ?: "Not available"}"

        findViewById<TextView>(R.id.supplierEmailText).text =
            "Email: ${supplierEmail ?: "Not available"}"

    }
}
