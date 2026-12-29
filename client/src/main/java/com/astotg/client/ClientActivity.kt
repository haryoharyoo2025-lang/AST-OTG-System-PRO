package com.astotg.client

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClientActivity : Activity() {
    private val ink = Color.rgb(20, 30, 48)
    private val teal = Color.rgb(32, 160, 140)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(ink)
        }
        root.addView(TextView(this).apply {
            text = "AST CLIENT"
            textSize = 28f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Aplikasi pendamping pemeriksaan perangkat"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 12, 0, 24)
        })
        root.addView(button("BUAT LAPORAN DIAGNOSTIK") { shareDiagnosticReport() })
        root.addView(TextView(this).apply {
            text = "Laporan hanya berisi informasi dasar yang Anda setujui untuk dibagikan. AST Client tidak membuka foto, pesan, kontak, kata sandi, atau data pribadi."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 18, 0, 22)
        })
        root.addView(button("BUKA PENGATURAN APLIKASI") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
        root.addView(button("HAPUS AST CLIENT") { requestSelfUninstall() })
        root.addView(TextView(this).apply {
            text = "Penghapusan memerlukan konfirmasi pada layar ini. Teknisi tidak dapat menghapus aplikasi tanpa persetujuan pemilik."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 18, 0, 0)
        })
        setContentView(root)
    }

    private fun button(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(teal)
        setOnClickListener { action() }
        val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 56)
        p.topMargin = 8
        layoutParams = p
    }

    private fun shareDiagnosticReport() {
        val report = """
            AST CLIENT - LAPORAN DIAGNOSTIK DASAR
            Waktu: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}
            Merek: ${android.os.Build.MANUFACTURER}
            Model: ${android.os.Build.MODEL}
            Android: ${android.os.Build.VERSION.RELEASE}
            SDK: ${android.os.Build.VERSION.SDK_INT}
            Catatan: Informasi perangkat dasar; bukan hasil pemeriksaan hardware menyeluruh.
        """.trimIndent()
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Laporan AST Client")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        startActivity(Intent.createChooser(send, "Bagikan laporan kepada teknisi"))
    }

    private fun requestSelfUninstall() {
        try {
            val deleteIntent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))
            startActivity(deleteIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Silakan hapus AST Client melalui Pengaturan Aplikasi.", Toast.LENGTH_LONG).show()
        }
    }
}
