package com.astotg.prototype

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.*

/** Guided component isolation. Measurements must be supplied by the technician. */
object ComponentFaultModule {
    private data class Fault(val symptom: String, val suspects: String, val steps: String, val warning: String)
    private val cases = listOf(
        Fault("Mati total / tidak merespons", "Baterai/konektor, port charging, tombol power/flex, jalur input, IC charging/PMIC, short rail utama.",
            "Periksa fisik dan korosi; ukur tegangan baterai; dengan board tanpa daya ukur resistansi rail ke ground; bandingkan board normal; catat arus saat power-on dengan bench PSU sesuai spesifikasi.",
            "Jangan menyuntik tegangan sembarang. Hentikan bila baterai menggembung, bocor, atau panas."),
        Fault("Tidak mengisi / putus-putus", "Kabel/adaptor, port USB, sub-board charging, flex, jalur VBUS/GND, proteksi input, IC charging, baterai.",
            "Uji kabel/adaptor baik; inspeksi pin; ukur VBUS dengan USB meter; cek kontinuitas saat board tanpa daya; uji sub-board pembanding; bandingkan arus pengisian dengan spesifikasi.",
            "USB meter tidak memastikan IC charging sehat. Jangan menjembatani pin port."),
        Fault("Bootloop / restart", "Baterai drop, tombol power macet, storage, jalur daya, PMIC, korosi, firmware.",
            "Periksa tombol dan baterai; catat kondisi restart; amati suhu dan arus; lakukan safe mode/recovery resmi sebelum reset; telusuri rail daya bila ada indikasi short.",
            "Jangan flash/reset sebelum persetujuan pemilik dan backup data."),
        Fault("Layar gelap / gambar rusak", "Panel LCD/OLED, flex display, konektor, backlight khusus LCD, jalur display.",
            "Pastikan perangkat menyala; inspeksi konektor/flex; uji layar pembanding kompatibel; periksa jalur sesuai skema model.",
            "Layar gelap tidak otomatis berarti motherboard rusak. OLED tidak memakai backlight LCD."),
        Fault("Kamera hitam / blur", "Modul kamera, lensa, flex/konektor, suplai kamera, izin/aplikasi.",
            "Uji kamera depan-belakang; inspeksi lensa dan konektor; uji modul pembanding; cek suplai dan jalur berdasarkan skema.",
            "Gagal membuka kamera bisa disebabkan izin atau software."),
        Fault("Mikrofon tidak merekam", "Lubang/mesh, sub-board, flex, mikrofon, jalur audio/codec, izin/routing.",
            "Rekam melalui aplikasi berbeda; uji mikrofon utama/sekunder sesuai model; periksa lubang dan konektor; uji sub-board pembanding; telusuri jalur audio.",
            "Level input bukan bukti kualitas audio atau semua mikrofon berfungsi."),
        Fault("Speaker tidak bersuara", "Speaker, mesh, kontak, flex, amplifier audio, jalur audio, routing.",
            "Uji nada/media/panggilan; cek volume dan Bluetooth; inspeksi mesh/kontak; uji speaker pembanding; periksa amplifier bila speaker normal.",
            "Jangan menusuk mesh dengan benda tajam."),
        Fault("Panas / dugaan short", "Kapasitor, komponen input, IC daya, korosi, jalur terjepit, beban abnormal.",
            "Putuskan daya; inspeksi dengan pembesaran; ukur resistansi dan diode mode; bandingkan board normal; gunakan thermal camera/bench PSU sesuai skema dan limit arus.",
            "Komponen hangat tidak otomatis rusak. Injeksi tegangan tanpa skema berisiko merusak board.")
    )

    fun addTo(root: LinearLayout, activity: Activity) {
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14))
            setBackgroundColor(Color.rgb(23, 33, 51))
        }
        fun label(s: String, size: Float = 12f) = TextView(activity).apply {
            text = s; textSize = size; setTextColor(Color.rgb(190, 203, 220))
            setPadding(0, dp(activity, 5), 0, dp(activity, 5))
        }
        card.addView(label("PUSAT ISOLASI KERUSAKAN • PILIH GEJALA", 15f).apply {
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        })
        card.addView(label("Menampilkan kandidat komponen dan urutan tes. Kesimpulan wajib divalidasi melalui pemeriksaan fisik dan alat ukur."))
        val picker = Spinner(activity)
        picker.adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, cases.map { it.symptom })
        card.addView(picker, LinearLayout.LayoutParams(-1, dp(activity, 48)))
        val detail = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(activity, 10), dp(activity, 10), dp(activity, 10), dp(activity, 10))
            setBackgroundColor(Color.rgb(34, 46, 66))
        }
        fun render(index: Int) {
            detail.removeAllViews()
            val f = cases[index]
            detail.addView(label("KANDIDAT KOMPONEN", 13f).apply { setTextColor(Color.rgb(49,190,164)); typeface = Typeface.DEFAULT_BOLD })
            detail.addView(label(f.suspects))
            detail.addView(label("URUTAN PEMERIKSAAN", 13f).apply { setTextColor(Color.rgb(49,190,164)); typeface = Typeface.DEFAULT_BOLD })
            detail.addView(label(f.steps))
            detail.addView(label("PERHATIAN", 13f).apply { setTextColor(Color.rgb(255,190,90)); typeface = Typeface.DEFAULT_BOLD })
            detail.addView(label(f.warning))
        }
        picker.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) { render(position) }
        }
        card.addView(detail, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(activity, 8) })
        render(0)
        card.addView(label("LEMBAR HASIL PENGUKURAN", 14f).apply {
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(activity, 14), 0, dp(activity, 5))
        })
        val rail = field(activity, "Rail / titik ukur (VBAT, VBUS, 1V8, dll.)")
        val ohm = field(activity, "Resistansi ke ground (Ω), board tanpa daya")
        val diode = field(activity, "Diode mode (angka dan polaritas)")
        val volt = field(activity, "Tegangan terukur (V) dan kondisi ukur")
        val amp = field(activity, "Arus bench PSU (mA) dan tegangan set")
        val heat = field(activity, "Komponen / area panas")
        val notes = field(activity, "Catatan dan tindakan berikutnya")
        listOf(rail, ohm, diode, volt, amp, heat, notes).forEach {
            card.addView(it, LinearLayout.LayoutParams(-1, dp(activity, 46)).apply { topMargin = dp(activity, 6) })
        }
        card.addView(Button(activity).apply {
            text = "BUAT RINGKASAN DIAGNOSIS"; isAllCaps = false
            setOnClickListener {
                val f = cases[picker.selectedItemPosition]
                val summary = "GEJALA: ${f.symptom}\nKANDIDAT: ${f.suspects}\n\nRAIL: ${rail.text}\nRESISTANSI: ${ohm.text}\nDIODE MODE: ${diode.text}\nTEGANGAN: ${volt.text}\nARUS PSU: ${amp.text}\nTITIK PANAS: ${heat.text}\nCATATAN: ${notes.text}\n\nSTATUS: kandidat, bukan konfirmasi komponen rusak. Validasi dengan skema dan board pembanding."
                AlertDialog.Builder(activity).setTitle("Ringkasan pemeriksaan").setMessage(summary)
                    .setPositiveButton("TUTUP", null)
                    .setNeutralButton("BAGIKAN") { _, _ ->
                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, summary) }
                        activity.startActivity(Intent.createChooser(send, "Bagikan hasil diagnosis"))
                    }.show()
            }
        }, LinearLayout.LayoutParams(-1, dp(activity, 48)).apply { topMargin = dp(activity, 10) })
        root.addView(card, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(activity, 10) })
    }

    private fun field(a: Activity, hint: String) = EditText(a).apply {
        this.hint = hint; textSize = 12f; setSingleLine(true)
        setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
        setPadding(dp(a, 9), 0, dp(a, 9), 0); setBackgroundColor(Color.rgb(48, 61, 82))
    }
    private fun dp(a: Activity, n: Int) = (n * a.resources.displayMetrics.density).toInt()
}
