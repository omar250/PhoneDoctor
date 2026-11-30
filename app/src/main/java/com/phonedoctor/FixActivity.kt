package com.phonedoctor

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

class FixActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = screen(
            label("أدوات الإصلاح", 22f),
            label("الأعطال البرمجية يمكن علاجها من هنا. أعطال العتاد (شاشة، بطارية، سماعة...) تحتاج تغيير القطعة عند فني.")
        )
        val items = listOf(
            "🔋 موفّر الطاقة" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
            "🔋 استثناء التطبيقات من تحسين البطارية" to Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
            "💾 التخزين (لمسح الملفات والكاش)" to Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            "📱 كل التطبيقات (مسح بيانات تطبيق معطّل / إيقاف مستهلك)" to Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            "🖥 إعدادات الشاشة" to Settings.ACTION_DISPLAY_SETTINGS,
            "🔊 إعدادات الصوت" to Settings.ACTION_SOUND_SETTINGS,
            "📶 الواي فاي" to Settings.ACTION_WIFI_SETTINGS,
            "🔵 البلوتوث" to Settings.ACTION_BLUETOOTH_SETTINGS,
            "⬆️ تحديث النظام" to "android.settings.SYSTEM_UPDATE_SETTINGS",
            "⚙️ الإعدادات العامة (النسخ الاحتياطي وإعادة الضبط)" to Settings.ACTION_SETTINGS
        )
        items.forEach { (title, action) ->
            col.addView(button(title) {
                try { startActivity(Intent(action)) }
                catch (e: Exception) { Toast.makeText(this, "غير متاح على هذا الهاتف", Toast.LENGTH_SHORT).show() }
            })
        }
        col.addView(label("نصيحة: أعد تشغيل الهاتف أولاً، فهذا يحلّ كثيراً من المشاكل البرمجية."))
    }
}
