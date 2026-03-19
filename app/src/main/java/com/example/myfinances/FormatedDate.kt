package com.example.myfinances

import android.icu.text.SimpleDateFormat
import java.util.Locale

class FormatedDate(var datetime: String) {

    val monthsMap = mapOf(
        "01" to "янв.",
        "02" to "фев.",
        "03" to "мар.",
        "04" to "апр.",
        "05" to "май",
        "06" to "июн.",
        "07" to "июл.",
        "08" to "авг.",
        "09" to "сен.",
        "10" to "окт.",
        "11" to "ноя.",
        "12" to "дек."
    )

    fun formatedDate(): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val monthid: String = getMonth(datetime)
        val month = monthsMap[monthid]

        val outputFormat = SimpleDateFormat("dd $month yyyy", Locale.getDefault())

        return try {
            val datetimef = inputFormat.parse(datetime)
            outputFormat.format(datetimef!!)
        } catch (e: Exception) {
            e.printStackTrace()
            datetime
        }
    }

    fun getMonth(datetime: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MM", Locale.getDefault())
        return try {
            val datetimef = inputFormat.parse(datetime)
            val month = monthFormat.format(datetimef)
            month
        } catch (e: Exception) {
            e.printStackTrace()
            datetime
        }
    }
}