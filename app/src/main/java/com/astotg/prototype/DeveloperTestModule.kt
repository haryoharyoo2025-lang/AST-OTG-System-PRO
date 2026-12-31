package com.astotg.prototype

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Build
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONObject
import java.io.File

/** Runtime self-tests for application functions on the technician's Android host. */
object DeveloperTestModule {
    private data class Result(val name: String, val passed: Boolean, val detail: String)

    fun addTo(root: LinearLayout, activity: Activity) {
        val summary = TextView(activity).apply {
            text = "STATUS: MENUNGGU PENGUJIAN"
            textSize = 14f
            setTextColor(0xFF31BEA4.toInt())
            setPadding(0, 8, 0, 8)
        }
        val output = TextView(activity).apply {
            text = "Belum ada pengujian dijalankan."
            textSize = 13f
            setTextColor(0xFFE0E8F2.toInt())
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xFF172133.toInt())
        }
        root.addView(TextView(activity).apply {
            text = "PENGEMBANGAN & PENGUJIAN APLIKASI"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 8)
        })
        root.addView(TextView(activity).apply {
            text = "Self-test runtime memeriksa fungsi aplikasi dan kemampuan Android host."
            textSize = 12f
            setTextColor(0xFFB9C6D8.toInt())
        })
        root.addView(Button(activity).apply {
            text = "JALANKAN SEMUA SELF-TEST"
            isAllCaps = false
            setOnClickListener {
                val results = runTests(activity)
                val passed = results.count { it.passed }
                summary.text = "HASIL: " + passed + "/" + results.size + " LULUS • " +
                    if (passed == results.size) "PASS" else "PERLU PERBAIKAN"
                output.text = results.joinToString("\n\n") {
                    (if (it.passed) "PASS" else "FAIL") + " • " + it.name + "\n" + it.detail
                }
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        root.addView(summary)
        root.addView(output, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })
    }

    private fun runTests(a: Activity): List<Result> {
        val out = mutableListOf<Result>()
        fun test(name: String, block: () -> String) {
            try { out.add(Result(name, true, block())) }
            catch (e: Exception) { out.add(Result(name, false, e.message ?: e.javaClass.simpleName)) }
        }
        test("Identitas aplikasi") {
            val info = a.packageManager.getPackageInfo(a.packageName, 0)
            "package=" + a.packageName + ", version=" + info.versionName
        }
        test("Akses penyimpanan privat") {
            val dir = File(a.filesDir, "self-test")
            if (!dir.exists() && !dir.mkdirs()) error("Tidak dapat membuat direktori tes")
            val file = File(dir, "runtime-check.txt")
            file.writeText("AST-OTG-SELF-TEST")
            if (file.readText() != "AST-OTG-SELF-TEST") error("Verifikasi file gagal")
            if (!file.delete()) error("File tes tidak dapat dihapus")
            "Tulis, baca, verifikasi, dan hapus file berhasil."
        }
        test("JSON encode/decode") {
            val encoded = JSONObject().put("check", "ast-runtime").toString()
            if (JSONObject(encoded).getString("check") != "ast-runtime") error("JSON round-trip gagal")
            "Serialisasi dan parsing JSON berhasil."
        }
        test("USB host service") {
            val manager = a.getSystemService(Context.USB_SERVICE) as? UsbManager ?: error("UsbManager tidak tersedia")
            "USB service tersedia; perangkat terdeteksi=" + manager.deviceList.size
        }
        test("Fitur USB host") {
            if (!a.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)) error("Fitur USB host tidak tersedia pada perangkat ini")
            "Android host melaporkan dukungan USB host."
        }
        test("Izin aplikasi") {
            val internet = a.checkSelfPermission(android.Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED
            val audio = a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            "INTERNET=" + internet + "; RECORD_AUDIO=" + audio
        }
        test("Informasi runtime Android") {
            "Android " + Build.VERSION.RELEASE + ", API " + Build.VERSION.SDK_INT + ", device=" + Build.DEVICE
        }
        return out
    }
}
