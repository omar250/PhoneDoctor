package com.phonedoctor

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView

class BatteryActivity : Activity() {
    private lateinit var tv: TextView
    private val h = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() { refresh(); h.postDelayed(this, 2000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tv = label("", 17f)
        screen(label("فحص البطارية", 22f), tv, passFail("battery"))
    }

    override fun onResume() { super.onResume(); tick.run() }
    override fun onPause() { super.onPause(); h.removeCallbacks(tick) }

    private fun refresh() {
        val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (scale > 0) level * 100 / scale else -1
        val temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
        val volt = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val healthCode = i.getIntExtra(BatteryManager.EXTRA_HEALTH, 0)
        val health = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "جيدة"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "ساخنة جداً"
            BatteryManager.BATTERY_HEALTH_DEAD -> "تالفة"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "جهد زائد"
            BatteryManager.BATTERY_HEALTH_COLD -> "باردة"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "عطل غير محدد"
            else -> "غير معروفة"
        }
        val status = when (i.getIntExtra(BatteryManager.EXTRA_STATUS, 0)) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "تشحن"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "تفرغ"
            BatteryManager.BATTERY_STATUS_FULL -> "ممتلئة"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "لا تشحن"
            else -> "غير معروف"
        }
        val plugged = when (i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
            BatteryManager.BATTERY_PLUGGED_AC -> "شاحن جداري"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "لاسلكي"
            else -> "غير موصول"
        }
        val tech = i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "-"
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val counter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)

        val sb = StringBuilder()
        sb.append("النسبة: $pct%\n")
        sb.append("الحالة: $status\n")
        sb.append("الصحة: $health\n")
        sb.append("الحرارة: $temp °C\n")
        sb.append("الجهد: $volt mV\n")
        sb.append("الشحن: $plugged\n")
        sb.append("النوع: $tech\n")
        if (counter > 0) sb.append("الشحنة الحالية: ${counter / 1000} mAh\n")
        if (current != 0 && current != Int.MIN_VALUE) sb.append("التيار الحالي: ${current / 1000} mA\n")
        sb.append("\n")
        if (temp >= 45f) sb.append("⚠ الحرارة مرتفعة\n")
        if (healthCode != BatteryManager.BATTERY_HEALTH_GOOD) sb.append("⚠ صحة البطارية ليست جيدة\n")
        if (plugged == "غير موصول") sb.append("وصّل الشاحن لتختبر الشحن أيضاً.\n")
        tv.text = sb.toString()
    }
}
