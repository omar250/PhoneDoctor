package com.phonedoctor

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View

class DisplayActivity : Activity() {
    private val colors = listOf(Color.RED, Color.GREEN, Color.BLUE, Color.WHITE, Color.BLACK, Color.GRAY)
    private var idx = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive()
        val v = View(this)
        v.setBackgroundColor(colors[0])
        v.setOnClickListener {
            idx++
            if (idx < colors.size) v.setBackgroundColor(colors[idx]) else finishScreen()
        }
        setContentView(v)
    }

    private fun finishScreen() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        screen(
            label("انتهى فحص الشاشة", 22f),
            label("هل رأيت نقاطاً ميتة (سوداء) أو لامعة، أو خطوطاً، أو بقعاً، أو تغيّراً في اللون؟"),
            passFail("display")
        )
    }
}
