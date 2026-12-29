# AST OTG System PRO — Android prototype 0.2.0

Aplikasi Android native (Kotlin) untuk diagnostik awal perangkat USB/OTG. Proyek ini menjadi fondasi bertahap bagi alat bantu teknisi Android dan iPhone.

## Fitur saat ini
- Scan perangkat USB melalui USB Host/OTG.
- Informasi nama perangkat, Vendor ID, Product ID, class, subclass, protocol, dan jumlah interface.
- Permintaan izin USB melalui dialog resmi Android.
- Deteksi perangkat dipasang/dilepas.
- Diagnostic log dan berbagi laporan teks.
- GitHub Actions untuk membangun APK debug secara otomatis.

## Batas versi saat ini
Versi ini belum menjalankan perbaikan firmware, ADB/Fastboot, Recovery/DFU, atau restore iPhone. Restore iPhone resmi umumnya memerlukan Finder pada Mac atau Apple Devices/iTunes pada Windows. Fitur lanjutan akan ditambahkan setelah protokol, perangkat uji, dan alur resmi diverifikasi.

Aplikasi tidak menyediakan bypass FRP, Activation Lock/iCloud, passcode, atau mekanisme autentikasi. Pemulihan perangkat terkunci harus melalui prosedur resmi dengan otorisasi pemilik. Reset/restore dapat menghapus data.

## Persyaratan
- Android 8.0 (API 26) atau lebih baru.
- Perangkat Android dengan dukungan USB Host/OTG.
- Kabel data dan adapter OTG yang sesuai.

## Build melalui GitHub
Setelah workflow selesai, buka tab Actions, pilih workflow **Build Android APK**, lalu unduh artifact **AST-OTG-System-debug-apk**.

## Pengujian USB
1. Instal APK pada HP Android yang mendukung OTG.
2. Hubungkan perangkat target.
3. Buka AST OTG System dan tekan **SCAN USB**.
4. Berikan izin USB bila diminta Android.
5. Periksa informasi perangkat dan bagikan log bila diperlukan.

Hasil deteksi bergantung pada chipset, versi Android, kabel, adapter, dan mode USB perangkat target.
