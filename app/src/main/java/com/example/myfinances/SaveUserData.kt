package com.example.myfinances

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SaveUserData(context: Context) {
    private val userData: SharedPreferences = context.getSharedPreferences("SaveUser", Context.MODE_PRIVATE)

    private val USERID = "user_id"
    private val LASTDATE = "last_date"
    private val THEME = "theme"
    private val TIME = "time"

    fun saveUserId(userId: Int) {
        userData.edit() { putInt(USERID, userId) }
    }

    fun getUserId(): Int? {
        return userData.getInt(USERID, 0)
    }

    fun saveLastDate(date: String) {
        userData.edit() { putString(LASTDATE, date) }
    }

    fun getLastDate(): String? {
        return userData.getString(LASTDATE, null)
    }

    fun clearUserData() {
        userData.edit().apply {
            remove(USERID)
            remove(LASTDATE)
            apply()
        }
    }
    fun saveTheme(theme: String) {
        userData.edit() { putString(THEME, theme) }
    }
    fun getTheme(): String? {
        return userData.getString(THEME, "purple")
    }
    fun saveTimeAuth(time: Int) {
        userData.edit() { putInt(TIME, time) }
    }
    fun getTimeAuth(): Int? {
        return userData.getInt(TIME, 0)
    }
}