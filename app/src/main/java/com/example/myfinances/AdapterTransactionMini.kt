package com.example.myfinances

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.UiContext
import androidx.appcompat.view.menu.MenuView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AdapterTransactionMini(private val transactions: MutableList<Transaction>, val context: Context,
    private val onItemClick: (Transaction) -> Unit)
    : RecyclerView.Adapter<AdapterTransactionMini.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amount: TextView = itemView.findViewById(R.id.itemmini_tv_amount)
        val category: TextView = itemView.findViewById(R.id.itemmini_tv_category)
        val categoryImage: ImageView = itemView.findViewById(R.id.itemmini_iv_category)
        val date: TextView = itemView.findViewById(R.id.itemmini_tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup,viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transactionmini, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]

        var money = FormatedMoney(transaction.amount)
        holder.amount.text = money.formatedToMoney()

        holder.category.text = transaction.category
        val puth = context.resources.getIdentifier(
            transaction.categoryImage, "drawable", context.packageName)
        holder.categoryImage.setImageResource(puth)

        val dateFormated = FormatedDate(transaction.date)
        holder.date.text = dateFormated.formatedDate()
    }

    override fun getItemCount() = transactions.size

}