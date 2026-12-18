package com.phonedoctor

import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore

class HardwareActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        screen(
            label("الاتصال والكاميرا", 22f),
            label(report()),
            button("📷 افتح تطبيق الكاميرا للتجربة") {
                try { startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }
                catch (_: Exception) { }
            },
            button("⚙️ فتح إعدادات Wi-Fi") {
                try { startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)) } catch (_: Exception) {}
            },
            button("⚙️ فتح إعدادات Bluetooth") {
                try { startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)) } catch (_: Exception) {}
            },
            passFail("hardware")
        )
    }

    private fun mark(name: String, ok: Boolean?) =
        (when (ok) { true -> "✅ "; false -> "❌ "; null -> "❔ " }) + name

    private fun report(): String {
        val pm = packageManager
        val lines = mutableListOf<String>()
        lines += mark("الهاتف يحتوي Wi-Fi", pm.hasSystemFeature(PackageManager.FEATURE_WIFI))
        val wifiOn = try {
            (applicationContext.getSystemService(WIFI_SERVICE) as WifiManager).isWifiEnabled
        } catch (_: Exception) { null }
        lines += mark("حالة Wi-Fi مفعّل", wifiOn)
        lines += mark("الهاتف يحتوي Bluetooth", pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH))
        val btOn: Boolean? = try {
            if (Build.VERSION.SDK_INT >= 31 &&
                checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                null
            } else {
                (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled
            }
        } catch (_: SecurityException) { null }
        lines += mark("حالة Bluetooth مفعّل (قد تتطلب إذناً)", btOn)
        val net = try {
            val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } catch (_: Exception) { null }
        lines += mark("اتصال إنترنت نشط", net)
        lines += mark("NFC", pm.hasSystemFeature(PackageManager.FEATURE_NFC))
        lines += mark("GPS", pm.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS))
        lines += mark("دعم شبكة الهاتف / SIM", pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY))
        lines += mark("ميزة بصمة الإصبع", pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT))
        val cams = try { (getSystemService(CAMERA_SERVICE) as CameraManager).cameraIdList.size } catch (_: Exception) { -1 }
        lines += "عدد الكاميرات التي يعلنها النظام: ${if (cams >= 0) cams else "غير متاح"}"
        lines += ""
        lines += "ملاحظة: هذه قراءة لقدرات النظام وحالات التشغيل، وليست اختباراً مادياً نهائياً لكل قطعة. قد تكون بعض الحالات غير متاحة بسبب قيود Android."
        return lines.joinToString("\n")
    }
}
