package com.astotg.prototype

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Android target readiness screen.
 *
 * This module performs real USB enumeration and identifies the standard ADB
 * interface (class 0xFF, subclass 0x42, protocol 0x01). It deliberately does
 * not claim remote display/control until an authenticated ADB transport exists.
 */
object RemoteAccessModule {
    private const val USB_PERMISSION = "com.astotg.prototype.USB_PERMISSION"
    private const val ADB_CLASS = 0xFF
    private const val ADB_SUBCLASS = 0x42
    private const val ADB_PROTOCOL = 0x01

    fun addTo(root: LinearLayout, activity: Activity) {
        val usb = activity.getSystemService(Context.USB_SERVICE) as UsbManager
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14))
            setBackgroundColor(0xFF172133.toInt())
        }
        fun label(value: String, color: Int = 0xFFB9C6D8.toInt()) =
            TextView(activity).apply {
                text = value
                textSize = 12f
                setTextColor(color)
                setPadding(0, dp(activity, 5), 0, dp(activity, 5))
            }
        fun button(value: String, action: () -> Unit) =
            Button(activity).apply {
                text = value
                isAllCaps = false
                setOnClickListener { action() }
            }

        card.addView(label("REMOTE DIAGNOSTIC • ANDROID TARGET", 0xFFFFFFFF.toInt()))
        card.addView(label(
            "Tujuan: memeriksa kesiapan koneksi ADB melalui kabel OTG. HP target harus Android, menyala, USB debugging diaktifkan, lalu pemilik target menyetujui sidik jari RSA pada layar target."
        ))

        val result = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 10), dp(activity, 10), dp(activity, 10), dp(activity, 10))
            setBackgroundColor(0xFF223046.toInt())
        }
        card.addView(result)

        fun render() {
            result.removeAllViews()
            val devices = usb.deviceList.values.toList()
            result.addView(label("Perangkat USB terdeteksi: ${devices.size}", 0xFF31BEA4.toInt()))
            if (devices.isEmpty()) {
                result.addView(label("Belum ada perangkat. Sambungkan HP target menggunakan kabel data dan adaptor OTG yang mendukung data."))
            }
            devices.forEachIndexed { index, device ->
                val adb = hasAdbInterface(device)
                result.addView(label(
                    "Target kandidat ${index + 1}\nVID: 0x${device.vendorId.toString(16).uppercase().padStart(4, '0')} • PID: 0x${device.productId.toString(16).uppercase().padStart(4, '0')}\nNama USB: ${device.deviceName}\nInterface ADB: ${if (adb) "TERDETEKSI" else "tidak terdeteksi"}\nIzin USB: ${if (usb.hasPermission(device)) "diberikan" else "belum diberikan"}",
                    if (adb) 0xFF31BEA4.toInt() else 0xFFFFC16B.toInt()
                ))
                if (!usb.hasPermission(device)) {
                    result.addView(button("MINTA IZIN USB UNTUK PERANGKAT ${index + 1}") {
                        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                            if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
                        val intent = Intent(USB_PERMISSION).setPackage(activity.packageName)
                        val pending = PendingIntent.getBroadcast(activity, device.deviceId, intent, flags)
                        usb.requestPermission(device, pending)
                    })
                }
            }
            result.addView(label(
                "Status kendali layar: BELUM TERHUBUNG. Deteksi interface ADB dan izin USB bukan sesi ADB yang terautentikasi. Versi ini belum menjalankan handshake ADB/RSA, streaming screencap, atau perintah input; karena itu tidak menampilkan layar palsu dan tidak mengirim sentuhan yang belum didukung.",
                0xFFFFC16B.toInt()
            ))
        }

        card.addView(button("PINDAI KESIAPAN ADB") { render() })
        card.addView(label(
            "PERSIAPAN PADA ANDROID TARGET\n1. Pemilik membuka Setelan > Tentang ponsel, lalu mengetuk Nomor bentukan 7 kali (nama menu dapat berbeda).\n2. Buka Opsi pengembang dan aktifkan USB debugging.\n3. Sambungkan kabel data ke HP teknisi melalui OTG.\n4. Baca dan setujui prompt 'Allow USB debugging' pada HP target. Jangan menyetujui komputer/perangkat yang tidak dikenal.\n5. Kembali ke sini dan pindai ulang."
        ))
        card.addView(label(
            "iPHONE: iOS tidak menyediakan ADB. Modul ini tidak dapat menampilkan atau mengendalikan layar iPhone melalui OTG. Pemeriksaan iPhone dibatasi pada identitas/koneksi dan jalur diagnostik resmi yang tersedia.",
            0xFFFFC16B.toInt()
        ))
        card.addView(label(
            "Privasi: koneksi hanya boleh dilakukan pada perangkat milik Anda atau perangkat pelanggan yang memberikan izin. Modul ini tidak membuka passcode, Activation Lock, atau data pribadi tanpa otorisasi."
        ))
        root.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(activity, 10) })
        render()
    }

    private fun hasAdbInterface(device: UsbDevice): Boolean {
        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)
            if (intf.interfaceClass == ADB_CLASS &&
                intf.interfaceSubclass == ADB_SUBCLASS &&
                intf.interfaceProtocol == ADB_PROTOCOL) return true
        }
        return false
    }

    private fun dp(activity: Activity, value: Int): Int =
        (value * activity.resources.displayMetrics.density).toInt()
}
