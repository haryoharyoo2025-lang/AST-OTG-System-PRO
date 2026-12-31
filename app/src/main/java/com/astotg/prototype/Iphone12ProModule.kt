package com.astotg.prototype

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Offline helper for documenting an iPhone 12 Pro Activation Lock case.
 * It does not communicate with Apple servers or unlock the device.
 */
object Iphone12ProModule {
    private val background = Color.rgb(23, 33, 51)
    private val accent = Color.rgb(49, 190, 164)
    private val muted = Color.rgb(165, 180, 200)

    fun addTo(root: LinearLayout, activity: Activity) {
        root.addView(section(activity, "IPHONE 12 PRO • CASE WORKBENCH"))
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 16), dp(activity, 15), dp(activity, 16), dp(activity, 15))
            setBackgroundColor(this@Iphone12ProModule.background)
        }
        card.addView(TextView(activity).apply {
            text = "Pemeriksaan Activation Lock — tanpa OTG"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        card.addView(label(activity,
            "Modul ini dapat dipakai sebelum adapter OTG datang. Catat kondisi dan bukti yang tersedia. Tidak ada bypass, penghapusan akun, atau komunikasi diagnostik langsung dengan iPhone."
        ))

        val checks = listOf(
            "Dus iPhone 12 Pro tersedia",
            "Stiker IMEI dan Serial Number pada dus terbaca",
            "Identitas dus sudah dicocokkan dengan perangkat (jika memungkinkan)",
            "Layar menampilkan Activation Lock / meminta Apple Account lama",
            "Penjual tidak dapat dihubungi",
            "Bukti transaksi / invoice pembelian tersedia"
        )
        val boxes = checks.map { text ->
            CheckBox(activity).apply {
                this.text = text
                textSize = 13f
                setTextColor(muted)
                buttonTintList = android.content.res.ColorStateList.valueOf(accent)
                setPadding(0, dp(activity, 5), 0, dp(activity, 5))
            }.also { card.addView(it) }
        }

        card.addView(button(activity, "BUAT RINGKASAN PEMERIKSAAN") {
            val completed = boxes.indices.filter { boxes[it].isChecked }.map { checks[it] }
            val missing = boxes.indices.filterNot { boxes[it].isChecked }.map { checks[it] }
            val summary = buildString {
                appendLine("KASUS: iPhone 12 Pro — Activation Lock")
                appendLine()
                appendLine("SUDAH DIKONFIRMASI:")
                if (completed.isEmpty()) appendLine("- Belum ada") else completed.forEach { appendLine("- $it") }
                appendLine()
                appendLine("BELUM DIKONFIRMASI:")
                if (missing.isEmpty()) appendLine("- Tidak ada") else missing.forEach { appendLine("- $it") }
                appendLine()
                append("TINDAKAN: cari salinan transaksi dari marketplace/bank atau dokumen pembelian dari toko asal. Dus dan label identitas membantu pencocokan, tetapi bukan pengganti bukti pembelian. Ajukan pertanyaan ke Apple Support; persetujuan tidak dijamin.")
            }
            AlertDialog.Builder(activity)
                .setTitle("Ringkasan kasus iPhone 12 Pro")
                .setMessage(summary)
                .setPositiveButton("TUTUP", null)
                .setNeutralButton("BAGIKAN") { _, _ ->
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Laporan pemeriksaan iPhone 12 Pro")
                        putExtra(Intent.EXTRA_TEXT, summary)
                    }
                    activity.startActivity(Intent.createChooser(send, "Bagikan ringkasan kasus"))
                }
                .show()
        })

        card.addView(button(activity, "PANDUAN RECOVERY MODE IPHONE 12 PRO") {
            AlertDialog.Builder(activity)
                .setTitle("Recovery Mode — iPhone 12 Pro")
                .setMessage(
                    "Recovery Mode memerlukan kabel data dan Mac/PC.\n\n" +
                    "1. Sambungkan iPhone ke Mac (Finder) atau PC Windows (Apple Devices).\n" +
                    "2. Tekan cepat Volume Atas, lalu tekan cepat Volume Bawah.\n" +
                    "3. Tahan tombol Samping sampai layar kabel/komputer muncul.\n" +
                    "4. Di komputer, pilih Update bila sesuai. Restore menghapus data.\n\n" +
                    "PENTING: Recovery/Restore tidak menghapus Activation Lock. Setelah restore, iPhone tetap meminta akun pemilik sebelumnya."
                )
                .setPositiveButton("MENGERTI", null)
                .setNeutralButton("BUKA PANDUAN APPLE") { _, _ ->
                    open(activity, "https://support.apple.com/en-us/118106")
                }
                .show()
        })
        card.addView(button(activity, "RESTORE PABRIK • HAPUS SELURUH DATA") {
            AlertDialog.Builder(activity)
                .setTitle("Konfirmasi penghapusan data")
                .setMessage(
                    "PERINGATAN: Restore pabrik akan menghapus data dan pengaturan pada iPhone. Pastikan pemilik perangkat menyetujui penghapusan dan data penting sudah dicadangkan.\\n\\n" +
                    "Proses restore resmi iPhone 12 Pro harus dilakukan melalui Mac (Finder) atau PC Windows (Apple Devices/iTunes) dengan kabel data. AST yang berjalan di Android tidak dapat menjalankan restore iPhone secara langsung.\\n\\n" +
                    "PENTING: Setelah data dihapus, Activation Lock tetap aktif bila Find My/iCloud masih terikat. iPhone dapat tetap meminta Apple Account pemilik sebelumnya. Restore bukan bypass kunci aktivasi."
                )
                .setNegativeButton("BATAL", null)
                .setPositiveButton("BUKA PANDUAN RESTORE RESMI") { _, _ ->
                    open(activity, "https://support.apple.com/en-us/118106")
                }
                .show()
        })
        card.addView(button(activity, "APPLE SUPPORT • ACTIVATION LOCK") {
            open(activity, "https://support.apple.com/en-us/108934")
        })
        card.addView(button(activity, "CEK NOMOR SERI DI APPLE") {
            open(activity, "https://checkcoverage.apple.com/")
        })
        card.addView(label(activity,
            "Catatan keselamatan: jangan unggah IMEI/Serial Number lengkap ke ruang publik. Pemeriksaan coverage hanya membantu mengenali perangkat dan bukan bukti kepemilikan. Jalur resmi penghapusan Activation Lock memerlukan bukti pembelian yang memenuhi syarat."
        ))
        root.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(activity, 10) })
    }

    private fun open(activity: Activity, url: String) {
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun section(activity: Activity, value: String) = android.widget.TextView(activity).apply {
        text = value
        textSize = 12f
        setTextColor(accent)
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = .08f
        setPadding(0, dp(activity, 26), 0, 0)
    }

    private fun label(activity: Activity, value: String) = android.widget.TextView(activity).apply {
        text = value
        textSize = 12f
        setTextColor(muted)
        setPadding(0, dp(activity, 10), 0, dp(activity, 8))
    }

    private fun button(activity: Activity, value: String, action: () -> Unit) =
        Button(activity).apply {
            text = value
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setBackgroundColor(accent)
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 46)
            ).apply { topMargin = dp(activity, 9) }
        }

    private fun dp(activity: Activity, value: Int): Int =
        (value * activity.resources.displayMetrics.density).toInt()
}
