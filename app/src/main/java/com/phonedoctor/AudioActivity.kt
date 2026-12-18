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
    @Volatile private var recording = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        micTv = label("اختبار الميكروفون لم يبدأ بعد.")
        screen(
            label("فحص الصوت والاهتزاز", 22f),
            label("اخفض مستوى الصوت أولاً، ثم ارفع الصوت تدريجياً أثناء الاختبار."),
            button("🔊 اختبار القناة الصوتية اليسرى") { tone(440, true, false) },
            button("🔊 اختبار القناة الصوتية اليمنى") { tone(440, false, true) },
            button("🔊 اختبار السماعة العلوية") { tone(440, true, true, true) },
            button("🎤 اختبار الميكروفون (5 ثوانٍ)") { startMic() },
            micTv,
            button("📳 اختبار الاهتزاز") { vibrate() },
            passFail("audio")
        )
    }

    private fun vibrate() {
        val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (!v.hasVibrator()) {
            micTv.text = "هذا الجهاز لا يعلن عن محرك اهتزاز."
            return
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createOneShot(700, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(700)
        }
    }

    private fun tone(freq: Int, left: Boolean, right: Boolean, earpiece: Boolean = false) {
        Thread {
            var track: AudioTrack? = null
            val am = getSystemService(AUDIO_SERVICE) as AudioManager
            val oldMode = am.mode
            try {
                if (earpiece) {
                    @Suppress("DEPRECATION")
                    run { am.mode = AudioManager.MODE_IN_COMMUNICATION; am.isSpeakerphoneOn = false }
                }
                val sr = 44100
                val frames = sr * 2
                val buf = ShortArray(frames * 2)
                for (i in 0 until frames) {
                    val sample = (sin(2.0 * PI * freq * i / sr) * Short.MAX_VALUE * 0.35).toInt().toShort()
                    buf[2 * i] = if (left) sample else 0
                    buf[2 * i + 1] = if (right) sample else 0
                }
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
                val fmt = AudioFormat.Builder().setSampleRate(sr)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build()
                track = AudioTrack(attrs, fmt, buf.size * 2, AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE)
                if (track.state != AudioTrack.STATE_INITIALIZED) error("تعذر تهيئة مسار الصوت")
                val written = track.write(buf, 0, buf.size)
                if (written <= 0) error("تعذرت كتابة بيانات الصوت")
                track.play()
                Thread.sleep(2100)
            } catch (e: Exception) {
                runOnUiThread { micTv.text = "تعذر تشغيل اختبار الصوت: ${e.message ?: "خطأ غير معروف"}" }
            } finally {
                try { track?.stop() } catch (_: Exception) {}
                track?.release()
                if (earpiece) {
                    @Suppress("DEPRECATION")
                    run { am.isSpeakerphoneOn = true; am.mode = oldMode }
                }
            }
        }.start()
    }

    private fun startMic() {
        if (recording) return
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
            return
        }
        recording = true
        micTv.text = "استمع إلى صوتك الآن..."
        Thread {
            var rec: AudioRecord? = null
            try {
                val sr = 44100
                val min = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT)
                if (min <= 0) error("إعدادات تسجيل الصوت غير مدعومة")
                val recorder = AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, max(min, sr / 5))
                rec = recorder
                if (recorder.state != AudioRecord.STATE_INITIALIZED) error("تعذر تهيئة الميكروفون")
                val buf = ShortArray(max(min, 2048))
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) error("لم يبدأ التسجيل")
                var peak = 0
                val end = System.currentTimeMillis() + 5000
                while (System.currentTimeMillis() < end && recording) {
                    val n = recorder.read(buf, 0, buf.size)
                    if (n < 0) error("تعذر قراءة الميكروفون: $n")
                    var level = 0
                    for (i in 0 until n) level = max(level, abs(buf[i].toInt()))
                    peak = max(peak, level)
                    runOnUiThread { micTv.text = "مستوى الإشارة: ${level * 100 / 32767}%" }
                }
                runOnUiThread {
                    micTv.text = if (peak < 100) "لم تُلتقط إشارة واضحة. تحقق من الإذن والبيئة."
                    else "تم التقاط صوت ✓ أعلى إشارة: ${peak * 100 / 32767}%"
                }
            } catch (e: Exception) {
                runOnUiThread { micTv.text = "تعذر اختبار الميكروفون: ${e.message ?: "خطأ غير معروف"}" }
            } finally {
                try { if (rec?.recordingState == AudioRecord.RECORDSTATE_RECORDING) rec.stop() } catch (_: Exception) {}
                rec?.release()
                recording = false
            }
        }.start()
    }

    override fun onPause() {
        recording = false
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startMic()
        else if (requestCode == 1) micTv.text = "لم يتم منح إذن الميكروفون؛ بقية اختبارات الصوت تعمل بشكل مستقل."
    }
}
