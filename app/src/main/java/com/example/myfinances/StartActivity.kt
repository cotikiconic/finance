package com.example.myfinances

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class StartActivity : AppCompatActivity() {
    private lateinit var db: DataBase

    private lateinit var userData: SaveUserData

    private lateinit var ivBackground: ImageView
    private lateinit var tvEnter: TextView
    private lateinit var tvnReg: TextView

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        initData()
        autoAuth()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_start)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()

        tvEnter.setOnClickListener {
            val intent = Intent(this, AuthorizationActivity::class.java)
            db.close()
            startActivity(intent)
        }
        tvnReg.setOnClickListener {
            val intent = Intent(this, RegistrationActivity::class.java)
            db.close()
            startActivity(intent)
        }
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
    @RequiresApi(Build.VERSION_CODES.O)
    private fun autoAuth() {
        val id = userData.getUserId()
        if (id != 0) {
            if (userData.getTimeAuth() == -1) {
                val name = db.getUserName(id)
                Toast.makeText(applicationContext, "$name, зравствуйте!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, FinanceActivity::class.java)
                db.close()
                startActivity(intent)
            }
            else {
                val date = userData.getLastDate()
                val formatter = DateTimeFormatter.ISO_DATE_TIME
                val lastDate = LocalDateTime.parse(date, formatter)
                val countMinutes = ChronoUnit.MINUTES.between(lastDate, LocalDateTime.now())
                if (countMinutes < userData.getTimeAuth()!!) {
                    val name = db.getUserName(id)
                    Toast.makeText(applicationContext, "$name, зравствуйте!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, FinanceActivity::class.java)
                    db.close()
                    startActivity(intent)
                }
                else {
                    Toast.makeText(this, "время сеанса истекло", Toast.LENGTH_LONG).show()
                    userData.clearUserData()
                }
            }
        }
    }

    private fun init() {
        tvEnter = findViewById(R.id.start_tv_enter)
        tvnReg = findViewById(R.id.start_tv_reg)
        ivBackground = findViewById(R.id.start_iv_background)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlurForNewAVersion()
        }

    }
    @RequiresApi(31)
    private fun makeBlurForNewAVersion() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }

    private fun initData() {
        db = DataBase(this, null)

        if (db.getCountCategory() == 0 && db.getCountPhoto() == 0) {
            db.fillStartingData()
        }
        userData = SaveUserData(this)
    }
}