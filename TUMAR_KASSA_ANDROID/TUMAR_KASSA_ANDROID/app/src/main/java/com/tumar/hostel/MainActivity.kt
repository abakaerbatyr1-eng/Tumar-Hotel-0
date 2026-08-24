package com.tumar.hostel

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private val prefs by lazy { getSharedPreferences("kassa", MODE_PRIVATE) }
    private var total = 0.0
    private lateinit var totalView: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); buildUi(); load() }

    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,24,24,24) }
        val title = TextView(this).apply { text="КАССА"; textSize=30f; setTypeface(typeface,1); gravity=Gravity.CENTER; setPadding(0,10,0,20) }
        val shift = TextView(this).apply { text="ТЕКУЩАЯ СМЕНА\n${shiftText()}"; textSize=16f; setPadding(18,18,18,18) }
        totalView = TextView(this).apply { textSize=32f; setTypeface(typeface,1); gravity=Gravity.CENTER; setPadding(0,24,0,24) }
        val add = Button(this).apply { text="ДОБАВИТЬ ПРОДАЖУ"; setOnClickListener { addSale() } }
        val clear = Button(this).apply { text="ЗАКРЫТЬ СМЕНУ"; setOnClickListener { closeShift() } }
        list = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        root.addView(title); root.addView(shift); root.addView(totalView); root.addView(add); root.addView(clear); root.addView(ScrollView(this).apply { addView(list) }, LinearLayout.LayoutParams(-1,0,1f)); setContentView(root)
    }

    private fun shiftText(): String { val c=Calendar.getInstance(); val end=Calendar.getInstance(); end.add(Calendar.DAY_OF_YEAR,1); return "${fmt(c)} 10:00 → ${fmt(end)} 10:00" }
    private fun fmt(c: Calendar)=SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(c.time)

    private fun addSale() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(10,0,10,0) }
        val name=EditText(this).apply { hint="Название продажи" }
        val amount=EditText(this).apply { hint="Сумма, ₸"; inputType=2 or 8192 }
        box.addView(name); box.addView(amount)
        AlertDialog.Builder(this).setTitle("Новая продажа").setView(box).setPositiveButton("Добавить") { _,_->
            val a=amount.text.toString().replace(',','.').toDoubleOrNull() ?: return@setPositiveButton
            if(a<=0) return@setPositiveButton
            total+=a; prefs.edit().putFloat("total",total.toFloat()).apply(); addRow(name.text.toString().ifBlank{"Продажа"},a)
        }.setNegativeButton("Отмена",null).show()
    }

    private fun addRow(name:String,a:Double) { val t=TextView(this).apply { text="• $name — ${"%.0f".format(a)} ₸"; textSize=17f; setPadding(8,10,8,10) }; list.addView(t,0); totalView.text="${"%.0f".format(total)} ₸" }
    private fun load() { total=prefs.getFloat("total",0f).toDouble(); totalView.text="${"%.0f".format(total)} ₸" }
    private fun closeShift() { prefs.edit().clear().apply(); total=0.0; totalView.text="0 ₸"; list.removeAllViews(); Toast.makeText(this,"Смена закрыта",Toast.LENGTH_SHORT).show() }
}
