package com.phonedoctor

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.*
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.TextView
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

class AudioActivity : Activity() {
    private lateinit var micTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        micTv = label("")
        screen(
            label("فحص الصوت والاهتزاز", 22f),
            label("ارفع مستوى الصوت ثم جرّب:"),
            button("🔊 السماعة اليسار") { tone(440, true, false, AudioAttributes.USAGE_MEDIA, false) },
            button("🔊 السماعة اليمين") { tone(440, false, true, AudioAttributes.USAGE_MEDIA, false) },
            button("📞 سماعة المكالمات (الأذن)") { tone(440, true, true, AudioAttributes.USAGE_VOICE_COMMUNICATION, true) },
            button("🎤 اختبار المايك (تكلّم 5 ثوانٍ)") { startMic() },
            micTv,
            button("📳 اختبار الاهتزاز") { vibrate() },
            passFail("audio")
        )
    }

    private fun vibrate() {
        val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
        v.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun tone(freq: Int, left: Boolean, right: Boolean, usage: Int, earpiece: Boolean) {
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        Thread {
            try {
                if (earpiece) {
                    am.mode = AudioManager.MODE_IN_COMMUNICATION
                    am.isSpeakerphoneOn = false
                }
                val sr = 44100
                val n = sr * 2
                val buf = ShortArray(n * 2)
                for (i in 0 until n) {
                    val v = (sin(2.0 * PI * freq * i / sr) * Short.MAX_VALUE * 0.5).toInt().toShort()
                    buf[2 * i] = if (left) v else 0
                    buf[2 * i + 1] = if (right) v else 0
                }
                val attrs = AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                val fmt = AudioFormat.Builder()
                    .setSampleRate(sr)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build()
                val t = AudioTrack(attrs, fmt, buf.size * 2, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
                t.write(buf, 0, buf.size)
                t.play()
                Thread.sleep(2200)
                t.release()
            } catch (e: Exception) {
                runOnUiThread { micTv.text = "خطأ في تشغيل الصوت: ${e.message}" }
            } finally {
                if (earpiece) am.mode = AudioManager.MODE_NORMAL
            }
        }.start()
    }

    private fun startMic() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
            return
        }
        Thread {
            try {
                val sr = 44100
                val min = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val rec = AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, min)
                val buf = ShortArray(min)
                rec.startRecording()
                var peak = 0
                val end = System.currentTimeMillis() + 5000
                while (System.currentTimeMillis() < end) {
                    val n = rec.read(buf, 0, buf.size)
                    var m = 0
                    for (i in 0 until n) m = max(m, abs(buf[i].toInt()))
                    peak = max(peak, m)
                    runOnUiThread { micTv.text = "مستوى الصوت: ${m * 100 / 32767}%" }
                }
                rec.stop()
                rec.release()
                runOnUiThread {
                    micTv.text = if (peak < 500) "لم يُلتقط صوت ❌ المايك قد يكون معطلاً"
                    else "المايك يعمل ✓ (أعلى مستوى ${peak * 100 / 32767}%)"
                }
            } catch (e: Exception) {
                runOnUiThread { micTv.text = "خطأ في المايك: ${e.message}" }
            }
        }.start()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startMic()
    }
}
