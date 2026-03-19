package com.example.myfinances

class FormatedMoney(var amount: Int) {

    fun formatedToMoney(): String {
        val money = amount.toString()
        var firstSymbol = ""
        var integerPart = ""
        var result = ""
        var count = 0

        if (money.length < 3) return "0,00"
        if (money[0] == '-') {
            firstSymbol = "- "
            integerPart = money.substring(1, money.length - 2)
        } else {
            firstSymbol = "+ "
            integerPart = money.substring(0, money.length - 2)
        }
        val length = integerPart.length
        for (i in length - 1 downTo 0) {
            result = integerPart[i] + result
            count++
            if (count % 3 == 0 && i != 0) {
                result = " " + result
            }
        }

        return firstSymbol + result + "," + money.takeLast(2)
    }
    fun formatedToFloat(): Float {
        val money = amount.toString()
        if (money.length < 3) return 0f
        else {
            var res = money.substring(0, money.length - 2) + "," + money.takeLast(2)
            return res.toFloat()
        }
    }
}