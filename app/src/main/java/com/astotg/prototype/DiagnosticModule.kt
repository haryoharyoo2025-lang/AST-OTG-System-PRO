package com.astotg.prototype

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.BatteryManager
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.app.AlertDialog
import android.content.pm.PackageInfo

object DiagnosticModule {
    private const val REQ_AUDIO = 7201
    private var host: Activity? = null
    private var status: TextView? = null

    fun addTo(root: LinearLayout, activity: Activity) {
        host = activity
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.rgb(23, 33, 51))
        }
        fun label(s: String) = TextView(activity).apply {
            text = s; textSize = 12f; setTextColor(Color.rgb(190, 203, 220))
            setPadding(0, 6, 0, 6)
        }
        fun button(s: String, fn: () -> Unit) = Button(activity).apply {
            text = s; textSize = 12f; isAllCaps = false
            setOnClickListener { fn() }
        }
        card.addView(label("MODE UTAMA • PENCARIAN KOMPONEN RUSAK / SHORT MOTHERBOARD"))
        card.addView(label("Catat hasil ukur teknisi. AST tidak membaca jalur motherboard melalui OTG; hasil harus berasal dari multimeter atau bench power supply."))
        val shortCard = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(34, 46, 66))
        }
        fun field(hintText: String) = EditText(activity).apply {
            hint = hintText
            textSize = 12f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setSingleLine(true)
            setPadding(10, 4, 10, 4)
            setBackgroundColor(Color.rgb(48, 61, 82))
        }
        shortCard.addView(label("LEMBAR PENGUKURAN BOARD"))
        val rail = field("Jalur diuji (VBAT / VBUS / VPH / 1V8 / lainnya)")
        val resistance = field("Resistansi ke ground (Ohm), baterai dilepas")
        val diode = field("Diode mode ke ground (nilai & polaritas)")
        val current = field("Arus bench PSU (mA) dan tegangan set")
        val heat = field("Komponen / area yang cepat panas")
        val symptom = field("Gejala: mati total / restart / tidak mengisi / lainnya")
        listOf(rail, resistance, diode, current, heat, symptom).forEach {
            shortCard.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 7 })
        }
        shortCard.addView(button("ANALISIS CATATAN PENGUKURAN") {
            val r = resistance.text.toString().trim()
            val d = diode.text.toString().trim()
            val i = current.text.toString().trim()
            val h = heat.text.toString().trim()
            val summary = "Jalur: ${rail.text}\nResistansi: ${if (r.isBlank()) "belum diukur" else r}\nDiode mode: ${if (d.isBlank()) "belum diukur" else d}\nArus PSU: ${if (i.isBlank()) "belum diukur" else i}\nArea panas: ${if (h.isBlank()) "belum diketahui" else h}\nGejala: ${symptom.text}\n\nTINDAK LANJUT: bandingkan resistansi dan diode mode dengan board normal model yang sama serta skema board. Nilai rendah saja tidak otomatis berarti short; beberapa jalur memang ber-resistansi rendah. Jika ada komponen panas, isolasi dan telusuri jalur terkait sebelum menyimpulkan IC rusak."
            setResult(summary)
            AlertDialog.Builder(activity).setTitle("Catatan diagnosis board").setMessage(summary).setPositiveButton("TUTUP", null).show()
        })
        card.addView(shortCard)
        card.addView(button("URUTAN PENCARIAN SHORT / KONSLET") { shortCircuitGuide(activity) })
        addComponentGallery(card, activity)
        card.addView(label("PEMERIKSAAN KOMPONEN • jalankan pada HP yang sedang diuji"))
        card.addView(label("Tes ini mengumpulkan hasil pemeriksaan dasar. Status 'perlu dicek' bukan bukti komponen pasti rusak."))
        status = label("HASIL: belum ada tes dijalankan")
        card.addView(status)
        card.addView(button("INFO PERANGKAT, BATERAI & SENSOR") { showDeviceInfo(activity) })
        card.addView(button("TES LAYAR & SENTUH") { screenTest(activity) })
        card.addView(button("TES KAMERA DEPAN / BELAKANG") { cameraTest(activity) })
        card.addView(button("TES MIKROFON") { microphoneTest(activity) })
        card.addView(button("TES SPEAKER") { speakerTest(activity) })
        card.addView(button("PANDUAN TOMBOL, PORT & MESIN / MOTHERBOARD") { boardGuide(activity) })
        root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 18 })
    }


    private fun addComponentGallery(parent: LinearLayout, a: Activity) {
        val heading = TextView(a).apply {
            text = "GALERI VISUAL KOMPONEN & KERUSAKAN"
            textSize = 16f; setTextColor(Color.WHITE); setPadding(0, 18, 0, 8)
        }
        parent.addView(heading)
        val intro = TextView(a).apply {
            text = "Contoh foto referensi untuk membandingkan kondisi fisik. Foto contoh tidak memastikan kerusakan pada board yang sedang diperiksa."
            textSize = 12f; setTextColor(Color.LTGRAY); setPadding(0, 0, 0, 8)
        }
        parent.addView(intro)

        data class PhotoGuide(val title: String, val detail: String, val url: String, val credit: String)
        val guides = listOf(
            PhotoGuide(
                "Kapasitor menggembung / bocor",
                "Perhatikan bagian atas yang menonjol, retak, atau ada residu. Periksa juga ESR dan hubungan ke ground; bentuk fisik saja bukan satu-satunya tes.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Defekte_Kondensatoren.jpg?width=900",
                "Foto: Wikimedia Commons • Defekte Kondensatoren • CC BY-SA 2.0 DE / GFDL / FAL"
            ),
            PhotoGuide(
                "Kapasitor pecah akibat panas",
                "Retak atau pecah dapat menandakan tekanan/panas berlebih. Cari penyebab pada jalur dan komponen terkait sebelum mengganti.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Blown_up_electrolytic_capacitor_20240830_201524.jpg?width=900",
                "Foto: IMG 4512 / Wikimedia Commons • CC0 1.0"
            ),
            PhotoGuide(
                "Motherboard dengan kapasitor rusak",
                "Contoh beberapa kapasitor yang menggembung atau mengeluarkan residu. Pada ponsel, bentuk komponen berbeda dan perlu pembesaran mikroskop.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Motherboard_defective_capacitors.jpg?width=900",
                "Foto: Gms / Wikimedia Commons • CC BY-SA 3.0"
            )
        )

        for (guide in guides) {
            val item = LinearLayout(a).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(10, 10, 10, 10)
                setBackgroundColor(Color.rgb(34, 46, 66))
            }
            val title = TextView(a).apply {
                text = guide.title; textSize = 14f; setTextColor(Color.WHITE)
            }
            val photo = ImageView(a).apply {
                setBackgroundColor(Color.rgb(18, 25, 38))
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = guide.title
                adjustViewBounds = true
                minimumHeight = (170 * a.resources.displayMetrics.density).toInt()
            }
            val description = TextView(a).apply {
                text = guide.detail; textSize = 12f; setTextColor(Color.LTGRAY)
                setPadding(0, 7, 0, 5)
            }
            val credit = TextView(a).apply {
                text = guide.credit + " • Gambar dimuat dari Wikimedia Commons (perlu internet)."
                textSize = 10f; setTextColor(Color.rgb(150, 170, 195))
            }
            item.addView(title)
            item.addView(photo, LinearLayout.LayoutParams(-1, (190 * a.resources.displayMetrics.density).toInt()).apply { topMargin = 8 })
            item.addView(description)
            item.addView(credit)
            parent.addView(item, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 8 })

            Thread {
                try {
                    val connection = java.net.URL(guide.url).openConnection()
                    connection.connectTimeout = 10000
                    connection.readTimeout = 15000
                    connection.setRequestProperty("User-Agent", "AST-OTG-System-PRO/1.0")
                    connection.connect()
                    val bitmap = connection.getInputStream().use { android.graphics.BitmapFactory.decodeStream(it) }
                    if (bitmap != null) a.runOnUiThread { photo.setImageBitmap(bitmap) }
                } catch (_: Exception) {
                    a.runOnUiThread {
                        photo.setImageDrawable(null)
                        photo.setBackgroundColor(Color.rgb(65, 45, 45))
                        photo.contentDescription = "Foto gagal dimuat. Periksa koneksi internet."
                    }
                }
            }.start()
        }
    }

    private fun shortCircuitGuide(a: Activity) {
        val msg = "PANDUAN PEMERIKSAAN SHORT / KONSLET\\n\\n" +
            "1. Matikan perangkat dan lepaskan baterai atau sumber daya jika memungkinkan. Jangan mengukur resistansi pada rangkaian yang masih bertegangan.\\n\\n" +
            "2. Periksa visual: korosi, bekas cairan, komponen retak, solder menjembatani pin, dan konektor rusak.\\n\\n" +
            "3. Dengan multimeter, ukur resistansi ke ground pada jalur yang dicurigai. Catat polaritas dan kondisi board. Bandingkan dengan board normal model yang sama atau skema yang valid.\\n\\n" +
            "4. Gunakan diode mode untuk membandingkan pembacaan jalur. Nilai rendah tidak otomatis berarti short; beberapa jalur memang berimpedansi rendah.\\n\\n" +
            "5. Bench power supply hanya boleh digunakan teknisi berpengalaman dengan tegangan, batas arus, dan polaritas sesuai spesifikasi model. Jangan menyuntik tegangan sembarang ke jalur.\\n\\n" +
            "6. Jika ditemukan titik panas, hentikan pengujian dan telusuri jalur serta komponen terkait sebelum menyimpulkan IC rusak.\\n\\n" +
            "Catatan: AST hanya menyediakan panduan dan lembar pencatatan. Aplikasi tidak dapat mendeteksi short motherboard secara langsung melalui OTG."
        AlertDialog.Builder(a).setTitle("Urutan pencarian short").setMessage(msg)
            .setPositiveButton("TUTUP", null).show()
        setResult("Panduan pencarian short dibuka. Lakukan pengukuran sesuai prosedur teknisi.")
    }

    private fun setResult(s: String) { status?.text = "HASIL TES TERAKHIR:\n$s" }

    private fun showDeviceInfo(a: Activity) {
        val bm = a.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val intent = a.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = (intent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10.0
        val voltage = intent?.getIntExtra(android.os.BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val sm = a.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensors = sm.getSensorList(Sensor.TYPE_ALL).joinToString("\n") { "• ${it.name}" }.ifBlank { "Tidak ada sensor yang terdaftar" }
        val info = "Model: ${Build.MANUFACTURER} ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nBaterai: ${if (level >= 0) "$level%" else "tidak tersedia"}\nSuhu baterai: ${if (temp >= 0) "$temp °C" else "tidak tersedia"}\nTegangan: ${if (voltage >= 0) "$voltage mV" else "tidak tersedia"}\n\nSensor terdeteksi:\n$sensors"
        setResult("Info perangkat dan sensor berhasil dibaca. Suhu/tegangan adalah pembacaan sistem, bukan diagnosis baterai.")
        AlertDialog.Builder(a).setTitle("Data perangkat").setMessage(info).setPositiveButton("TUTUP", null).show()
    }

    private fun screenTest(a: Activity) {
        val layout = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK); setPadding(20, 30, 20, 30)
        }
        val title = TextView(a).apply {
            text = "TES LAYAR & SENTUH\n\nSentuh beberapa titik layar. Perhatikan garis, bercak, flicker, dead pixel, dan area yang tidak merespons."
            textSize = 18f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
        }
        val points = TextView(a).apply { text = "Titik sentuh: 0"; textSize = 24f; setTextColor(Color.GREEN); gravity = Gravity.CENTER }
        layout.addView(title, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(points)
        layout.addView(Button(a).apply { text = "SELESAI TES"; setOnClickListener {
            setResult("Tes layar dilakukan manual. Jika ada area tidak merespons/artefak visual, curigai panel, digitizer, konektor fleksibel, atau jalur display; perlu pemeriksaan lanjutan.")
            title.text = "TES SELESAI. Tutup jendela ini untuk kembali ke menu AST."
        } })
        var taps = 0
        layout.setOnTouchListener { _, e ->
            if (e.action == android.view.MotionEvent.ACTION_DOWN) { taps++; points.text = "Titik sentuh: $taps"; true } else true
        }
        val dialog = AlertDialog.Builder(a).setView(layout).create()
        dialog.show()
        dialog.window?.setLayout(-1, -1)
        dialog.setOnDismissListener { setResult("Tes layar ditutup. Konfirmasi visual dan sentuhan secara manual.") }
    }

    private fun cameraTest(a: Activity) {
        try {
            a.startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
            setResult("Aplikasi kamera dibuka. Uji kamera depan dan belakang, fokus, flash, preview, serta hasil foto. Kegagalan membuka kamera dapat disebabkan izin atau aplikasi lain yang sedang memakai kamera.")
        } catch (e: Exception) { setResult("Kamera tidak dapat dibuka: ${e.message}. Periksa izin kamera dan aplikasi kamera bawaan.") }
    }

    private fun microphoneTest(a: Activity) {
        if (Build.VERSION.SDK_INT >= 23 && a.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            a.requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_AUDIO)
            setResult("Izin mikrofon diminta. Tekan TES MIKROFON kembali setelah izin diberikan.")
            return
        }
        Thread {
            var recorder: AudioRecord? = null
            try {
                val min = AudioRecord.getMinBufferSize(44100, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                if (min <= 0) throw IllegalStateException("Audio input tidak tersedia")
                recorder = AudioRecord(MediaRecorder.AudioSource.MIC, 44100, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, min * 2)
                recorder.startRecording()
                val buffer = ShortArray(min)
                var peak = 0
                val until = System.currentTimeMillis() + 2500
                while (System.currentTimeMillis() < until) {
                    val n = recorder.read(buffer, 0, buffer.size)
                    for (i in 0 until n) peak = maxOf(peak, kotlin.math.abs(buffer[i].toInt()))
                }
                recorder.stop()
                val result = if (peak > 300) "Ada sinyal suara terukur (puncak $peak). Mikrofon merespons, tetapi kualitas rekaman tetap perlu didengar." else "Sinyal sangat rendah/tidak terdeteksi. Periksa izin, lubang mikrofon, sumber audio, lalu bandingkan mikrofon lain."
                a.runOnUiThread { setResult(result) }
            } catch (e: Exception) { a.runOnUiThread { setResult("Tes mikrofon gagal: ${e.message}") } }
            finally { try { recorder?.release() } catch (_: Exception) {} }
        }.start()
        setResult("Merekam level input selama 2,5 detik. Bicara dekat mikrofon...")
    }

    private fun speakerTest(a: Activity) {
        try {
            val tone = android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 80)
            tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 1200)
            android.os.Handler(a.mainLooper).postDelayed({ tone.release() }, 1400)
            setResult("Nada uji diputar. Pastikan suara terdengar jelas dari speaker. Jika tidak, cek volume, mode senyap, lubang speaker, dan bandingkan headset.")
        } catch (e: Exception) { setResult("Nada uji gagal: ${e.message}") }
    }

    private fun boardGuide(a: Activity) {
        val msg = "TOMBOL: uji power dan volume satu per satu; cek tombol macet/flex.\n\nPORT USB: cek pin bengkok/korosi, kestabilan koneksi, pengisian dan transfer data dengan kabel yang diketahui baik.\n\nMESIN / MOTHERBOARD: cek korosi/cairan, bekas panas, konektor lepas, dan short. Untuk memastikan jalur/IC diperlukan multimeter, bench power supply, pengukuran arus/tegangan dan skema board.\n\nHP MATI TOTAL: aplikasi tidak dapat membaca sensor/komponen saat perangkat tidak boot atau tidak memberi daya. Jangan simpulkan IC rusak hanya dari tidak terdeteksi USB."
        AlertDialog.Builder(a).setTitle("Panduan pemeriksaan teknisi").setMessage(msg).setPositiveButton("MENGERTI", null).show()
        setResult("Panduan pemeriksaan fisik dibuka. Kerusakan motherboard memerlukan pengukuran perangkat keras.")
    }
}
