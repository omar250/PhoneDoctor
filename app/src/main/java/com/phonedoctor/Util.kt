package com.phonedoctor

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.*

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

object Results {
    private fun p(c: Context) = c.getSharedPreferences("results", Context.MODE_PRIVATE)
    fun set(c: Context, key: String, ok: Boolean) { p(c).edit().putString(key, if (ok) "ok" else "fail").apply() }
    fun get(c: Context, key: String): String? = p(c).getString(key, null)
    fun clear(c: Context) { p(c).edit().clear().apply() }
}

class Test(val key: String, val title: String, val cls: Class<*>, val advice: String)

object Tests {
    val all = listOf(
        Test("battery", "البطارية", BatteryActivity::class.java,
            "البطارية فيها مشكلة: جرّب شاحناً وكابلاً أصليين، وإن بقيت المشكلة فغالباً تحتاج تغيير البطارية عند فني."),
        Test("display", "الشاشة (ألوان / نقاط ميتة)", DisplayActivity::class.java,
            "الشاشة فيها نقاط ميتة أو خلل ألوان: هذا عطل عتاد يحتاج تغيير الشاشة."),
        Test("touch", "اللمس", TouchActivity::class.java,
            "اللمس لا يعمل في بعض المناطق: انزع واقي الشاشة ونظّفها، وإن استمر فالعطل في شاشة اللمس."),
        Test("audio", "الصوت والمايك والاهتزاز", AudioActivity::class.java,
            "مشكلة صوت: نظّف فتحات السماعة والمايك، وتأكد من عدم وجود سماعة موصولة، وإلا فالعطل في القطعة نفسها."),
        Test("sensors", "الحساسات", SensorsActivity::class.java,
            "حساس لا يعمل: أعد تشغيل الهاتف، وإن استمر فقد يحتاج الهاتف صيانة أو تحديث نظام."),
        Test("hardware", "الواي فاي / البلوتوث / الكاميرا", HardwareActivity::class.java,
            "مشكلة اتصال أو كاميرا: جرّب إعادة ضبط إعدادات الشبكة، وإن استمر فالعطل غالباً في العتاد.")
    )
}

fun Context.label(s: String, size: Float = 16f): TextView = TextView(this).apply {
    text = s
    textSize = size
    setPadding(0, dp(6), 0, dp(6))
    setTextColor(Color.parseColor("#222222"))
}

fun Context.button(s: String, onClick: () -> Unit): Button = Button(this).apply {
    text = s
    setOnClickListener { onClick() }
}

fun Activity.screen(vararg views: View): LinearLayout {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(24), dp(16), dp(16))
    }
    views.forEach { col.addView(it) }
    setContentView(ScrollView(this).apply { addView(col) })
    return col
}

fun Activity.passFail(key: String): LinearLayout {
    val act = this
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val ok = button("✓ سليم") { Results.set(act, key, true); act.finish() }
    val bad = button("✗ فيه عطل") { Results.set(act, key, false); act.finish() }
    row.addView(ok, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
    row.addView(bad, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
    return row
}

@Suppress("DEPRECATION")
fun Activity.immersive() {
    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
}
