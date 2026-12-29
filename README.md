# AST OTG System PRO — Android + iPhone foundation

Aplikasi Android native (Kotlin) untuk diagnostik awal USB/OTG dengan dua modul dalam satu aplikasi: Android dan iPhone.

## Modul Android
- Scan perangkat USB melalui USB Host/OTG.
- Informasi nama perangkat, Vendor ID, Product ID, class, subclass, protocol, dan jumlah interface.
- Permintaan izin USB melalui dialog resmi Android.
- Deteksi perangkat dipasang/dilepas.
- Diagnostic log dan berbagi laporan teks.

## Modul iPhone (tahap awal)
- Pemeriksaan apakah antarmuka USB Apple (Vendor ID 0x05AC) terlihat oleh Android.
- Panduan awal Recovery Mode dan pemulihan iOS melalui prosedur resmi Apple.
- Penjelasan batasan: deteksi USB tidak membuktikan status Recovery/DFU dan Android OTG tidak dapat menggantikan Finder pada Mac atau Apple Devices/iTunes pada Windows untuk restore resmi.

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
3. Untuk iPhone, sambungkan dengan kabel data/adapter yang sesuai lalu tekan **PERIKSA KONEKSI IPHONE**.
4. Bila antarmuka USB Apple tidak terlihat, coba kabel data lain dan pastikan perangkat menyala. Hasil dapat berbeda menurut model, mode, kabel, dan adaptor.

**Catatan:** APK debug harus diuji pada perangkat fisik. Modul iPhone saat ini merupakan pemeriksaan USB dasar dan panduan, bukan alat restore iPhone.
