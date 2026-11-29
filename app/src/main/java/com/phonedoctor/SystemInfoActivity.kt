package com.phonedoctor

import android.app.Activity
import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs

class SystemInfoActivity : Activity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mi = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
        val st = StatFs(Environment.getDataDirectory().path)
        val total = st.blockSizeLong * st.blockCountLong
        val free = st.blockSizeLong * st.availableBlocksLong
        val dm = resources.displayMetrics
        val hz = windowManager.defaultDisplay.refreshRate
        fun gb(b: Long) = "%.1f GB".format(b / 1024.0 / 1024.0 / 1024.0)

        val s = """
            الشركة: ${Build.MANUFACTURER}
            الموديل: ${Build.MODEL}
            الجهاز: ${Build.DEVICE}
            أندرويد: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})
            تحديث الأمان: ${Build.VERSION.SECURITY_PATCH}
            المعالج: ${Build.SUPPORTED_ABIS.joinToString()}
            عدد الأنوية: ${Runtime.getRuntime().availableProcessors()}
            الذاكرة العشوائية: ${gb(mi.totalMem)} (المتاح ${gb(mi.availMem)})
            التخزين: ${gb(total)} (الحر ${gb(free)})
            الشاشة: ${dm.widthPixels}×${dm.heightPixels} — ${dm.densityDpi} dpi — ${hz.toInt()} Hz
            Build: ${Build.DISPLAY}
        """.trimIndent()
        screen(label("معلومات النظام", 22f), label(s, 16f))
    }
}
