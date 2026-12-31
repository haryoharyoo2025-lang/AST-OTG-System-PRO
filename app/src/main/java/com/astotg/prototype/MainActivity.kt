package com.astotg.prototype

import android.app.Activity
import android.app.PendingIntent
import android.content.*
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
    private lateinit var usbManager: UsbManager
    private lateinit var statusText: TextView
    private lateinit var countText: TextView
    private lateinit var deviceContainer: LinearLayout
    private lateinit var logText: TextView
    private val logLines = mutableListOf<String>()
    private val permissionAction = "com.astotg.prototype.USB_PERMISSION"
    private val bg = Color.rgb(12, 18, 31)
    private val panel = Color.rgb(23, 33, 51)
    private val accent = Color.rgb(49, 190, 164)
    private val muted = Color.rgb(165, 180, 200)
    private var receiverRegistered = false
    private val clientApkPickerCode = 4102
    private lateinit var techNameInput: EditText
    private lateinit var customerDeviceInput: EditText
    private lateinit var issueInput: EditText
    private lateinit var actionInput: EditText
    private lateinit var notesInput: EditText
    private lateinit var savedReportsContainer: LinearLayout
    private val reportFile: File by lazy {
        File(File(getExternalFilesDir(null) ?: filesDir, "AST-OTG-Data").apply { mkdirs() }, "diagnosis.json")
    }

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                permissionAction -> {
                    val device = usbDeviceFrom(intent)
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    if (device != null && granted) {
                        addLog("Izin USB diberikan untuk ${device.deviceName}")
                        renderDevices()
                    } else addLog("Izin USB tidak diberikan atau perangkat terputus.")
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> { addLog("Perangkat USB tersambung."); renderDevices() }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> { addLog("Perangkat USB dilepas."); renderDevices() }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun usbDeviceFrom(intent: Intent): UsbDevice? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        else intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
        refreshSavedReports()
        registerUsbReceiver()
        addLog("AST OTG siap. Sambungkan perangkat melalui kabel/adapter OTG.")
        renderDevices()
    }

    private fun buildUi() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(20), dp(18), dp(28)) }
        scroll.addView(root)
        root.addView(TextView(this).apply { text = "AST  /  OTG SYSTEM"; textSize = 12f; setTextColor(accent); typeface = Typeface.DEFAULT_BOLD; letterSpacing = .12f })
        root.addView(TextView(this).apply { text = "USB Device\nDiagnostics"; textSize = 30f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(8), 0, dp(5)) })
        root.addView(label("Deteksi perangkat • Informasi USB • Log servis"))

        val statusCard = card()
        statusText = TextView(this).apply { text = "STATUS  •  MENUNGGU PEMINDAIAN"; textSize = 13f; setTextColor(accent); typeface = Typeface.DEFAULT_BOLD }
        countText = TextView(this).apply { text = "0 perangkat ditemukan"; textSize = 22f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(8), 0, 0) }
        statusCard.addView(statusText); statusCard.addView(countText)
        root.addView(statusCard, marginParams(18))

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(actionButton("SCAN USB", accent, bg) { scanDevices() }, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(6) })
        buttons.addView(actionButton("BAGIKAN LOG", panel, Color.WHITE) { shareLog() }, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        root.addView(buttons, marginParams(12))
        root.addView(sectionTitle("PERANGKAT TERDETEKSI"), marginParams(24))
        deviceContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(deviceContainer, marginParams(10))
        root.addView(sectionTitle("DIAGNOSTIC LOG"), marginParams(24))
        val logCard = card()
        logText = TextView(this).apply { textSize = 12f; setTextColor(muted); typeface = Typeface.MONOSPACE; text = "Belum ada log." }
        logCard.addView(logText); root.addView(logCard, marginParams(10))


        root.addView(sectionTitle("UNIVERSAL APP TRANSFER • APK / XAPK / APKS"), marginParams(24))
        val clientCard = card()
        clientCard.addView(label("Pilih aplikasi apa pun dari penyimpanan HP teknisi (game, WhatsApp, media sosial, aplikasi kerja, dan lainnya). Mendukung pemilihan satu atau beberapa file APK, XAPK, dan APKS untuk dikirim melalui menu berbagi Android."))
        clientCard.addView(actionButton("PILIH APLIKASI & KIRIM KE HP PELANGGAN", accent, bg) {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
            startActivityForResult(pick, clientApkPickerCode)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(12) })
        clientCard.addView(label("Transfer memakai Sharesheet Android (misalnya Quick Share atau Bluetooth jika tersedia). APK dapat dibuka di HP pelanggan untuk instalasi dengan persetujuan pemilik. XAPK/APKS dikirim sebagai arsip; pemasangannya memerlukan installer yang mendukung format tersebut. AST belum mengekstrak atau memasang XAPK/APKS secara otomatis."))
        clientCard.addView(label("Untuk melepas AST Client, pelanggan membuka aplikasi Client lalu menyetujui dialog penghapusan Android. Teknisi tidak dapat menghapus aplikasi diam-diam."))
        root.addView(clientCard, marginParams(10))

        root.addView(sectionTitle("FOLDER DATA TEKNISI • OFFLINE"), marginParams(24))
        val dataCard = card()
        dataCard.addView(label("Laporan disimpan di folder aplikasi: Android/data/com.astotg.prototype/files/AST-OTG-Data/diagnosis.json. Data tetap tersimpan di HP ini dan tidak dikirim ke server."))
        techNameInput = editField("Nama teknisi")
        customerDeviceInput = editField("Jenis / model perangkat")
        issueInput = editField("Keluhan atau kerusakan")
        actionInput = editField("Pemeriksaan / tindakan servis")
        notesInput = editField("Catatan tambahan (opsional)")
        listOf(techNameInput, customerDeviceInput, issueInput, actionInput, notesInput).forEach { field ->
            dataCard.addView(field, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(8) })
        }
        dataCard.addView(actionButton("SIMPAN LAPORAN KE FOLDER", accent, bg) { saveTechnicianReport() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(12) })
        dataCard.addView(actionButton("EKSPOR / BAGIKAN CADANGAN DATA", panel, Color.WHITE) { exportTechnicianData() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(8) })
        dataCard.addView(TextView(this).apply {
            text = "RIWAYAT LAPORAN TERSIMPAN"
            textSize = 11f; setTextColor(accent); typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(18), 0, dp(8))
        })
        savedReportsContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        dataCard.addView(savedReportsContainer)
        root.addView(dataCard, marginParams(10))
        root.addView(TextView(this).apply {
            text = "HAPUS LOG"; textSize = 12f; setTextColor(accent); gravity = Gravity.END; setPadding(0, dp(14), 0, dp(12))
            setOnClickListener { logLines.clear(); refreshLog(); addLog("Log dibersihkan.") }
        })
        // Modul iPhone: pemeriksaan USB dasar dan panduan pemulihan resmi.
        root.addView(sectionTitle("MODUL IPHONE"), marginParams(26))
        val iphoneCard = card()
        iphoneCard.addView(TextView(this).apply {
            text = "iPhone • USB & Recovery Support"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        iphoneCard.addView(label("Pemeriksaan ini hanya mengenali apakah antarmuka USB Apple terlihat oleh Android. Deteksi USB tidak membuktikan iPhone berada dalam Recovery atau DFU Mode."))
        val iphoneStatus = TextView(this).apply {
            text = "STATUS IPHONE  •  BELUM DIPERIKSA"
            textSize = 12f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(12), 0, dp(8))
        }
        iphoneCard.addView(iphoneStatus)
        iphoneCard.addView(actionButton("PERIKSA KONEKSI IPHONE", accent, bg) {
            val appleDevices = usbManager.deviceList.values.filter { it.vendorId == 0x05AC }
            iphoneStatus.text = if (appleDevices.isEmpty()) {
                "ANTARMUKA USB APPLE TIDAK TERDETEKSI. Coba kabel data, adapter OTG, dan pastikan perangkat menyala."
            } else {
                "ANTARMUKA USB APPLE TERDETEKSI (" + appleDevices.size + "). Ini belum memastikan status Recovery/DFU atau kesiapan restore."
            }
            addLog("Pemeriksaan modul iPhone: " + appleDevices.size + " antarmuka USB Apple terdeteksi.")
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)).apply { topMargin = dp(12) })
        iphoneCard.addView(TextView(this).apply {
            text = "PANDUAN PEMULIHAN RESMI\n1. Siapkan Mac dengan Finder atau PC Windows dengan Apple Devices/iTunes yang diperbarui.\n2. Ikuti petunjuk Apple untuk masuk Recovery Mode sesuai model iPhone.\n3. Pilih Update terlebih dahulu bila tersedia; Restore akan menghapus data.\n4. Pemulihan firmware lanjutan memerlukan komputer yang kompatibel."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(12), 0, 0)
        })
        iphoneCard.addView(label("Batasan: Android OTG tidak dapat menggantikan Finder/Apple Devices untuk restore resmi iPhone. Modul ini tidak membuka Activation Lock/iCloud, passcode, atau akun."), marginParams(12))
        root.addView(iphoneCard, marginParams(10))

        // Pusat alat resmi: aplikasi desktop dibuka melalui browser dan dijalankan di komputer.
        root.addView(sectionTitle("PUSAT RECOVERY & ALAT RESMI"), marginParams(26))
        val recoveryCard = card()
        recoveryCard.addView(label("Pilih alat sesuai perangkat. Tautan berikut menuju sumber resmi dan gratis. ADB/Fastboot serta proses flashing dijalankan pada komputer, bukan dipasang atau dijalankan langsung di HP teknisi ini."))
        recoveryCard.addView(actionButton("ANDROID SDK PLATFORM-TOOLS (ADB / FASTBOOT)", accent, bg) {
            openOfficialPage("https://developer.android.com/tools/releases/platform-tools")
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(12) })
        recoveryCard.addView(label("Unduh paket sesuai Windows, macOS, atau Linux pada komputer teknisi. Fastboot hanya bekerja pada perangkat, mode, dan bootloader yang mendukung. Membuka kunci bootloader dapat menghapus seluruh data."))
        recoveryCard.addView(actionButton("ANDROID FLASH TOOL (PERANGKAT DIDUKUNG)", panel, Color.WHITE) {
            openOfficialPage("https://flash.android.com/")
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })
        recoveryCard.addView(label("Layanan Google ini berbasis browser komputer dan hanya mendukung perangkat tertentu. Periksa kompatibilitas dan buat cadangan sebelum flashing."))
        recoveryCard.addView(actionButton("PANDUAN RECOVERY / RESTORE IPHONE", panel, Color.WHITE) {
            openOfficialPage("https://support.apple.com/en-us/118106")
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })
        recoveryCard.addView(label("Restore iPhone resmi memerlukan Mac dengan Finder atau PC Windows dengan Apple Devices. Restore dapat menghapus data."))
        recoveryCard.addView(actionButton("PANDUAN RESET IPHONE RESMI", panel, Color.WHITE) {
            openOfficialPage("https://support.apple.com/en-us/118430")
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })
        recoveryCard.addView(label("AST tidak memasang alat pihak ketiga, tidak menjanjikan bypass FRP/iCloud/Activation Lock, dan tidak menghapus pengamanan akun. Untuk perangkat terkunci, gunakan pemulihan akun atau bukti kepemilikan melalui layanan resmi."))
        root.addView(recoveryCard, marginParams(10))
        root.addView(label("Catatan Android: versi ini menyediakan deteksi USB dan izin akses. ADB/Fastboot, Recovery, flashing, serta pemulihan firmware Android lanjutan belum tersedia."), marginParams(8))
        Iphone12ProModule.addTo(root, this)
        setContentView(scroll)
    }

    private fun openOfficialPage(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka halaman resmi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderDevices() {
        deviceContainer.removeAllViews()
        val devices = usbManager.deviceList.values.toList()
        countText.text = "${devices.size} perangkat ditemukan"
        statusText.text = if (devices.isEmpty()) "STATUS  •  TIDAK ADA PERANGKAT" else "STATUS  •  PERANGKAT TERDETEKSI"
        statusText.setTextColor(if (devices.isEmpty()) muted else accent)
        if (devices.isEmpty()) {
            val empty = card(); empty.addView(label("Belum ada perangkat USB. Periksa adapter OTG, kabel data, dan mode USB perangkat."))
            deviceContainer.addView(empty); return
        }
        devices.forEachIndexed { index, device ->
            val item = card()
            item.addView(TextView(this).apply { text = "DEVICE ${index + 1}  •  ${device.deviceName}"; textSize = 14f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD })
            item.addView(detail("Vendor ID", "0x%04X (%d)".format(device.vendorId, device.vendorId)))
            item.addView(detail("Product ID", "0x%04X (%d)".format(device.productId, device.productId)))
            item.addView(detail("Device class", device.deviceClass.toString()))
            item.addView(detail("Subclass / Protocol", "${device.deviceSubclass} / ${device.deviceProtocol}"))
            item.addView(detail("Interfaces", device.interfaceCount.toString()))
            val hasPermission = usbManager.hasPermission(device)
            item.addView(TextView(this).apply { text = if (hasPermission) "IZIN SUDAH DIBERIKAN" else "IZIN BELUM DIBERIKAN"; textSize = 11f; setTextColor(if (hasPermission) accent else Color.rgb(255, 190, 90)); typeface = Typeface.DEFAULT_BOLD; setPadding(0, dp(12), 0, 0) })
            if (!hasPermission) item.addView(actionButton("MINTA IZIN USB", accent, bg) { requestUsbPermission(device) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)).apply { topMargin = dp(10) })
            deviceContainer.addView(item, marginParams(8))
        }
    }

    private fun scanDevices() {
        addLog("Memulai pemindaian USB...")
        val devices = usbManager.deviceList.values
        addLog("${devices.size} perangkat USB ditemukan.")
        devices.forEach { device ->
            addLog("Device ${device.deviceName} | VID 0x%04X | PID 0x%04X".format(device.vendorId, device.productId))
            if (!usbManager.hasPermission(device)) requestUsbPermission(device)
        }
        renderDevices()
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(permissionAction).setPackage(packageName)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
        val pending = PendingIntent.getBroadcast(this, device.deviceId, intent, flags)
        usbManager.requestPermission(device, pending)
        addLog("Permintaan izin dikirim: ${device.deviceName}")
    }

    private fun registerUsbReceiver() {
        val filter = IntentFilter().apply { addAction(permissionAction); addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED); addAction(UsbManager.ACTION_USB_DEVICE_DETACHED) }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else { @Suppress("DEPRECATION") registerReceiver(usbReceiver, filter) }
        receiverRegistered = true
    }

    private fun shareLog() {
        val report = buildString {
            appendLine("AST OTG SYSTEM - USB DIAGNOSTIC REPORT")
            appendLine("Waktu: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}")
            appendLine("Jumlah perangkat: ${usbManager.deviceList.size}")
            usbManager.deviceList.values.forEach { appendLine("${it.deviceName} | VID=${it.vendorId} | PID=${it.productId} | class=${it.deviceClass} | interfaces=${it.interfaceCount}") }
            appendLine("\nLOG:"); logLines.forEach { appendLine(it) }
        }
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "AST OTG USB Diagnostic Report"); putExtra(Intent.EXTRA_TEXT, report) }
        startActivity(Intent.createChooser(send, "Bagikan laporan diagnostik"))
    }

    private fun addLog(message: String) {
        val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        logLines.add("[$time] $message")
        if (logLines.size > 150) logLines.removeAt(0)
        if (::logText.isInitialized) refreshLog()
    }
    private fun refreshLog() { logText.text = logLines.joinToString("\n").ifEmpty { "Belum ada log." } }

    private fun editField(hintText: String): EditText = EditText(this).apply {
        hint = hintText
        textSize = 13f
        setTextColor(Color.WHITE)
        setHintTextColor(muted)
        setSingleLine(hintText != "Catatan tambahan (opsional)")
        setPadding(dp(10), 0, dp(10), 0)
        setBackgroundColor(Color.rgb(34, 46, 66))
    }

    private fun readReports(): JSONArray = try {
        if (!reportFile.exists()) JSONArray() else JSONArray(reportFile.readText())
    } catch (_: Exception) { JSONArray() }

    private fun saveTechnicianReport() {
        val technician = techNameInput.text.toString().trim()
        val device = customerDeviceInput.text.toString().trim()
        val issue = issueInput.text.toString().trim()
        val action = actionInput.text.toString().trim()
        val notes = notesInput.text.toString().trim()
        if (technician.isEmpty() || device.isEmpty() || issue.isEmpty()) {
            Toast.makeText(this, "Isi nama teknisi, perangkat, dan keluhan terlebih dahulu.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            reportFile.parentFile?.mkdirs()
            val reports = readReports()
            reports.put(JSONObject().apply {
                put("id", System.currentTimeMillis().toString())
                put("date", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()))
                put("technician", technician); put("device", device); put("issue", issue)
                put("action", action); put("notes", notes)
            })
            reportFile.writeText(reports.toString(2))
            issueInput.text.clear(); actionInput.text.clear(); notesInput.text.clear()
            refreshSavedReports()
            addLog("Laporan servis disimpan ke folder data lokal.")
            Toast.makeText(this, "Laporan berhasil disimpan di HP ini.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshSavedReports() {
        if (!::savedReportsContainer.isInitialized) return
        savedReportsContainer.removeAllViews()
        val reports = readReports()
        if (reports.length() == 0) {
            savedReportsContainer.addView(label("Belum ada laporan tersimpan.")); return
        }
        for (i in reports.length() - 1 downTo 0) {
            val item = reports.optJSONObject(i) ?: continue
            val reportCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10))
                setBackgroundColor(Color.rgb(34, 46, 66))
            }
            reportCard.addView(TextView(this).apply {
                text = "${item.optString("device")} • ${item.optString("date")}"
                textSize = 12f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
            })
            reportCard.addView(label("Teknisi: ${item.optString("technician")}"))
            reportCard.addView(label("Keluhan: ${item.optString("issue")}"))
            if (item.optString("action").isNotBlank()) reportCard.addView(label("Tindakan: ${item.optString("action")}"))
            if (item.optString("notes").isNotBlank()) reportCard.addView(label("Catatan: ${item.optString("notes")}"))
            savedReportsContainer.addView(reportCard, marginParams(6))
        }
    }

    private fun exportTechnicianData() {
        try {
            val backup = JSONObject().apply {
                put("app", "AST OTG System PRO"); put("formatVersion", 1)
                put("exportedAt", System.currentTimeMillis()); put("reports", readReports())
            }
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"; putExtra(Intent.EXTRA_SUBJECT, "Cadangan Data Teknisi AST OTG")
                putExtra(Intent.EXTRA_TEXT, backup.toString(2))
            }
            startActivity(Intent.createChooser(send, "Ekspor cadangan data teknisi"))
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal mengekspor: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun card() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(15), dp(16), dp(15)); setBackgroundColor(panel) }
    private fun label(value: String) = TextView(this).apply { text = value; textSize = 12f; setTextColor(muted) }
    private fun sectionTitle(value: String) = TextView(this).apply { text = value; textSize = 12f; setTextColor(accent); typeface = Typeface.DEFAULT_BOLD; letterSpacing = .08f }
    private fun detail(key: String, value: String) = TextView(this).apply { text = "$key   $value"; textSize = 12f; setTextColor(muted); setPadding(0, dp(7), 0, 0) }
    private fun actionButton(value: String, color: Int, textColor: Int, action: () -> Unit) = Button(this).apply { text = value; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; setTextColor(textColor); setBackgroundColor(color); isAllCaps = false; setOnClickListener { action() } }
    private fun marginParams(top: Int = 0) = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = top }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != clientApkPickerCode || resultCode != RESULT_OK || data == null) return
        try {
            val uris = mutableListOf<android.net.Uri>()
            data.clipData?.let { clip ->
                for (i in 0 until clip.itemCount) clip.getItemAt(i).uri?.let { uris.add(it) }
            }
            data.data?.let { if (uris.isEmpty()) uris.add(it) }
            val accepted = uris.distinct().filter { uri ->
                val name = queryDisplayName(uri).lowercase(java.util.Locale.ROOT)
                name.endsWith(".apk") || name.endsWith(".xapk") || name.endsWith(".apks")
            }
            if (accepted.isEmpty()) {
                Toast.makeText(this, "Pilih file berakhiran .apk, .xapk, atau .apks.", Toast.LENGTH_LONG).show()
                return
            }
            val send = if (accepted.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "*/*"
                    putExtra(Intent.EXTRA_STREAM, accepted.first())
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(accepted))
                }
            }.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(send, "Kirim aplikasi ke HP pelanggan"))
            addLog("${accepted.size} file aplikasi dipilih untuk dibagikan. Instalasi tetap dikonfirmasi pada HP pelanggan.")
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membagikan file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun queryDisplayName(uri: android.net.Uri): String {
        var name = uri.lastPathSegment ?: "file"
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0) ?: name
        }
        return name
    }

    override fun onResume() { super.onResume(); if (::usbManager.isInitialized && ::deviceContainer.isInitialized) renderDevices() }
    override fun onDestroy() { if (receiverRegistered) try { unregisterReceiver(usbReceiver) } catch (_: Exception) {}; super.onDestroy() }
}
