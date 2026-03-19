package com.example.myfinances

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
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

class SettingsActivity : AppCompatActivity() {
    var ID: Int = 0
    var photoTitle: String = "photono"
    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData

    private lateinit var llClose: LinearLayout
    private lateinit var tvExit: TextView
    private lateinit var ivSelectPhoto: ImageView
    private lateinit var ivBackground: ImageView
    private lateinit var ivPhoto: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvUpdate: TextView
    private lateinit var llDelete: LinearLayout

    private lateinit var tvTwoMin: TextView
    private lateinit var tvOneHour: TextView
    private lateinit var tvNever: TextView

    private lateinit var ivThemePurple: ImageView
    private lateinit var ivThemeBlue: ImageView
    private lateinit var ivThemeGreen: ImageView
    private lateinit var ivThemeDark: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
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

            tvUpdate.setOnClickListener {
                val name = etName.text.trim().toString()
                val email = etEmail.text.trim().toString()
                val password = etPassword.text.trim().toString()

                if (name == "" || email == "" || password == "") {
                    Toast.makeText(this, "не все поля заполнены", Toast.LENGTH_SHORT).show()
                }
                else {
                    val user = User(ID, name, email, password, photoTitle, 0, "")
                    if (db.updateUserInfo(user)) {
                        Toast.makeText(this, "данные обновлены", Toast.LENGTH_SHORT).show()
                        completeUserInfo(ID)
                    }
                    else {
                        Toast.makeText(applicationContext, "произошла ошибка", Toast.LENGTH_LONG).show()
                        db.close()
                        finish()
                    }
                }
            }
            tvExit.setOnClickListener {
                Toast.makeText(applicationContext, "вы вышли из аккаунта", Toast.LENGTH_LONG).show()
                val intent = Intent(this, StartActivity::class.java)
                db.close()
                userData.clearUserData()
                startActivity(intent)
                finish()
            }
            ivThemePurple.setOnClickListener {
                db.updateUserTheme(ID, "purple")
                userData.saveTheme("purple")
                recreate()
            }
            ivThemeBlue.setOnClickListener {
                db.updateUserTheme(ID, "blue")
                userData.saveTheme("blue")
                recreate()
            }
            ivThemeGreen.setOnClickListener {
                db.updateUserTheme(ID, "green")
                userData.saveTheme("green")
                recreate()
            }
            ivThemeDark.setOnClickListener {
                db.updateUserTheme(ID, "dark")
                userData.saveTheme("dark")
                recreate()
            }
            llClose.setOnClickListener {
                backWithUpdate()
            }
            llDelete.setOnClickListener {
                showDeleteConfirmationDialog()
            }
            ivSelectPhoto.setOnClickListener {
                val dfPhoto = PhotoDialogFragment()
                dfPhoto.show(supportFragmentManager, "PhotoDialog")
            }
            tvTwoMin.setOnClickListener {
                clearSelect()
                tvTwoMin.setBackgroundResource(R.drawable.rectangle_rounded15)
                userData.saveTimeAuth(2)
            }
            tvOneHour.setOnClickListener {
                clearSelect()
                tvOneHour.setBackgroundResource(R.drawable.rectangle_rounded15)
                userData.saveTimeAuth(60)
            }
            tvNever.setOnClickListener {
                clearSelect()
                tvNever.setBackgroundResource(R.drawable.rectangle_rounded15)
                userData.saveTimeAuth(-1)
            }
        }
    }
    fun clearSelect() {
        tvTwoMin.setBackgroundColor(Color.TRANSPARENT)
        tvOneHour.setBackgroundColor(Color.TRANSPARENT)
        tvNever.setBackgroundColor(Color.TRANSPARENT)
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
    fun onPhotoSelected(photo: Photo) {
        photoTitle = photo.title
        val puth = this.resources.getIdentifier(
            photo.title, "drawable", this.packageName)
        ivPhoto.setImageResource(puth)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        backWithUpdate()
    }
    private fun completeUserInfo(id: Int) {
        val user = db.getUserInfo(id.toInt())

        val puth = this.resources.getIdentifier(
            user.photo, "drawable", this.packageName)
        photoTitle = user.photo
        ivPhoto.setImageResource(puth)
        etName.setText(user.name)
        etEmail.setText(user.email)
        etPassword.setText(user.password)
        when(userData.getTimeAuth()) {
            2 -> tvTwoMin.setBackgroundResource(R.drawable.rectangle_rounded15)
            60 -> tvOneHour.setBackgroundResource(R.drawable.rectangle_rounded15)
            -1 -> tvNever.setBackgroundResource(R.drawable.rectangle_rounded15)
            else -> tvOneHour.setBackgroundResource(R.drawable.rectangle_rounded15)
        }
    }
    private fun backWithUpdate() {
        val intent = Intent(this, FinanceActivity::class.java)
        // добавляем флаги для обновления первой активности
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        db.close()
        startActivity(intent)
        finish()
    }
    private fun init() {
        ivSelectPhoto = findViewById(R.id.sett_iv_selectphoto)
        llClose = findViewById(R.id.sett_ll_close)
        tvExit = findViewById(R.id.sett_tv_exit)
        ivBackground = findViewById(R.id.sett_iv_background)
        ivPhoto = findViewById(R.id.sett_iv_userphoto)
        etName = findViewById(R.id.sett_et_name)
        etEmail = findViewById(R.id.sett_et_email)
        etPassword = findViewById(R.id.sett_et_password)
        tvUpdate = findViewById(R.id.sett_tv_update)
        llDelete = findViewById(R.id.sett_ll_delete)

        tvTwoMin = findViewById(R.id.sett_tv_twomin)
        tvOneHour = findViewById(R.id.sett_tv_onehour)
        tvNever = findViewById(R.id.sett_tv_never)

        ivThemePurple = findViewById(R.id.sett_iv_themepurple)
        ivThemeBlue = findViewById(R.id.sett_iv_themeblue)
        ivThemeGreen = findViewById(R.id.sett_iv_themegreen)
        ivThemeDark = findViewById(R.id.sett_iv_themedark)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    private fun showDeleteConfirmationDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Удаление аккаунта")
            .setMessage("Вы точно хотите удалить свой аккаунт? Это действие невозможно отменить.")
            .setPositiveButton("Да") { _, _ ->
                Toast.makeText(applicationContext, "аккаунт удален", Toast.LENGTH_LONG).show()
                db.deleteUser(ID)
                db.close()
                userData.clearUserData()
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Нет") { dialogInterface, _ ->
                dialogInterface.dismiss()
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