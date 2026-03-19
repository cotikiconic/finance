package com.example.myfinances

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.widget.Toast

class StatisticsActivity : AppCompatActivity() {
    var ID: Int = 0
    private var colorText: Int = 0
    private var colorElement: Int = 0
    private var colorBack: Int = 0

    private lateinit var db: DataBase
    private lateinit var userData: SaveUserData
    private lateinit var listOutput: MutableList<StatisticsItem>
    private lateinit var listInput: MutableList<StatisticsItem>

    private lateinit var llClose: LinearLayout
    private lateinit var ivBackground: ImageView
    private lateinit var pcOutput: PieChart
    private lateinit var bcInput: BarChart
    private lateinit var ivSavePieChart: ImageView
    private lateinit var tvOutputMonth: TextView
    private lateinit var tvOutputAll: TextView
    private lateinit var tvOutputInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_statistics)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()

        ID = userData.getUserId()!!

        selectOutputForMonth()

        listInput = db.getStatisticsInputMonth(ID)
        completeChartInput(listInput)

        tvOutputMonth.setOnClickListener {
            selectOutputForMonth()
        }
        tvOutputAll.setOnClickListener {
            selectOutputForAll()
        }
        pcOutput.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                if (e is PieEntry) {
                    val title = e.label
                    val value = FormatedMoney(getValue(title).toInt())
                    tvOutputInfo.text = "$title (${value.formatedToMoney()} руб.)"
                }
            }
            override fun onNothingSelected() {
                tvOutputInfo.text = "категория не выбрана"
            }
        })
        llClose.setOnClickListener {
            db.close()
            finish()
        }
        ivSavePieChart.setOnClickListener {
            exportAndShareChart(pcOutput)
            Toast.makeText(applicationContext, "диаграмма сохранена в галерею", Toast.LENGTH_SHORT).show()
        }
    }
    fun selectOutputForMonth() {
        tvOutputMonth.setBackgroundResource(R.drawable.rectangle_rounded15dark)
        tvOutputAll.setBackgroundResource(R.drawable.rectangle_rounded15)

        listOutput = db.getStatisticsOutputMonth(ID)
        completeChartOutput(listOutput)
    }
    fun selectOutputForAll() {
        tvOutputMonth.setBackgroundResource(R.drawable.rectangle_rounded15)
        tvOutputAll.setBackgroundResource(R.drawable.rectangle_rounded15dark)

        listOutput = db.getStatisticsOutputAllTime(ID)
        completeChartOutput(listOutput)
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
    fun init() {
        llClose = findViewById(R.id.stat_ll_close)
        ivBackground = findViewById(R.id.stat_iv_background)
        pcOutput = findViewById(R.id.stat_pc_output)
        bcInput = findViewById(R.id.stat_bc_input)
        ivSavePieChart = findViewById(R.id.stat_iv_savepc)
        tvOutputMonth = findViewById(R.id.stat_tv_outputmonth)
        tvOutputAll = findViewById(R.id.stat_tv_outputall)
        tvOutputInfo = findViewById(R.id.stat_tv_outputinfo)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            makeBlur()
        }

        val typedValue = TypedValue()
        theme.resolveAttribute(com.google.android.material.R.attr.colorAccent, typedValue, true)
        colorText = typedValue.data
        theme.resolveAttribute(com.google.android.material.R.attr.colorOnPrimary, typedValue, true)
        colorElement = typedValue.data
        theme.resolveAttribute(com.google.android.material.R.attr.background, typedValue, true)
        colorBack = typedValue.data
    }
    override fun onBackPressed() {
        super.onBackPressed()
        db.close()
        finish()
    }
    @RequiresApi(31)
    private fun makeBlur() {
        val blurEffect = RenderEffect.createBlurEffect(50f, 50f, Shader.TileMode.MIRROR)
        ivBackground.setRenderEffect(blurEffect)
    }
    fun completeChartInput(listInput: MutableList<StatisticsItem>) {
        // Данные для графика
        val months = listOf("янв", "фев", "мар", "апр", "май", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")

        val entries = mutableListOf<BarEntry>()

        val monthToValueMap = listInput.associateBy(
            { it.title.toInt()-1 }, // ключ — номер месяца
            { it.value }          // значение — сумма
        )

        for (m in 0..11) {
            val value = monthToValueMap[m] ?: 0f
            entries.add(BarEntry(m.toFloat(), value))
        }

        val dataSet = BarDataSet(entries, "доходы") // Название набора данных


        dataSet.color = colorElement
        dataSet.valueTextColor = colorText
        dataSet.label = ""

        bcInput.data = BarData(dataSet)
        bcInput.legend.isEnabled = false
        bcInput.description.isEnabled = false

        bcInput.xAxis.valueFormatter = IndexAxisValueFormatter(months) // добавляем месяцы
        bcInput.xAxis.isGranularityEnabled = false
        bcInput.xAxis.granularity = 1f // Отображение каждой метки
        bcInput.xAxis.labelRotationAngle = -45f // Поворот меток для лучшей читаемости
        bcInput.xAxis.textColor = colorText
        bcInput.axisLeft.textColor = colorText
        bcInput.axisLeft.granularity = 1f
        bcInput.axisLeft.isEnabled = true
        bcInput.axisRight.isEnabled = false // Отключение правой оси Y
        bcInput.axisLeft.axisMinimum = 0f // Установить минимальное значение оси Y
        bcInput.invalidate() // Обновление графика

    }
    class MyXAxisValueFormatter : ValueFormatter() {
        private val labels = arrayOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн")

        fun getAxisLabel(value: Float): String {
            return labels[value.toInt()]
        }
    }
    fun completeChartOutput(listValue: MutableList<StatisticsItem>) {
        val entries = getOutputsPercent(listValue)

        val colorList = listOf(
            ContextCompat.getColor(this, R.color.pink_light),
            ContextCompat.getColor(this, R.color.purple_light),
            ContextCompat.getColor(this, R.color.bluedark_light),
            ContextCompat.getColor(this, R.color.blue_light),
            ContextCompat.getColor(this, R.color.greenblue_light),
            ContextCompat.getColor(this, R.color.green_light),
            ContextCompat.getColor(this, R.color.yellow_light),
            ContextCompat.getColor(this, R.color.orange_light),
            ContextCompat.getColor(this, R.color.red_light),
            ContextCompat.getColor(this, R.color.pink_light),
            ContextCompat.getColor(this, R.color.purple_light),
            ContextCompat.getColor(this, R.color.bluedark_light),
            ContextCompat.getColor(this, R.color.blue_light),
            ContextCompat.getColor(this, R.color.greenblue_light),
            ContextCompat.getColor(this, R.color.green_light),
            ContextCompat.getColor(this, R.color.yellow_light),
            ContextCompat.getColor(this, R.color.orange_light),
            ContextCompat.getColor(this, R.color.red_light)
        )

        // настройка данных
        val dataSet = PieDataSet(entries, null).apply {
            this.colors = colorList.take(entries.size)  // цвета
            valueTextSize = 16f                         // размер текста
            valueTextColor = colorText               // цвет текста
            setDrawValues(true)                         // показывать значения
        }

        // настройка самой диаграммы
        dataSet.sliceSpace = 3f                             // пространство между частями
        pcOutput.isDrawHoleEnabled = true                   // рисование центра
        pcOutput.holeRadius = 50f                           // радиус центра (% от диаграммы)
        pcOutput.transparentCircleRadius = 55f              // радиус прозрачного круга
        pcOutput.setHoleColor(Color.TRANSPARENT)            // прозрачный центр

        // настройка легенды
        pcOutput.legend.isEnabled = true
        pcOutput.legend.textSize = 14f
        pcOutput.legend.textColor = colorText
        pcOutput.legend.orientation = Legend.LegendOrientation.VERTICAL
        pcOutput.legend.verticalAlignment = Legend.LegendVerticalAlignment.CENTER
        pcOutput.legend.horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
        pcOutput.description.isEnabled = false          // описание
        pcOutput.setDrawEntryLabels(false)              // подписи секций

        pcOutput.data = PieData(dataSet)
        pcOutput.invalidate()
    }
    fun getOutputsPercent(listValue: MutableList<StatisticsItem>): ArrayList<PieEntry> {
        var sumValue = 0f
        for (item in listValue) {
            sumValue += item.value
        }
        val percent = 100f/sumValue
        var percentList = mutableListOf<StatisticsItem>()
        for (item in listValue) {
            percentList.add(StatisticsItem(item.title, item.value*percent))
        }
        var enters = arrayListOf<PieEntry>()
        for (item in percentList) {
            enters.add(PieEntry(item.value, item.title))
        }
        return enters
    }
    fun getValue(title: String): Float {
        var value = 0f
        for (item in listOutput) {
            if (item.title == title) {
                value = item.value
                break
            }
        }
        return value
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
    class PercentValueFormatter : ValueFormatter() {
        override fun getPointLabel(entry: Entry?): String {
            return "${entry?.y?.let { String.format("%.0", it) }}%" // Форматируем значение и добавляем знак процента
        }
    }

    fun exportAndShareChart(chart: PieChart) {
        // Создаем Bitmap для экспорта
        val width = chart.width
        val height = chart.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Устанавливаем однотонный фон
        canvas.drawColor(colorBack)

        // Рисуем график на канвасе
        chart.draw(canvas)

        // Определяем путь для сохранения изображения
        val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val file = File(path, "chart_image.jpg") // Вы можете изменить расширение на .jpg

        try {
            // Создаем поток для записи файла
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream) // Используйте CompressFormat.JPEG для JPG
            outputStream.flush()
            outputStream.close()

            // Создаем Uri для файла с помощью FileProvider
            val uri: Uri = FileProvider.getUriForFile(this, "${this.packageName}.fileprovider", file)

            // Создаем Intent для отправки изображения
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "image/jpeg" // Измените на "image/jpeg" для JPG
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            // Запускаем окно выбора приложения
            val chooser = Intent.createChooser(shareIntent, "Share Chart")
            startActivity(chooser)

            Log.d("ChartExport", "Chart exported to ${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("ChartExport", "Error exporting chart: ${e.message}")
        }
    }
}