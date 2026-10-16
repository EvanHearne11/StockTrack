package org.setu.stocktrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val productName: TextView =
            itemView.findViewById(R.id.productName)

        val productDetails: TextView =
            itemView.findViewById(R.id.productDetails)

        val productQuantity: TextView =
            itemView.findViewById(R.id.productQuantity)

        val lowStockWarning: TextView =
            itemView.findViewById(R.id.lowStockWarning)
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
        val product = products[position]

        holder.productName.text = product.name
        holder.productDetails.text =
            "SKU: ${product.sku} | Category: ${product.category}"
        holder.productQuantity.text =
            "Quantity: ${product.quantity}"

        if (product.quantity <= product.minimumStock) {
            holder.lowStockWarning.visibility = View.VISIBLE
            holder.lowStockWarning.text =
                "LOW STOCK — Minimum: ${product.minimumStock}"
        } else {
            holder.lowStockWarning.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onProductClick(product)
        }
    }

    override fun getItemCount(): Int = products.size
}
