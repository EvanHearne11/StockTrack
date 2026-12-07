
package org.setu.stocktrack

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.app.AlertDialog
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class ProductAdapter(
    private val products: MutableList<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var displayedProducts = products.toList()

    class ProductViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val productImage: ImageView =
            itemView.findViewById(R.id.productImage)

        val productName: TextView =
            itemView.findViewById(R.id.productName)

        val productDetails: TextView =
            itemView.findViewById(R.id.productDetails)

        val productQuantity: TextView =
            itemView.findViewById(R.id.productQuantity)

        val lowStockWarning: TextView =
            itemView.findViewById(R.id.lowStockWarning)


        val stockInButton: Button =
            itemView.findViewById(R.id.stockInButton)

        val stockOutButton: Button =
            itemView.findViewById(R.id.stockOutButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)

        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        val product = displayedProducts[position]

        holder.productName.text = product.name
        holder.productDetails.text =
            "SKU: ${product.sku} | Category: ${product.category}"
        holder.productQuantity.text =
            "Quantity: ${product.quantity}"

        if (product.imagePath.isNotBlank()) {
            try {
                holder.productImage.setImageURI(
                    Uri.parse(product.imagePath)
                )
            } catch (e: Exception) {
                holder.productImage.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
        } else {
            holder.productImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        if (StockValidator.isLowStock(
                product.quantity,
                product.minimumStock
            )
        ) {
            holder.lowStockWarning.visibility = View.VISIBLE
            holder.lowStockWarning.text =
                "LOW STOCK — Minimum: ${product.minimumStock}"
        } else {
            holder.lowStockWarning.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onProductClick(product)
        }

        holder.stockInButton.setOnClickListener {
            showStockDialog(holder, product, true)
        }

        holder.stockOutButton.setOnClickListener {
            showStockDialog(holder, product, false)
        }
    }

    private fun showStockDialog(
        holder: ProductViewHolder,
        product: Product,
        isStockIn: Boolean
    ) {
        val context = holder.itemView.context

        val quantityInput = EditText(context).apply {
            hint = "Enter quantity"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        val title = if (isStockIn) {
            "Stock In - ${product.name}"
        } else {
            "Stock Out - ${product.name}"
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setView(quantityInput)
            .setPositiveButton("Confirm", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val amount = quantityInput.text.toString().toIntOrNull()

                    if (amount == null || amount <= 0) {
                        quantityInput.error = "Enter a valid quantity"
                        return@setOnClickListener
                    }

                    val previousQuantity = product.quantity

                    val newQuantity = if (isStockIn) {
                        previousQuantity + amount
                    } else {
                        previousQuantity - amount
                    }

                    if (newQuantity < 0) {
                        quantityInput.error = "Not enough stock available"
                        return@setOnClickListener
                    }

                    val index = products.indexOfFirst {
                        it.id == product.id
                    }

                    if (index != -1) {
                        val updatedProduct = product.copy(
                            quantity = newQuantity
                        )

                        products[index] = updatedProduct

                        InventoryStore.save(context)

                        InventoryStore.recordMovement(
                            context,
                            updatedProduct,
                            previousQuantity,
                            newQuantity
                        )

                        refresh()

                        Toast.makeText(
                            context,
                            "Stock updated successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        dialog.dismiss()
                    }
                }
        }

        dialog.show()
    }

    override fun getItemCount(): Int = displayedProducts.size

    fun filter(query: String) {
        displayedProducts = if (query.isBlank()) {
            products.toList()
        } else {
            products.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                        product.sku.contains(query, ignoreCase = true)
            }
        }

        notifyDataSetChanged()
    }

    fun refresh() {
        filter("")
    }
}
