package com.phonedoctor

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 15, 30)
    private val panel = Color.rgb(20, 32, 54)
    private val accent = Color.rgb(67, 170, 255)
    private val white = Color.rgb(240, 246, 255)
    private val muted = Color.rgb(160, 180, 205)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        build()
    }

    override fun onResume() {
        super.onResume()
        build()
    }

    private fun build() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(bg)
        }
        setContentView(android.widget.ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(root)
        })

        root.addView(text("ULTRA CONTROL X", 27f, accent, true))
        root.addView(text("SMART DEVICE COMMAND CENTER", 11f, muted, true))
        root.addView(text("مرحباً بك • مركز تشخيص وتحكم هاتفك", 16f, white, true).apply {
            setPadding(0, dp(18), 0, dp(12))
        })

        root.addView(card("الجهاز", "${Build.MANUFACTURER} ${Build.MODEL}",
            "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}"))
        root.addView(card("الذاكرة العشوائية", ramInfo(), "معلومات الذاكرة التي يبلغ عنها النظام"))
        root.addView(card("التخزين", storageInfo(), "المساحة المتاحة في وحدة التخزين الداخلية"))
        root.addView(card("البطارية", batteryInfo(), "مستوى الشحن الحالي"))
        root.addView(card("الاتصال", networkInfo(), "نوع الشبكة النشطة"))

        root.addView(text("أدوات التشخيص", 19f, white, true).apply {
            setPadding(0, dp(22), 0, dp(8))
        })
        Tests.all.forEach { t ->
            val status = when (Results.get(this, t.key)) {
                "ok" -> "✓ "
                "fail" -> "! "
                else -> "› "
            }
            root.addView(actionButton(status + t.title) {
                startActivity(Intent(this, t.cls))
            })
        }
        root.addView(actionButton("معلومات النظام التفصيلية") {
            startActivity(Intent(this, SystemInfoActivity::class.java))
        })
        root.addView(actionButton("التقرير النهائي") {
            startActivity(Intent(this, ReportActivity::class.java))
        })
        root.addView(actionButton("أدوات الإصلاح الآمنة") {
            startActivity(Intent(this, FixActivity::class.java))
        })
        root.addView(actionButton("إعادة ضبط نتائج الفحص") {
            Results.clear(this)
            build()
        })
        root.addView(text("ULTRA CONTROL X • إصدار تجريبي", 11f, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, dp(8))
        })
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        }

    private fun card(title: String, value: String, detail: String): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(panel)
            addView(text(title, 13f, accent, true))
            addView(text(value, 17f, white, true))
            addView(text(detail, 11f, muted, false))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(9) }
        }

    private fun actionButton(title: String, action: () -> Unit): View =
        android.widget.Button(this).apply {
            text = title
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel))
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(5) }
        }

    private fun ramInfo(): String {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        val total = info.totalMem / (1024L * 1024L)
        val available = info.availMem / (1024L * 1024L)
        return String.format(Locale.US, "%,d MB إجمالي • %,d MB متاح", total, available)
    }

    private fun storageInfo(): String = try {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes / (1024L * 1024L * 1024L)
        val free = stat.availableBytes / (1024L * 1024L * 1024L)
        "$free GB متاح من $total GB"
    } catch (_: Exception) {
        "تعذر قراءة معلومات التخزين"
    }

    private fun batteryInfo(): String {
        val intent = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        return if (pct >= 0) "$pct% شحن" else "معلومات البطارية غير متاحة"
    }

    private fun networkInfo(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "غير متصل"
        val caps = cm.getNetworkCapabilities(network) ?: return "حالة الاتصال غير معروفة"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "متصل عبر Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "متصل عبر بيانات الهاتف"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "متصل عبر Ethernet"
            else -> "متصل عبر شبكة أخرى"
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
