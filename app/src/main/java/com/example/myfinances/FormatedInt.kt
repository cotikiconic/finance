package com.example.myfinances

class FormatedInt(var amount: String) {

    fun formatedInt(addMinus: Boolean): Int {
        if (amount.isEmpty()) return 0
        val parts = amount.split(".") // разделяем целую и дробную части
        val firstPart = parts[0].toIntOrNull() ?: 0 // целая часть
        val secondPart = if (parts.size > 1) parts[1] else ""
        val cents = when (secondPart.length) {
            0 -> 0
            1 -> (secondPart[0].toString().toInt() * 10)
            2 -> secondPart.toInt()
            else -> secondPart.substring(0, 2).toInt()
        }
        var money = firstPart * 100 + cents

        if (addMinus) {
            money *= -1
        }
        return money
    }
}