package com.example.myfinances

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterTransactionMaxi(val transactions: MutableList<Transaction>, val context: Context,
                             private val longClick: (Transaction) -> Unit):
    RecyclerView.Adapter<AdapterTransactionMaxi.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val allElement: LinearLayout = itemView.findViewById(R.id.itemmaxi_ll_all)
        val categoryImage: ImageView = itemView.findViewById(R.id.itemmaxi_iv_category)
        val category: TextView = itemView.findViewById(R.id.itemmaxi_tv_category)
        val date: TextView = itemView.findViewById(R.id.itemmaxi_tv_date)
        val amount: TextView = itemView.findViewById(R.id.itemmaxi_tv_amount)
        val comment: TextView = itemView.findViewById(R.id.itemmaxi_tv_comment)

    }

    override fun onCreateViewHolder(parent: ViewGroup,viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transactionmaxi, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val puth = context.resources.getIdentifier(
            transaction.categoryImage, "drawable", context.packageName)
        holder.categoryImage.setImageResource(puth)
        holder.category.text = transaction.category

        val dateFormated = FormatedDate(transaction.date)
        holder.date.text = dateFormated.formatedDate()

        var money = FormatedMoney(transaction.amount)
        holder.amount.text = money.formatedToMoney()

        holder.comment.text = transaction.comment

    }

    override fun getItemCount() = transactions.size

}