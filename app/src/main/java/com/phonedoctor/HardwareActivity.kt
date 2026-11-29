package com.phonedoctor

import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.MediaStore

class HardwareActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen(
            label("الاتصال والكاميرا", 22f),
            label(report()),
            button("📷 افتح الكاميرا للتجربة") {
                try { startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) } catch (e: Exception) { }
            },
            passFail("hardware")
        )
    }

    private fun mark(name: String, ok: Boolean?) =
        (when (ok) { true -> "✅ "; false -> "❌ "; null -> "❔ " }) + name

    private fun report(): String {
        val pm = packageManager
        val lines = mutableListOf<String>()

        lines += mark("الهاتف يحتوي واي فاي", pm.hasSystemFeature(PackageManager.FEATURE_WIFI))
        val wifiOn = try { (applicationContext.getSystemService(WIFI_SERVICE) as WifiManager).isWifiEnabled } catch (e: Exception) { null }
        lines += mark("الواي فاي مفعّل", wifiOn)

        lines += mark("الهاتف يحتوي بلوتوث", pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH))
        val btOn = try { (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled } catch (e: Exception) { null }
        lines += mark("البلوتوث مفعّل", btOn)

        val net = try {
            val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } catch (e: Exception) { null }
        lines += mark("متصل بالإنترنت", net)

        lines += mark("NFC", pm.hasSystemFeature(PackageManager.FEATURE_NFC))
        lines += mark("GPS", pm.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS))
        lines += mark("شبكة الاتصال (SIM)", pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY))
        lines += mark("بصمة الإصبع", pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT))

        val cams = try { (getSystemService(CAMERA_SERVICE) as CameraManager).cameraIdList.size } catch (e: Exception) { -1 }
        lines += "عدد الكاميرات المكتشفة: ${if (cams >= 0) cams else "؟"}"
        lines += ""
        lines += "ملاحظة: ❌ في «مفعّل» تعني أنه مطفأ فقط، فشغّله وأعد الفتح. أما ❌ في «يحتوي» فقد يعني أن الجهاز لا يملك هذه الميزة أو أن القطعة غير مكتشفة."
        return lines.joinToString("\n")
    }
}
