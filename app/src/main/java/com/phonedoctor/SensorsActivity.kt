package com.phonedoctor

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView

class SensorsActivity : Activity(), SensorEventListener {
    private lateinit var sm: SensorManager
    private lateinit var tv: TextView
    private val names = linkedMapOf(
        Sensor.TYPE_ACCELEROMETER to "مقياس التسارع",
        Sensor.TYPE_GYROSCOPE to "الجيروسكوب",
        Sensor.TYPE_MAGNETIC_FIELD to "البوصلة (المجال المغناطيسي)",
        Sensor.TYPE_PROXIMITY to "حساس القرب",
        Sensor.TYPE_LIGHT to "حساس الضوء"
    )
    private val vals = linkedMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sm = getSystemService(SENSOR_SERVICE) as SensorManager
        tv = label("")
        val total = sm.getSensorList(Sensor.TYPE_ALL).size
        names.keys.forEach { vals[it] = if (sm.getDefaultSensor(it) == null) "غير موجود ❌" else "بانتظار قراءة..." }
        render()
        screen(
            label("فحص الحساسات", 22f),
            label("عدد الحساسات في الهاتف: $total"),
            label("حرّك الهاتف، قرّب يدك من أعلى الشاشة، وغطِّ حساس الضوء."),
            tv,
            passFail("sensors")
        )
    }

    override fun onResume() {
        super.onResume()
        names.keys.forEach { t -> sm.getDefaultSensor(t)?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) } }
    }

    override fun onPause() {
        super.onPause()
        sm.unregisterListener(this)
    }

    private fun render() {
        tv.text = names.entries.joinToString("\n\n") { (t, n) -> "$n:\n${vals[t]}" }
    }

    override fun onSensorChanged(e: SensorEvent) {
        vals[e.sensor.type] = e.values.take(3).joinToString("  ") { "%.2f".format(it) }
        render()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
