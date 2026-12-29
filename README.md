# AST OTG System PRO — Android + iPhone + Data Teknisi

Aplikasi Android native (Kotlin) untuk diagnostik awal USB/OTG, dengan modul Android dan iPhone serta penyimpanan laporan teknisi secara lokal/offline.

## Modul Android
- Scan perangkat USB melalui USB Host/OTG.
- Informasi nama perangkat, Vendor ID, Product ID, class, subclass, protocol, dan jumlah interface.
- Permintaan izin USB melalui dialog resmi Android.
- Deteksi perangkat dipasang/dilepas.
- Diagnostic log dan berbagi laporan teks.

## Modul iPhone (tahap awal)
- Pemeriksaan apakah antarmuka USB Apple (Vendor ID 0x05AC) terlihat oleh Android.
- Panduan awal Recovery Mode dan pemulihan iOS melalui prosedur resmi Apple.
- Deteksi USB tidak membuktikan status Recovery/DFU. Android OTG tidak menggantikan Finder pada Mac atau Apple Devices/iTunes pada Windows untuk restore resmi.

## Folder Data Teknisi — Offline
- Setiap HP teknisi menyimpan laporan servisnya sendiri tanpa akun, server, atau langganan.
- Form laporan: nama teknisi, model perangkat, keluhan, tindakan pemeriksaan, dan catatan.
- Riwayat laporan dapat dibuka kembali di aplikasi.
- File lokal berada di folder aplikasi: `Android/data/com.astotg.prototype/files/AST-OTG-Data/diagnosis.json`.
- Tombol **EKSPOR / BAGIKAN CADANGAN DATA** membagikan salinan JSON agar dapat dipindahkan atau disimpan sebagai cadangan.
- Data tidak otomatis tersinkron antar-HP. Untuk memindahkan data, ekspor cadangan dari HP lama lalu simpan/kirim file atau teks cadangannya ke HP teknisi lain. Fitur impor cadangan belum tersedia.

## Batasan dan keamanan
Versi ini belum melakukan restore iPhone, membaca status internal iPhone, mengoperasikan DFU, memperbaiki firmware, atau menjalankan ADB/Fastboot/Recovery/flashing Android. Fitur lanjutan memerlukan pengembangan dan pengujian perangkat nyata serta kompatibilitas protokol.

Aplikasi tidak menyediakan bypass FRP, Activation Lock/iCloud, passcode, atau mekanisme autentikasi. Pemulihan perangkat terkunci harus melalui prosedur resmi dengan otorisasi pemilik. Proses Restore dapat menghapus data.

## Persyaratan
- Android 8.0 (API 26) atau lebih baru.
- Perangkat Android dengan dukungan USB Host/OTG.
- Kabel data dan adapter OTG yang sesuai.

## Build melalui GitHub
Setelah workflow selesai, buka tab Actions, pilih workflow **Build Android APK**, lalu unduh artifact **AST-OTG-System-debug-apk**.

## Pengujian
1. Instal APK pada HP Android yang mendukung OTG.
2. Hubungkan perangkat Android target, tekan **SCAN USB**, dan berikan izin bila diminta.
3. Simpan laporan contoh pada bagian **FOLDER DATA TEKNISI • OFFLINE**, tutup dan buka kembali aplikasi, lalu pastikan laporan masih muncul.
4. Tekan ekspor untuk membuat cadangan data.
5. Untuk iPhone, sambungkan dengan kabel data/adapter yang sesuai lalu tekan **PERIKSA KONEKSI IPHONE**.

**Catatan:** APK harus diuji pada perangkat fisik. Modul iPhone saat ini merupakan pemeriksaan USB dasar dan panduan, bukan alat restore iPhone. Folder data bersifat khusus aplikasi; jangan menghapus data aplikasi atau uninstall sebelum membuat cadangan.
