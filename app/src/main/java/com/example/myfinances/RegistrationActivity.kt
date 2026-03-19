package com.example.myfinances

import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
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

class RegistrationActivity : AppCompatActivity() {
    private lateinit var db: DataBase

    private lateinit var ivBackground: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPasswordRepeat: EditText
    private lateinit var tvReg: TextView
    private lateinit var tvHaveProfile: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registration)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()

        tvReg.setOnClickListener {
            val name = etName.text.trim().toString()
            val email = etEmail.text.trim().toString()
            val password = etPassword.text.trim().toString()
            val passwordRepeat = etPasswordRepeat.text.trim().toString()
            val photo = "photono"
            val amount = 0
            val theme = "green"

            if (name == "" || email == "" || password == "" || passwordRepeat == "") {
                Toast.makeText(this, "не все поля заполнены", Toast.LENGTH_LONG).show()
            }
            else {
                if (password != passwordRepeat) {
                    Toast.makeText(this, "не все поля заполнены корректно", Toast.LENGTH_LONG).show()
                }
                else {
                    val user = User(0, name, email, password, photo, amount, theme)
                    if (db.addUser(user)) {
                        Toast.makeText(this, "пользователь добавлен", Toast.LENGTH_LONG).show()
                        val intent = Intent(this, AuthorizationActivity::class.java)
                        db.close()
                        startActivity(intent)
                        finish()
                    }
                    else {
                        Toast.makeText(this, "ошибка добавления пользователя", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        tvHaveProfile.setOnClickListener {
            val intent = Intent(this, AuthorizationActivity::class.java)
            startActivity(intent)
            db.close()
            finish()
        }
    }
    fun initData() {
        db = DataBase(this, null)
    }
    fun init() {
        ivBackground = findViewById(R.id.reg_iv_background)
        etName = findViewById(R.id.reg_et_name)
        etEmail = findViewById(R.id.reg_et_email)
        etPassword = findViewById(R.id.reg_et_password)
        etPasswordRepeat = findViewById(R.id.reg_et_passwordrepeat)
        tvReg = findViewById(R.id.reg_tv_reg)
        tvHaveProfile = findViewById(R.id.reg_tv_haveprofile)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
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