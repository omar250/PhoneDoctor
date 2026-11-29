package com.phonedoctor

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View

class GridTouchView(c: Context, private val onDone: () -> Unit) : View(c) {
    private val cols = 8
    private val rows = 14
    private val hit = BooleanArray(cols * rows)
    private val paint = Paint()
    private var done = false

    override fun onDraw(cv: Canvas) {
        val cw = width / cols.toFloat()
        val ch = height / rows.toFloat()
        for (y in 0 until rows) for (x in 0 until cols) {
            paint.color = if (hit[y * cols + x]) Color.parseColor("#2e7d32") else Color.parseColor("#37474f")
            cv.drawRect(x * cw + 2, y * ch + 2, (x + 1) * cw - 2, (y + 1) * ch - 2, paint)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val cw = width / cols.toFloat()
        val ch = height / rows.toFloat()
        for (k in 0 until e.pointerCount) {
            val x = (e.getX(k) / cw).toInt().coerceIn(0, cols - 1)
            val y = (e.getY(k) / ch).toInt().coerceIn(0, rows - 1)
            hit[y * cols + x] = true
        }
        invalidate()
        if (!done && hit.all { it }) { done = true; onDone() }
        return true
    }
}

class TouchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive()
        setContentView(GridTouchView(this) { finishScreen() })
    }

    private fun finishScreen() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        screen(
            label("اكتملت كل المربعات ✓", 22f),
            label("اللمس يعمل في كامل الشاشة. اضغط سليم لتسجيل النتيجة."),
            passFail("touch")
        )
    }
}
