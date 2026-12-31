package com.astotg.prototype

import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 18, 31)
    private val panel = Color.rgb(23, 33, 51)
    private val accent = Color.rgb(49, 190, 164)
    private val muted = Color.rgb(185, 198, 216)
    private lateinit var usb: UsbManager
    private lateinit var content: LinearLayout
    private lateinit var pageTitle: TextView
    private lateinit var usbReceiver: BroadcastReceiver
    private val usbPermission = "com.astotg.prototype.USB_PERMISSION"
    private val reportFile by lazy { File(File(getExternalFilesDir(null) ?: filesDir, "AST-OTG-Data").apply { mkdirs() }, "diagnosis.json") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        usb = getSystemService(USB_SERVICE) as UsbManager
        window.statusBarColor = bg
        window.navigationBarColor = bg
        usbReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == usbPermission) {
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    toast(if (granted) "Izin USB target diberikan." else "Izin USB target ditolak.")
                    showUsb()
                } else if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) { toast("HP target tersambung melalui OTG."); showUsb() }
                else if (intent.action == UsbManager.ACTION_USB_DEVICE_DETACHED) { toast("HP target dilepas."); showUsb() }
            }
        }
        val filter = IntentFilter().apply { addAction(usbPermission); addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED); addAction(UsbManager.ACTION_USB_DEVICE_DETACHED) }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED) else registerReceiver(usbReceiver, filter)
        showHome()
    }

    private fun base(title: String) {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(26)) }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        val back = Button(this).apply { text = "‹ MENU"; isAllCaps = false; setTextColor(Color.WHITE); setBackgroundColor(panel); setOnClickListener { showHome() } }
        top.addView(back, LinearLayout.LayoutParams(dp(88), dp(42)))
        pageTitle = TextView(this).apply { text = title; textSize = 19f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; setPadding(dp(12), 0, 0, 0) }
        top.addView(pageTitle, LinearLayout.LayoutParams(0, -2, 1f))
        outer.addView(top)
        outer.addView(TextView(this).apply { text = "AST OTG SYSTEM PRO • MODE TEKNISI"; textSize = 10f; setTextColor(accent); setPadding(0, dp(10), 0, dp(12)) })
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(content)
        scroll.addView(outer)
        setContentView(scroll)
    }

    private fun showHome() {
        base("AST TECHNICIAN PRO • MENU UTAMA")
        content.addView(card().apply {
            addView(TextView(this@MainActivity).apply {
                text = "PUSAT DIAGNOSTIK TEKNISI"
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
            })
            addView(label("Pilih modul pemeriksaan. Setiap modul menjelaskan sumber data dan batas kemampuan agar hasil tidak diklaim sebagai kerusakan tanpa pengujian nyata."))
        }, margin(8))
        menu("Deteksi perangkat USB / OTG", "Lihat perangkat USB yang terhubung dan status izin akses.", "usb") { showUsb() }
        menu("Remote diagnostic Android target", "Periksa kesiapan ADB target melalui OTG dan status interface USB.", "phone") { showRemoteAccess() }
        menu("Informasi HP teknisi", "Baca model Android, baterai, suhu, tegangan, dan sensor HP ini.", "phone") { showDeviceInfo() }
        menu("Tes diagnostik perangkat", "Jalankan tes yang tersedia pada HP Android yang menjalankan aplikasi.", "diag") { showDiagnostics() }
        menu("Analisis kerusakan komponen", "Pilih gejala dan catat hasil ukur board untuk analisis kandidat kerusakan.", "short") { showShortCircuit() }
        menu("Workbench iPhone 12 Pro", "Catatan kasus, recovery resmi, dan pemeriksaan Activation Lock.", "iphone") { showIphone() }
        menu("Recovery dan reset resmi", "Buka prosedur resmi Android dan Apple.", "recovery") { showRecovery() }
        menu("Laporan servis", "Buat dan simpan catatan pemeriksaan perangkat.", "log") { showReports() }
        menu("Pengujian aplikasi", "Jalankan self-test fungsi internal AST.", "diag") { showDeveloperTests() }
    }

    private fun showDeveloperTests() {
        base("Pengujian aplikasi")
        DeveloperTestModule.addTo(content, this)
    }

    private fun menu(title: String, desc: String, icon: String, action: () -> Unit) {
        val item = card()
        item.orientation = LinearLayout.HORIZONTAL
        val symbol = when(icon) { "usb" -> "USB"; "phone" -> "HP"; "diag" -> "TES"; "short" -> "PCB"; "iphone" -> "iOS"; "recovery" -> "RST"; else -> "LOG" }
        item.addView(TextView(this).apply { text = symbol; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; gravity = android.view.Gravity.CENTER; setTextColor(accent); setBackgroundColor(Color.rgb(34,46,66)) },
            LinearLayout.LayoutParams(dp(54), dp(54)))
        val words = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(6), 0) }
        words.addView(TextView(this).apply { text = title; textSize = 13f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) })
        words.addView(label(desc))
        item.addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        item.setOnClickListener { action() }
        item.isClickable = true
        content.addView(item, margin(8))
    }

    private fun showUsb() {
        base("DATA HP TARGET • OTG")
        content.addView(label("PEMERIKSAAN KONEKSI USB. Daftar di bawah menunjukkan perangkat USB yang dikenali Android host. Ini belum membuktikan perangkat tersebut adalah HP target dan belum berarti data internalnya dapat dibaca. Untuk Android target diperlukan ADB yang diaktifkan serta otorisasi RSA pada target; iPhone tidak menyediakan akses diagnostik umum melalui USB dari aplikasi Android."))
        content.addView(action("PINDAI ULANG HP TARGET") { renderUsb() })
        renderUsb()
    }

    private fun renderUsb() {
        while (content.childCount > 2) content.removeViewAt(2)
        val devices = usb.deviceList.values.toList()
        content.addView(card().apply {
            addView(TextView(this@MainActivity).apply {
                text = if (devices.isEmpty()) "PERANGKAT USB BELUM TERDETEKSI" else "PERANGKAT USB TERDETEKSI"
                textSize = 15f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (devices.isEmpty()) Color.rgb(255, 190, 90) else accent)
            })
            addView(label(if (devices.isEmpty()) "Tidak ada perangkat USB yang terdeteksi. Periksa OTG, kabel data, daya HP target, dan apakah port USB target merespons." else "Jumlah perangkat USB: ${devices.size}. Identitas perangkat belum tentu identitas model HP target."))
        }, margin(8))
        devices.forEachIndexed { index, d ->
            content.addView(card().apply {
                addView(TextView(this@MainActivity).apply { text = "PERANGKAT USB ${index + 1}"; textSize = 14f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD })
                addView(detail("Nama USB", d.deviceName))
                addView(detail("Vendor ID", "0x%04X".format(d.vendorId)))
                addView(detail("Product ID", "0x%04X".format(d.productId)))
                addView(detail("Kelas perangkat", d.deviceClass.toString()))
                addView(detail("Subclass / Protocol", "${d.deviceSubclass} / ${d.deviceProtocol}"))
                addView(detail("Jumlah interface", d.interfaceCount.toString()))
                for (i in 0 until d.interfaceCount) {
                    val intf = d.getInterface(i)
                    addView(detail("Interface ${i + 1}", "Class ${intf.interfaceClass}, subclass ${intf.interfaceSubclass}, protocol ${intf.interfaceProtocol}, endpoint ${intf.endpointCount}"))
                    for (j in 0 until intf.endpointCount) {
                        val ep = intf.getEndpoint(j)
                        addView(detail("Endpoint ${i + 1}.${j + 1}", "Alamat ${ep.address}, arah ${if (ep.direction == 128) "IN" else "OUT"}, tipe ${ep.type}, max paket ${ep.maxPacketSize}"))
                    }
                }
                val permitted = usb.hasPermission(d)
                addView(detail("Izin akses USB", if (permitted) "DISETUJUI" else "BELUM DISETUJUI"))
                if (permitted) {
                    val identity = try { d.serialNumber ?: "Tidak disediakan perangkat" } catch (_: SecurityException) { "Tidak diizinkan oleh perangkat" }
                    addView(detail("Nomor seri USB", identity))
                }
                addView(label("BATAS PEMBACAAN: USB terdeteksi tidak otomatis membuka data internal HP. Model pemasaran, versi Android/iOS, baterai, log kerusakan, kamera, layar, dan sensor belum dapat dibaca tanpa protokol target yang sesuai (misalnya ADB yang diaktifkan dan diotorisasi, atau protokol diagnostik pabrikan)."))
                addView(action(if (permitted) "IZIN USB SUDAH AKTIF" else "IZINKAN AKSES USB") { requestUsb(d) })
            }, margin(8))
        }
        content.addView(label("HASIL DIAGNOSTIK KOMPONEN: Belum ada hasil uji komponen. Pemeriksaan layar, kamera, mikrofon, speaker, baterai, dan kerusakan jalur mesin memerlukan dukungan protokol/perangkat uji yang sesuai. Aplikasi tidak akan menandai komponen rusak hanya dari VID/PID."), margin(8))
    }

    private fun requestUsb(d: UsbDevice) {
        if (usb.hasPermission(d)) { toast("Izin sudah diberikan."); return }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val pi = PendingIntent.getBroadcast(this, d.deviceId, Intent(usbPermission).setPackage(packageName), flags)
        usb.requestPermission(d, pi)
    }

    private fun showRemoteAccess() {
        base("Remote diagnostic • HP target")
        RemoteAccessModule.addTo(content, this)
    }

    private fun showDeviceInfo() {
        base("Informasi perangkat")
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val b = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = (b?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1) / 10f
        val voltage = b?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val sm = getSystemService(SENSOR_SERVICE) as android.hardware.SensorManager
        val sensors = sm.getSensorList(android.hardware.Sensor.TYPE_ALL)
        content.addView(card().apply {
            addDetail("Produsen", Build.MANUFACTURER)
            addDetail("Model", Build.MODEL)
            addDetail("Nama perangkat", Build.DEVICE)
            addDetail("Android", Build.VERSION.RELEASE)
            addDetail("API", Build.VERSION.SDK_INT.toString())
            addDetail("Build", Build.DISPLAY)
            addDetail("Baterai", if (battery >= 0) "$battery%" else "Tidak tersedia")
            addDetail("Suhu baterai", if (temp >= 0) "$temp °C" else "Tidak tersedia")
            addDetail("Tegangan baterai", if (voltage >= 0) "$voltage mV" else "Tidak tersedia")
            addDetail("Sensor terdaftar", sensors.size.toString())
            sensors.forEach { addDetail("• ${it.name}", it.vendor) }
        })
        content.addView(label("Data di atas adalah ponsel teknisi yang menjalankan AST, bukan otomatis data ponsel target yang tersambung lewat OTG."))
    }

    private fun showDiagnostics() {
        base("Diagnosis komponen")
        DiagnosticModule.addTo(content, this)
    }

    private fun showShortCircuit() {
        base("Pencarian kerusakan komponen")
        ComponentFaultModule.addTo(content, this)
    }

    private fun showIphone() {
        base("Modul iPhone")
        Iphone12ProModule.addTo(content, this)
    }

    private fun showRecovery() {
        base("Recovery & reset resmi")
        content.addView(card().apply {
            addLink("Android Platform Tools (ADB / Fastboot)", "https://developer.android.com/tools/releases/platform-tools")
            addLink("Android Flash Tool", "https://flash.android.com/")
            addLink("Apple: update/restore iPhone", "https://support.apple.com/en-us/118106")
            addLink("Apple: Activation Lock", "https://support.apple.com/en-us/108934")
            addView(label("Restore dapat menghapus data. Reset tidak menghapus Activation Lock atau FRP. Gunakan prosedur resmi dan bukti kepemilikan yang sah."))
        })
    }

    private fun showReports() {
        base("Laporan servis")
        val technician = edit("Nama teknisi")
        val device = edit("Merek / model perangkat")
        val issue = edit("Keluhan / gejala")
        val actionTaken = edit("Pemeriksaan / tindakan")
        val notes = edit("Catatan tambahan")
        listOf(technician, device, issue, actionTaken, notes).forEach { content.addView(it, margin(6)) }
        content.addView(action("SIMPAN LAPORAN") {
            if (technician.text.isBlank() || device.text.isBlank() || issue.text.isBlank()) { toast("Isi nama teknisi, perangkat, dan keluhan."); return@action }
            try {
                val rows = readReports()
                rows.put(JSONObject().apply {
                    put("date", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()))
                    put("technician", technician.text.toString()); put("device", device.text.toString())
                    put("issue", issue.text.toString()); put("action", actionTaken.text.toString()); put("notes", notes.text.toString())
                })
                reportFile.writeText(rows.toString(2))
                issue.text.clear(); actionTaken.text.clear(); notes.text.clear()
                toast("Laporan tersimpan di penyimpanan aplikasi.")
                showReports()
            } catch (e: Exception) { toast("Gagal menyimpan: ${e.message}") }
        })
        val rows = readReports()
        content.addView(label("RIWAYAT • ${rows.length()} laporan tersimpan"))
        for (i in rows.length() - 1 downTo 0) {
            val row = rows.optJSONObject(i) ?: continue
            content.addView(card().apply {
                addView(TextView(this@MainActivity).apply { text = row.optString("device") + " • " + row.optString("date"); setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD })
                addView(label("Teknisi: " + row.optString("technician")))
                addView(label("Keluhan: " + row.optString("issue")))
                addView(label("Tindakan: " + row.optString("action")))
                addView(label("Catatan: " + row.optString("notes")))
            }, margin(6))
        }
        content.addView(action("BAGIKAN CADANGAN LAPORAN") {
            val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, rows.toString(2)) }
            startActivity(Intent.createChooser(send, "Bagikan laporan"))
        })
    }

    private fun readReports() = try { if (reportFile.exists()) JSONArray(reportFile.readText()) else JSONArray() } catch (_: Exception) { JSONArray() }

    private fun LinearLayout.addDetail(k: String, v: String) { addView(detail(k, v)) }
    private fun LinearLayout.addLink(name: String, url: String) { addView(action(name) { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }) }
    private fun card() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(13), dp(14), dp(13)); setBackgroundColor(panel) }
    private fun label(s: String) = TextView(this).apply { text = s; textSize = 12f; setTextColor(muted); setPadding(0, dp(5), 0, dp(5)) }
    private fun detail(k: String, v: String) = TextView(this).apply { text = "$k: $v"; textSize = 12f; setTextColor(muted); setPadding(0, dp(4), 0, dp(4)) }
    private fun action(s: String, fn: () -> Unit) = Button(this).apply { text = s; isAllCaps = false; textSize = 12f; setTextColor(Color.WHITE); setBackgroundColor(accent); setOnClickListener { fn() } }
    private fun edit(h: String) = EditText(this).apply { hint = h; setTextColor(Color.WHITE); setHintTextColor(muted); setSingleLine(false); setPadding(dp(10), dp(8), dp(10), dp(8)); setBackgroundColor(panel) }
    private fun margin(top: Int) = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(top) }
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()

    override fun onDestroy() { try { unregisterReceiver(usbReceiver) } catch (_: Exception) {}; super.onDestroy() }
}
