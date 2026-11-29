package com.phonedoctor

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle

class ReportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sb = StringBuilder()
        sb.append("تقرير فحص ${Build.MANUFACTURER} ${Build.MODEL}\n\n")
        val advice = StringBuilder()
        var bad = 0
        var pending = 0
        Tests.all.forEach { t ->
            when (Results.get(this, t.key)) {
                "ok" -> sb.append("✅ ${t.title}: سليم\n")
                "fail" -> { sb.append("❌ ${t.title}: فيه عطل\n"); advice.append("• ${t.advice}\n\n"); bad++ }
                else -> { sb.append("⬜ ${t.title}: لم يُفحص\n"); pending++ }
            }
        }
        sb.append("\n")
        sb.append(
            when {
                bad > 0 -> "تم اكتشاف $bad عطل/أعطال."
                pending > 0 -> "لم تكتمل كل الفحوصات بعد."
                else -> "كل الفحوصات سليمة 🎉"
            }
        )
        val text = sb.toString()
        val col = screen(label("التقرير النهائي", 22f), label(text))
        if (advice.isNotEmpty()) {
            col.addView(label("الحلول المقترحة:", 18f))
            col.addView(label(advice.toString()))
        }
        col.addView(button("مشاركة التقرير") {
            val i = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text + "\n\n" + advice)
            }
            startActivity(Intent.createChooser(i, "مشاركة"))
        })
    }
}
