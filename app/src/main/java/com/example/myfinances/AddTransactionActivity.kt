package com.example.myfinances

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.icu.util.Calendar
import android.os.Bundle
import android.text.InputFilter
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData
    var ID: Int = 0
    var categoryId: Int = 0
    var date: String = ""

    private lateinit var llClose: LinearLayout
    private lateinit var ivBackground: ImageView
    private lateinit var ivCategory: ImageView
    private lateinit var tvCategory: TextView
    private lateinit var tvSelectCategory: TextView

    private lateinit var rbInput: RadioButton
    private lateinit var rbOutput: RadioButton
    private lateinit var etAmount: EditText

    private lateinit var etDate: EditText
    private lateinit var etComment: EditText
    private lateinit var tvAdd: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_addtransaction)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()

        ID = userData.getUserId()!!

        tvSelectCategory.setOnClickListener {
            val dfCategory = CategoryDialogFragment()
            dfCategory.show(supportFragmentManager, "CategoryDialog")
        }
        etDate.setOnClickListener {
            showDatePicker()
        }
        etDate.setOnFocusChangeListener {v, hasFocus ->
            if (hasFocus) {
                showDatePicker()
            }
        }
        tvAdd.setOnClickListener {
            val minus = if (rbOutput.isChecked) true else false
            val amount = FormatedInt(etAmount.text.trim().toString()).formatedInt(minus)
            val date = date
            val category = categoryId
            val comment = etComment.text.trim().toString()

            if ((rbInput.isChecked == false && rbOutput.isChecked == false)
                || amount == 0 || date == "" || category == 0) {
                Toast.makeText(this, "не все поля заполнены", Toast.LENGTH_SHORT).show()
            }
            else {
                val tran = Transaction(0, ID, amount, date, category.toString(),
                    category.toString(), comment)
                if (db.addTransaction(tran) && db.updateUserAmount(ID, amount)) {

                    Toast.makeText(applicationContext, "транзакция добавлена", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, FinanceActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    db.close()
                    startActivity(intent)
                    finish()
                }
                else {
                    Toast.makeText(applicationContext, "ошибка добавления транзакции", Toast.LENGTH_SHORT).show()
                }
            }
        }
        llClose.setOnClickListener {
            db.close()
            finish()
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
    private fun init() {
        llClose = findViewById(R.id.addtran_ll_close)
        ivBackground = findViewById(R.id.addtran_iv_background)
        ivCategory = findViewById(R.id.addtran_iv_category)
        tvCategory = findViewById(R.id.addtran_tv_category)
        tvSelectCategory = findViewById(R.id.addtran_tv_selectcategory)

        rbInput = findViewById(R.id.addtran_rb_input)
        rbOutput = findViewById(R.id.addtran_rb_output)
        etAmount = findViewById(R.id.addtran_et_amount)

        etDate = findViewById(R.id.addtran_et_date)
        etComment = findViewById(R.id.addtran_et_comment)
        tvAdd = findViewById(R.id.addtran_tv_add)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
    }
    override fun onBackPressed() {
        super.onBackPressed()
        db.close()
        finish()
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    fun onCategorySelected(category: Category) {
        categoryId = category.id
        tvCategory.text = category.title
        val puth = this.resources.getIdentifier(
            category.image, "drawable", this.packageName)
        ivCategory.setImageResource(puth)
    }
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this, R.style.CustomDatePickerDialog, { _, Year, Month, Day ->
            date = formatDate(Year, Month, Day)
            val dateFormated = FormatedDate(date)
            etDate.setText(dateFormated.formatedDate())
        }, year, month, day)
        datePickerDialog.show()
    }
    private fun formatDate(year: Int, month: Int, day: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(calendar.time)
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