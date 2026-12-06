
package org.setu.stocktrack

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StockHistoryActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock_history)

        InventoryStore.loadMovements(this)

        val historyContainer =
            findViewById<LinearLayout>(R.id.historyContainer)

        val dateFormat = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        )

        val movements = InventoryStore.movements
            .sortedByDescending { it.timestamp }

        if (movements.isEmpty()) {
            val emptyMessage = TextView(this).apply {
                text = "No stock movements recorded yet."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(16, 32, 16, 32)
            }

            historyContainer.addView(emptyMessage)
            return
        }

        for (movement in movements) {

            val isAddition = movement.change > 0
            val changeText = if (isAddition) {
                "+${movement.change}"
            } else {
                movement.change.toString()
            }

            val movementText = TextView(this).apply {
                text = """
                    ${movement.productName}
                    SKU: ${movement.sku}

                    ${if (isAddition) "Stock added" else "Stock removed"}: $changeText units
                    Previous quantity: ${movement.previousQuantity}
                    New quantity: ${movement.newQuantity}

                    ${dateFormat.format(Date(movement.timestamp))}
                """.trimIndent()

                textSize = 15f
                setPadding(16, 16, 16, 16)
                setBackgroundColor(0xFFF2F4F7.toInt())
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 16

            historyContainer.addView(movementText, params)
        }
    }
}
