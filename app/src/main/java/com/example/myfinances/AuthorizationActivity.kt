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
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
//import com.example.myfinances.DB.db
import java.time.LocalDateTime

class AuthorizationActivity : AppCompatActivity() {
    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData

    private lateinit var ivBackground: ImageView
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvEnter: TextView
    private lateinit var tvNotHaveProfile: TextView

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        initData()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_authorization)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        init()

        tvEnter.setOnClickListener {
            val email = etEmail.text.trim().toString()
            val password = etPassword.text.trim().toString()

            if (email == "" || password == "") {
                Toast.makeText(this, "пожалуйста, введите данные для входа", Toast.LENGTH_SHORT).show()
            }
            else {
                val id = db.checkUserExists(email, password)
                if (id == 0) {
                    Toast.makeText(this, "пользователь не найден", Toast.LENGTH_SHORT).show()
                    etEmail.setText("")
                    etPassword.setText("")
                }
                else {
                    userData.saveUserId(id)
                    userData.saveLastDate(LocalDateTime.now().toString())
                    userData.saveTheme(db.getUserTheme(id))
                    userData.saveTimeAuth(60)

                    val name = db.getUserName(id)
                    Toast.makeText(applicationContext, "$name, зравствуйте!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, FinanceActivity::class.java)
                    db.close()
                    startActivity(intent)
                }
            }
        }
        tvNotHaveProfile.setOnClickListener {
            val intent = Intent(this, RegistrationActivity::class.java)
            startActivity(intent)
            db.close()
            finish()
        }
    }
    fun initData() {
        db = DataBase(this, null)
        userData = SaveUserData(this)
    }
    private fun init() {
        ivBackground = findViewById(R.id.auth_iv_background)
        etEmail = findViewById(R.id.auth_et_email)
        etPassword = findViewById(R.id.auth_et_password)
        tvEnter = findViewById(R.id.auth_tv_enter)
        tvNotHaveProfile = findViewById(R.id.auth_tv_nothaveprofile)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
        else {
            makeBlurForOlderVersions()
        }
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    private fun makeBlurForOlderVersions() {
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.background) // Замените на ваш ресурс
        val outputBitmap = Bitmap.createBitmap(bitmap)
        val canvas = Canvas(outputBitmap)

        val paint = Paint()
        val blurRadius = 50f

        val blurEffect = BlurMaskFilter(blurRadius, BlurMaskFilter.Blur.NORMAL)
        paint.maskFilter = blurEffect

        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        ivBackground.setImageBitmap(outputBitmap)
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