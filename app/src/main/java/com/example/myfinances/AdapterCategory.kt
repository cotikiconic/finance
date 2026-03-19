package com.example.myfinances

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterCategory(private val categories: MutableList<Category>, val context: Context,
                      private val onItemClick: (Category) -> Unit) : RecyclerView.Adapter<AdapterCategory.CategoryViewHolder>() {

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val allElement: LinearLayout = itemView.findViewById(R.id.itemcate_ll_all)
        val image: ImageView = itemView.findViewById(R.id.itemcate_iv_category)
        val title: TextView = itemView.findViewById(R.id.itemcate_tv_category)
    }

    override fun onCreateViewHolder(parent: ViewGroup,viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.title.text = category.title
        val puth = context.resources.getIdentifier(
            category.image, "drawable", context.packageName)
        holder.image.setImageResource(puth)

        holder.allElement.setOnClickListener {
            onItemClick(category)
        }
    }

    override fun getItemCount() = categories.size
}