package com.example.myfinances

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.icu.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.insert

class DataBase(val context: Context, val factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, "app", factory, 4) {

    val CATEGORY = "category_tran"
    val CATEID = "cate_id"
    val CATETITLE = "cate_title"
    val CATEIMAGE = "cate_image"
    val CATEKIND = "cate_kind"

    val PHOTO = "photo"
    val PHOTOID = "photo_id"
    val PHOTOTITLE = "photo_title"

    val USER = "users"
    val USERID = "user_id"
    val USERNAME = "user_name"
    val USEREMAIL = "user_email"
    val USERPASSWORD = "user_password"
    val USERPHOTO = "user_photo"
    val USERAMOUNT = "user_amount"
    val USERTHEME = "user_theme"

    val TRANSACTION = "tran"
    val TRANID = "tran_id"
    val TRANUSERID = "tran_userid"
    val TRANAMOUNT = "tran_amount"
    val TRANDATE = "tran_date"
    val TRANCATEID = "tran_cateid"
    val TRANCOMMENT = "tran_comment"

    //----------------------------------------------------------------------------------//

    override fun onCreate(db: SQLiteDatabase?) {
        createTablePhoto(db)
        createTableUser(db)
        createTableCategory(db)
        createTableTransaction(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        deleteAllTables(db)
        onCreate(db)
    }
    fun updateDB() {
               

    }

    //-----------------------------СОЗДАНИЕ-ТАБЛИЦ-----------------------------------------------//

    fun createTablePhoto(db: SQLiteDatabase?) {
        val tablePhoto = "create table $PHOTO (" +
                "$PHOTOID integer primary key autoincrement," +
                "$PHOTOTITLE text)"
        db!!.execSQL(tablePhoto)
    }
    fun createTableUser(db: SQLiteDatabase?) {
        val tableUser = "create table $USER (" +
                "$USERID integer primary key autoincrement," +
                "$USERNAME text, " +
                "$USEREMAIL text, " +
                "$USERPASSWORD text, " +
                "$USERPHOTO text, " +
                "$USERAMOUNT integer, " +
                "$USERTHEME text)"
        db!!.execSQL(tableUser)
    }
    fun createTableCategory(db: SQLiteDatabase?) {
        val tableCategory = "create table $CATEGORY (" +
                "$CATEID integer primary key autoincrement," +
                "$CATETITLE text, " +
                "$CATEIMAGE text, " +
                "$CATEKIND text)"
        db!!.execSQL(tableCategory)
    }
    fun createTableTransaction(db: SQLiteDatabase?) {
        val tableTransaction = "create table $TRANSACTION (" +
                "$TRANID integer primary key autoincrement, " +
                "$TRANUSERID integer, " +
                "$TRANAMOUNT integer, " +
                "$TRANDATE text, " +
                "$TRANCATEID integer, " +
                "$TRANCOMMENT text, " +
                "foreign key ($TRANUSERID) references $USER($USERID), " +
                "foreign key ($TRANCATEID) references $CATEGORY($CATEID))"
        db!!.execSQL(tableTransaction)
    }
    fun deleteAllTables(db: SQLiteDatabase?) {
        db!!.execSQL("drop table if exists $USER")
        db!!.execSQL("drop table if exists $CATEGORY")
        db!!.execSQL("drop table if exists $TRANSACTION")
    }

    //-------------------------РАБОТА-С-ТАБЛИЦАМИ-----------------------------------------------//

    fun fillStartingData() {
        val db = this.writableDatabase

        val category1 = ContentValues().apply {
            put(CATEID, 1)
            put(CATETITLE, "зарплата")
            put(CATEIMAGE, "salary")
            put(CATEKIND, "+")
        }
        val category2 = ContentValues().apply {
            put(CATEID, 2)
            put(CATETITLE, "кафе")
            put(CATEIMAGE, "cafe")
            put(CATEKIND, "-")
        }
        val category3 = ContentValues().apply {
            put(CATEID, 3)
            put(CATETITLE, "продукты")
            put(CATEIMAGE, "products")
            put(CATEKIND, "-")
        }
        val category4 = ContentValues().apply {
            put(CATEID, 4)
            put(CATETITLE, "аптека")
            put(CATEIMAGE, "pharmacy")
            put(CATEKIND, "-")
        }
        val category5 = ContentValues().apply {
            put(CATEID, 5)
            put(CATETITLE, "такси")
            put(CATEIMAGE, "taxi")
            put(CATEKIND, "-")
        }
        val category6 = ContentValues().apply {
            put(CATEID, 6)
            put(CATETITLE, "одежда")
            put(CATEIMAGE, "clothes")
            put(CATEKIND, "-")
        }
        val category7 = ContentValues().apply {
            put(CATEID, 7)
            put(CATETITLE, "связь")
            put(CATEIMAGE, "connection")
            put(CATEKIND, "-")
        }
        val category8 = ContentValues().apply {
            put(CATEID, 8)
            put(CATETITLE, "концерт")
            put(CATEIMAGE, "concert")
            put(CATEKIND, "-")
        }
        val category9 = ContentValues().apply {
            put(CATEID, 9)
            put(CATETITLE, "косметика")
            put(CATEIMAGE, "cosmetic")
            put(CATEKIND, "-")
        }
        val category10 = ContentValues().apply {
            put(CATEID, 10)
            put(CATETITLE, "перелеты")
            put(CATEIMAGE, "flight")
            put(CATEKIND, "-")
        }
        val category11 = ContentValues().apply {
            put(CATEID, 11)
            put(CATETITLE, "парковка")
            put(CATEIMAGE, "parking")
            put(CATEKIND, "-")
        }
        val category12 = ContentValues().apply {
            put(CATEID, 12)
            put(CATETITLE, "стипендия")
            put(CATEIMAGE, "stipend")
            put(CATEKIND, "+")
        }

        db.insert(CATEGORY, null, category1)
        db.insert(CATEGORY, null, category2)
        db.insert(CATEGORY, null, category3)
        db.insert(CATEGORY, null, category4)
        db.insert(CATEGORY, null, category5)
        db.insert(CATEGORY, null, category6)
        db.insert(CATEGORY, null, category7)
        db.insert(CATEGORY, null, category8)
        db.insert(CATEGORY, null, category9)
        db.insert(CATEGORY, null, category10)
        db.insert(CATEGORY, null, category11)
        db.insert(CATEGORY, null, category12)

        val photo1 = ContentValues().apply {
            put(PHOTOID, 1)
            put(PHOTOTITLE, "photono")
        }
        val photo2 = ContentValues().apply {
            put(PHOTOID, 2)
            put(PHOTOTITLE, "photo1")
        }
        val photo3 = ContentValues().apply {
            put(PHOTOID, 3)
            put(PHOTOTITLE, "photo2")
        }
        val photo4 = ContentValues().apply {
            put(PHOTOID, 4)
            put(PHOTOTITLE, "photo3")
        }
        val photo5 = ContentValues().apply {
            put(PHOTOID, 5)
            put(PHOTOTITLE, "photo4")
        }
        val photo6 = ContentValues().apply {
            put(PHOTOID, 6)
            put(PHOTOTITLE, "photo5")
        }
        val photo7 = ContentValues().apply {
            put(PHOTOID, 7)
            put(PHOTOTITLE, "photo6")
        }
        val photo8 = ContentValues().apply {
            put(PHOTOID, 8)
            put(PHOTOTITLE, "photo7")
        }
        val photo9 = ContentValues().apply {
            put(PHOTOID, 9)
            put(PHOTOTITLE, "photo8")
        }
        val photo10 = ContentValues().apply {
            put(PHOTOID, 10)
            put(PHOTOTITLE, "photo9")
        }
        val photo11 = ContentValues().apply {
            put(PHOTOID, 11)
            put(PHOTOTITLE, "photo10")
        }

        db.insert(PHOTO, null, photo1)
        db.insert(PHOTO, null, photo2)
        db.insert(PHOTO, null, photo3)
        db.insert(PHOTO, null, photo4)
        db.insert(PHOTO, null, photo5)
        db.insert(PHOTO, null, photo6)
        db.insert(PHOTO, null, photo7)
        db.insert(PHOTO, null, photo8)
        db.insert(PHOTO, null, photo9)
        db.insert(PHOTO, null, photo10)
        db.insert(PHOTO, null, photo11)

    }
    fun deteteAll() {
        val db = this.writableDatabase
        db!!.execSQL("DELETE FROM $CATEGORY")
        db!!.execSQL("DELETE FROM $USER")
        db!!.execSQL("DELETE FROM $TRANSACTION")
    }
    fun getCountCategory(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select count(*) from $CATEGORY", null)
        var count = 0
        cursor.use {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
        }
        db.close()

        return count
    }
    fun getCountPhoto(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select count(*) from $PHOTO", null)
        var count = 0
        cursor.use {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
        }
        db.close()

        return count
    }
    //---------------------------------ПОЛЬЗОВАТЕЛЬ---------------------------------------------//
    fun addUser(user: User): Boolean {
        val db = this.writableDatabase
        val value = ContentValues().apply {
            put(USERNAME, user.name)
            put(USEREMAIL, user.email)
            put(USERPASSWORD, user.password)
            put(USERPHOTO, user.photo)
            put(USERAMOUNT, user.amount)
            put(USERTHEME, user.theme)
        }
        val countBefore = getCountUsers(db)
        db.insert(USER, null, value)
        val countAfter = getCountUsers(db)
        var res = false
        if (countBefore != countAfter) res = true

        return res
    }

    fun getCountUsers(db: SQLiteDatabase): Int {
        val cursor = db.rawQuery("select count($USERID) from $USER", null)
        var count = 0
        cursor.use {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0)
            }
        }

        return count
    }
    fun checkUserExists(email: String, password: String): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select $USERID from $USER where $USEREMAIL = '$email' " +
                "and $USERPASSWORD = '$password'", null)
        var id = 0
        cursor.use {
            if (cursor.moveToFirst()) {
                id = cursor.getInt(0)
            }
        }

        return id
    }
    fun getUserName(id: Int?): String {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select $USERNAME from $USER where $USERID = $id", null)
        var name = "NoName"
        cursor.use {
            if (cursor.moveToFirst()) {
                name = cursor.getString(0)
            }
        }
        return name
    }
    @SuppressLint("Range")
    fun getUserInfo(id: Int): User {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select * from $USER where $USERID = $id", null)
        var user = User(0, "", "", "", "", 0, "")
        cursor.use {
            if (cursor.moveToFirst()) {
                val id = cursor.getInt(cursor.getColumnIndex(USERID))
                val name = cursor.getString(cursor.getColumnIndex(USERNAME))
                val email = cursor.getString(cursor.getColumnIndex(USEREMAIL))
                val password = cursor.getString(cursor.getColumnIndex(USERPASSWORD))
                val photo = cursor.getString(cursor.getColumnIndex(USERPHOTO))
                val amount = cursor.getInt(cursor.getColumnIndex(USERAMOUNT))
                val theme = cursor.getString(cursor.getColumnIndex(USERTHEME))
                user = User(id, name, email, password, photo, amount, theme)
            }
        }

        return user
    }
    fun updateUserInfo(user: User): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(USERNAME, user.name)
            put(USEREMAIL, user.email)
            put(USERPASSWORD, user.password)
            put(USERPHOTO, user.photo)
        }
        val rowsUpdated = db.update(USER, contentValues, "$USERID = ?", arrayOf(user.id.toString()))

        return rowsUpdated > 0
    }
    fun updateUserTheme(userId: Int, theme: String) {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(USERTHEME, theme)
        }
        db.update(USER, contentValues, "$USERID = ?", arrayOf(userId.toString()))
    }
    fun getUserInput(userId: Int): Int {
        val db = this.readableDatabase
        val month = SimpleDateFormat("MM", Locale.getDefault()).format(Date())
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val cursor = db.rawQuery("select sum($TRANAMOUNT) from $TRANSACTION " +
                "where $TRANUSERID = $userId and $TRANAMOUNT > 0 " +
                "and strftime('%m', $TRANDATE) = '$month' and strftime('%Y', $TRANDATE) = '$year'", null)

        var input = 0
        cursor.use {
            if (cursor.moveToFirst()) {
                input = cursor.getInt(0)
            }
        }
        return input
    }
    fun getUserOutput(userId: Int): Int {
        val db = this.readableDatabase
        val month = SimpleDateFormat("MM", Locale.getDefault()).format(Date())
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val cursor = db.rawQuery("select sum($TRANAMOUNT) from $TRANSACTION " +
                "where $TRANUSERID = $userId and $TRANAMOUNT < 0 " +
                "and strftime('%m', $TRANDATE) = '$month' and strftime('%Y', $TRANDATE) = '$year'", null)

        var output = 0
        cursor.use {
            if (cursor.moveToFirst()) {
                output = cursor.getInt(0)
            }
        }
        return output
    }
    fun updateUserAmount(userId: Int, money: Int): Boolean {
        val db = this.writableDatabase
        var amount = getUserInfo(userId).amount
        amount += money
        val contentValues = ContentValues().apply {
            put(USERAMOUNT, amount)
        }
        val rowsUpdated = db.update(USER, contentValues, "$USERID = ?", arrayOf(userId.toString()))

        return rowsUpdated > 0
    }
    fun getUserTheme(userId: Int): String {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select $USERTHEME from $USER where $USERID = $userId", null)
        var theme = "purple"
        cursor.use {
            if (cursor.moveToFirst()) {
                theme = cursor.getString(0)
            }
        }
        return theme
    }
    fun deleteUser(userId: Int) {
        val db = this.writableDatabase
        db!!.execSQL("delete from $USER where $USERID = $userId")
    }
    //---------------------------------ТРАНЗАКЦИИ---------------------------------------//
    fun getCountTran(id: Int): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("select count($TRANID) from $TRANSACTION where $TRANUSERID = $id", null)
        var count = 0
        cursor.use {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0)
            }
        }
        return count
    }
    fun addTransaction(tran: Transaction): Boolean {
        val db = this.writableDatabase
        val countBefor = getCountTran(tran.user)
        val value = ContentValues().apply {
            put(TRANUSERID, tran.user)
            put(TRANAMOUNT, tran.amount)
            put(TRANDATE, tran.date)
            put(TRANCATEID, tran.category.toInt())
            put(TRANCOMMENT, tran.comment)
        }
        db.insert(TRANSACTION, null, value)
        val countAfter = getCountTran(tran.user)
        var res = false
        if (countBefor != countAfter) res = true

        return res
    }
    fun getAllTransactions(userId: Int, count: Int = -1,
                           date: String = "сначала новые", kind: String = "все"): MutableList<Transaction> {
        val db = this.readableDatabase
        val cursor: Cursor
        if (count < 0) {
            val conditionDate = when (date) {
                "сначала новые" -> "order by $TRANDATE desc"
                else -> "order by $TRANDATE asc"
            }
            val conditionKind = when (kind) {
                "доходы" -> "and $TRANAMOUNT > 0"
                "расходы" -> "and $TRANAMOUNT < 0"
                else -> ""
            }

            cursor = db.rawQuery("SELECT t.$TRANID, t.$TRANAMOUNT, t.$TRANDATE, " +
                    "c.$CATETITLE, c.$CATEIMAGE, t.$TRANCOMMENT FROM $TRANSACTION t " +
                    "JOIN $CATEGORY c ON t.$TRANCATEID = c.$CATEID " +
                    "WHERE t.$TRANUSERID = $userId $conditionKind $conditionDate", null)

        }
        else {
            cursor = db.rawQuery("SELECT t.$TRANID, t.$TRANAMOUNT, t.$TRANDATE, " +
                    "c.$CATETITLE, c.$CATEIMAGE, t.$TRANCOMMENT FROM $TRANSACTION t " +
                    "JOIN $CATEGORY c ON t.$TRANCATEID = c.$CATEID " +
                    "WHERE t.$TRANUSERID = $userId order by $TRANDATE desc limit $count", null)
        }
        return getTransactionsList(userId, cursor)
    }
    @SuppressLint("Range")
    fun getTransactionsList(userId: Int, cursor: Cursor): MutableList<Transaction> {
        val transactions = mutableListOf<Transaction>()
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndex(TRANID))
                    val amount = cursor.getInt(cursor.getColumnIndex(TRANAMOUNT))
                    val date = cursor.getString(cursor.getColumnIndex(TRANDATE))
                    val category = cursor.getString(cursor.getColumnIndex(CATETITLE))
                    val categoryImage = cursor.getString(cursor.getColumnIndex(CATEIMAGE))
                    val comment = cursor.getString(cursor.getColumnIndex(TRANCOMMENT))
                    transactions.add(Transaction(id, userId, amount, date, category, categoryImage, comment))
                } while (cursor.moveToNext())
            }
        }
        return transactions
    }
    fun deleteTransaction(id: Int) {
        val db = this.writableDatabase
        db!!.execSQL("delete from $TRANSACTION where $TRANID = $id")
    }
    @SuppressLint("Range")
    fun getAllCategory(): MutableList<Category> {
        val db = this.readableDatabase
        val categories = mutableListOf<Category>()
        val cursor = db.rawQuery("select * from $CATEGORY", null)
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndex(CATEID))
                    val title = cursor.getString(cursor.getColumnIndex(CATETITLE))
                    val image = cursor.getString(cursor.getColumnIndex(CATEIMAGE))
                    categories.add(Category(id, title, image))
                } while (cursor.moveToNext())
            }
        }
        return categories
    }
    @SuppressLint("Range")
    fun getAllPhotos(): MutableList<Photo> {
        val db = this.readableDatabase
        val photos = mutableListOf<Photo>()
        val cursor = db.rawQuery("select * from $PHOTO", null)
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndex(PHOTOID))
                    val title = cursor.getString(cursor.getColumnIndex(PHOTOTITLE))
                    photos.add(Photo(id, title))
                } while (cursor.moveToNext())
            }
        }
        return photos
    }
    fun getStatisticsInputMonth(userId: Int): MutableList<StatisticsItem> {
        val db = this.readableDatabase
        var inputStatistic = mutableListOf<StatisticsItem>()
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())

        val cursor = db.rawQuery("select strftime('%m', $TRANDATE) as date, " +
                "sum($TRANAMOUNT) as amount from $TRANSACTION " +
                "where $TRANUSERID = $userId and $TRANAMOUNT > 0 " +
                "and strftime('%Y', $TRANDATE) = '$year'" +
                "group by date order by date", null)
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val title = cursor.getString(0)
                    val value = cursor.getInt(1)
                    inputStatistic.add(StatisticsItem(title, value/100f))
                } while (cursor.moveToNext())
            }
        }
        return inputStatistic
    }
    fun getStatisticsOutputMonth(userId: Int): MutableList<StatisticsItem> {
        val db = this.readableDatabase
        var outputStatistic = mutableListOf<StatisticsItem>()

        val month = SimpleDateFormat("MM", Locale.getDefault()).format(Date())
        val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val cursor = db.rawQuery("select $CATETITLE, sum($TRANAMOUNT) from $TRANSACTION t " +
                "join $CATEGORY c on c.$CATEID = t.$TRANCATEID " +
                "where $TRANUSERID = $userId and $TRANAMOUNT < 0 " +
                "and strftime('%m', $TRANDATE) = '$month' and strftime('%Y', $TRANDATE) = '$year'" +
                "group by $CATETITLE", null)
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val title = cursor.getString(0)
                    val value = cursor.getFloat(1)
                    outputStatistic.add(StatisticsItem(title, value))
                } while (cursor.moveToNext())
            }
        }
        return outputStatistic
    }
    fun getStatisticsOutputAllTime(userId: Int): MutableList<StatisticsItem> {
        val db = this.readableDatabase
        var outputStatistic = mutableListOf<StatisticsItem>()
        val cursor = db.rawQuery("select $CATETITLE, sum($TRANAMOUNT) from $TRANSACTION t " +
                "join $CATEGORY c on c.$CATEID = t.$TRANCATEID " +
                "where $TRANUSERID = $userId and $TRANAMOUNT < 0 " +
                "group by $CATETITLE", null)
        cursor.use {
            if (cursor.moveToFirst()) {
                do {
                    val title = cursor.getString(0)
                    val value = cursor.getFloat(1)
                    outputStatistic.add(StatisticsItem(title, value))
                } while (cursor.moveToNext())
            }
        }
        return outputStatistic
    }
}