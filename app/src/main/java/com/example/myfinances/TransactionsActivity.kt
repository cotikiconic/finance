package com.example.myfinances

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myfinances.FinanceActivity.OnItemDeletedListener

class TransactionsActivity : AppCompatActivity() {
    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData
    var ID: Int = 0
    private var update = false
    private val listKind = listOf("все", "доходы", "расходы")
    private val listDate = listOf("сначала новые", "сначала старые")
    private var selectKind = 0
    private var selectDate = 0


    private lateinit var llClose: LinearLayout
    private lateinit var ivBackground: ImageView
    private lateinit var tvSortDate: TextView
    private lateinit var tvSortKind: TextView
    private lateinit var rvTransaction: RecyclerView
    private lateinit var transactionsList: MutableList<Transaction>
    private lateinit var transactionMaxiAdapter: AdapterTransactionMaxi

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transactions)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()
        ID = userData.getUserId()!!

        completeTransactionListMaxi(ID, tvSortDate.text.toString(), tvSortKind.text.toString())
        llClose.setOnClickListener {
            if (update == true) backWithUpdate()
            else backWithoutUpdate()
        }
        tvSortDate.setOnClickListener {
            if (selectDate < listDate.lastIndex) selectDate++
            else selectDate = 0
            tvSortDate.setText(listDate[selectDate])

            completeTransactionListMaxi(ID, tvSortDate.text.toString(), tvSortKind.text.toString())
        }
        tvSortKind.setOnClickListener {
            if (selectKind < listKind.lastIndex) selectKind++
            else selectKind = 0
            tvSortKind.setText(listKind[selectKind])

            completeTransactionListMaxi(ID, tvSortDate.text.toString(), tvSortKind.text.toString())
        }
    }
    fun initData() {
        db = DataBase(this, null)
        userData = SaveUserData(this)
        var theme = when (userData.getTheme()) {
            "purple" -> R.style.Theme_Purple
            "blue" -> R.style.Theme_Blue
            "green" -> R.style.Theme_Green
            "dark" -> R.style.Theme_Dark
            else -> R.style.Theme_Green
        }
        setTheme(theme)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        if (update == true) backWithUpdate()
        else backWithoutUpdate()
    }
    private fun backWithUpdate() {
        val intent = Intent(this, FinanceActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        db.close()
        startActivity(intent)
        finish()
    }
    private fun backWithoutUpdate() {
        db.close()
        finish()
    }
    private fun init() {
        llClose = findViewById(R.id.tran_ll_close)
        ivBackground = findViewById(R.id.tran_iv_background)
        rvTransaction = findViewById(R.id.tran_rv_trans)
        tvSortDate = findViewById(R.id.tran_tv_sortdate)
        tvSortKind = findViewById(R.id.tran_tv_sortkind)

        tvSortDate.setText(listDate[selectDate])
        tvSortKind.setText(listKind[selectKind])
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    private fun completeTransactionListMaxi(id: Int, date: String, kind: String) {
        transactionsList = db.getAllTransactions(id, -1, date, kind)
        transactionMaxiAdapter = AdapterTransactionMaxi(transactionsList, this) { transaction ->

        }
        rvTransaction.layoutManager = LinearLayoutManager(this)
        rvTransaction.adapter = transactionMaxiAdapter

        setupSwipe()
    }
    private fun setupSwipe() {
        val itemTouchHelper = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                                target: RecyclerView.ViewHolder): Boolean {
                return false
            }
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                when (direction) {
                    ItemTouchHelper.LEFT -> showDeleteConfirmationDialog(position)
                    ItemTouchHelper.RIGHT -> editTransaction(position)
                }
            }
            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
                                     dX: Float, dY: Float,
                                     actionState: Int, isCurrentlyActive: Boolean) {
                super.onChildDraw(c, recyclerView, viewHolder, dX / 4, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(itemTouchHelper).attachToRecyclerView(rvTransaction)
    }
    private fun showDeleteConfirmationDialog(position: Int) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Удаление транзакции")
            .setMessage("Вы точно хотите удалить транзакцию?")
            .setPositiveButton("Да") { _, _ ->
                update = true
                deleteTransaction(position)
            }
            .setNegativeButton("Нет") { dialogInterface, _ ->
                dialogInterface.dismiss()
                transactionMaxiAdapter.notifyItemChanged(position) // элемент в исходное состояние
            }
            .create() // Создаем AlertDialog

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Устанавливаем цвет текста для кнопок
            positiveButton.setTextColor(ContextCompat.getColor(this, R.color.black))
            negativeButton.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        dialog.show() // Показываем диалог
    }
    private fun deleteTransaction(position: Int) {
        db.deleteTransaction(transactionsList[position].id)
        transactionsList.removeAt(position) // удаляем
        transactionMaxiAdapter.notifyItemRemoved(position) // уведомляем адаптер об изменении
        transactionMaxiAdapter.notifyItemRangeChanged(position, transactionsList.size)


        Toast.makeText(this, "транзакция удалена", Toast.LENGTH_SHORT).show()
    }

    private fun editTransaction(position: Int) {
        /*
        val transactionId = transactions[position].id
        val intent = Intent(this, EditTransactionActivity::class.java).apply {
            putExtra("TRANSACTION_ID", transactionId)
        }

        startActivity(intent)

        // Возвращаем элемент в исходное состояние после редактирования (если нужно)
        adapter.notifyItemChanged(position)*/
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }
    }
}