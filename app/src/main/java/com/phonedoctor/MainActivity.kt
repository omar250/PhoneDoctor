package com.phonedoctor

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        build()
    }

    override fun onResume() {
        super.onResume()
        build()
    }

    private fun build() {
        val col = screen(
            label("Phone Doctor", 26f),
            label("فحص شامل للهاتف. نفّذ كل فحص ثم اضغط سليم أو فيه عطل.")
        )
        Tests.all.forEach { t ->
            val st = when (Results.get(this, t.key)) { "ok" -> "✅ "; "fail" -> "❌ "; else -> "⬜ " }
            col.addView(button(st + t.title) { startActivity(Intent(this, t.cls)) })
        }
        col.addView(button("ℹ️ معلومات النظام") { startActivity(Intent(this, SystemInfoActivity::class.java)) })
        col.addView(button("📋 التقرير النهائي") { startActivity(Intent(this, ReportActivity::class.java)) })
        col.addView(button("🛠 أدوات الإصلاح") { startActivity(Intent(this, FixActivity::class.java)) })
        col.addView(button("إعادة ضبط النتائج") { Results.clear(this); build() })
    }
}
