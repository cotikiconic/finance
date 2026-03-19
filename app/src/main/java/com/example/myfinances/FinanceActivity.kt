package com.example.myfinances

import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager

class FinanceActivity : AppCompatActivity() {
    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData
    var ID: Int = 0
    var countTranList = 5

    private lateinit var ivBackground: ImageView
    private lateinit var llUserProfile: LinearLayout
    private lateinit var ivUserPhoto: ImageView
    private lateinit var tvUserName: TextView

    private lateinit var tvUserAmount: TextView
    private lateinit var tvInput: TextView
    private lateinit var tvOutput: TextView

    private lateinit var rvTranMini: RecyclerView
    private lateinit var tvMore: TextView
    private lateinit var transactionMiniAdapter: AdapterTransactionMini
    private lateinit var transactionsList: MutableList<Transaction>

    private lateinit var ivSettings: ImageView
    private lateinit var ivAddTrans: ImageView
    private lateinit var ivCharts: ImageView

    interface OnItemDeletedListener {
        fun onItemDeleted(position: Int)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        initData()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_finance)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_finances)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        init()
        ID = userData.getUserId()!!

        if (ID == 0) {
            Toast.makeText(applicationContext, "произошла ошибка, пользователь не найден",
                Toast.LENGTH_LONG).show()
            val intent = Intent(this, StartActivity::class.java)
            startActivity(intent)
            userData.clearUserData()
            db.close()
            finish()
        }
        else {
            completeUserInfo(ID)
            completeTransactionListMini(ID)

            tvMore.setOnClickListener {
                val intent = Intent(this, TransactionsActivity::class.java)
                startActivity(intent)
            }

            ivSettings.setOnClickListener {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }
            ivAddTrans.setOnClickListener {
                val intent = Intent(this, AddTransactionActivity::class.java)
                startActivity(intent)
            }
            ivCharts.setOnClickListener {
                val intent = Intent(this, StatisticsActivity::class.java)
                startActivity(intent)
            }
            llUserProfile.setOnClickListener {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }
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
        ivBackground = findViewById(R.id.fin_iv_background)
        llUserProfile = findViewById(R.id.fin_ll_userprofile)
        ivUserPhoto = findViewById(R.id.fin_iv_userphoto)
        tvUserName = findViewById(R.id.fin_tv_username)

        tvUserAmount = findViewById(R.id.fin_tv_useramount)
        tvInput = findViewById(R.id.fin_tv_input)
        tvOutput = findViewById(R.id.fin_tv_output)

        tvMore = findViewById(R.id.fin_tv_more)
        rvTranMini = findViewById(R.id.fin_rv_tranmini)

        ivSettings = findViewById(R.id.fin_iv_settings)
        ivAddTrans = findViewById(R.id.fin_iv_addtrans)
        ivCharts = findViewById(R.id.fin_iv_charts)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    private fun completeUserInfo(id: Int) {
        val user = db.getUserInfo(id)
        tvUserName.text = user.name
        val puth = this.resources.getIdentifier(
            user.photo, "drawable", this.packageName
        )
        ivUserPhoto.setImageResource(puth)

        var amount = FormatedMoney(user.amount)
        var input = FormatedMoney(db.getUserInput(id))
        var output = FormatedMoney(db.getUserOutput(id))
        if (amount.formatedToMoney().length > 12) tvUserAmount.setTextSize(20f)
        else tvUserAmount.setTextSize(30f)
        if (input.formatedToMoney().length < 10 && output.formatedToMoney().length < 10) {
            tvInput.setTextSize(14f)
            tvOutput.setTextSize(14f)
        }
        else if (input.formatedToMoney().length < 13 && output.formatedToMoney().length < 13) {
            tvInput.setTextSize(12f)
            tvOutput.setTextSize(12f)
        }
        else {
            tvInput.setTextSize(10f)
            tvOutput.setTextSize(10f)
        }
        tvUserAmount.text = amount.formatedToMoney()
        tvInput.text = input.formatedToMoney()
        tvOutput.text = output.formatedToMoney()
    }
    fun completeTransactionListMini(id: Int) {
        transactionsList = db.getAllTransactions(id, countTranList)
        transactionMiniAdapter = AdapterTransactionMini(transactionsList, this) { transaction ->

        }
        rvTranMini.layoutManager = LinearLayoutManager(this)
        rvTranMini.adapter = transactionMiniAdapter
    }
    fun onItemDeleted(position: Int) {
        transactionMiniAdapter.notifyItemRemoved(position)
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