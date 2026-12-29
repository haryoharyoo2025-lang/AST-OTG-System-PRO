# AST OTG System PRO — Technician + AST Client

Proyek ini menghasilkan dua APK Android: aplikasi teknisi **AST OTG System PRO** dan aplikasi pendamping pelanggan **AST Client**.

## APK yang dibangun
GitHub Actions membangun dua APK debug:
- `app-debug.apk` — dipasang pada HP teknisi.
- `client-debug.apk` — aplikasi pendamping yang dipasang pada HP pelanggan.

Buka tab **Actions**, pilih build terbaru, lalu unduh artifact **AST-OTG-System-and-Client-debug-apks**.

## Fitur AST OTG System PRO (teknisi)
- Pemindaian USB/OTG dan detail USB dasar (VID/PID, class, interface).
- Permintaan izin USB Android melalui dialog sistem.
- Log diagnostik dan laporan servis.
- Penyimpanan laporan teknisi secara lokal/offline.
- Universal App Transfer: memilih satu atau banyak file APK, XAPK, dan APKS dari penyimpanan teknisi lalu membagikannya melalui Android Sharesheet. File yang dipilih difilter berdasarkan ekstensi.
- Modul iPhone berupa deteksi dasar antarmuka USB Apple dan panduan pemulihan resmi.

## Fitur AST Client (pelanggan)
- Menampilkan informasi perangkat dasar: merek, model, versi Android, dan SDK.
- Pelanggan memilih sendiri untuk membagikan laporan diagnostik melalui menu berbagi Android.
- Tombol membuka halaman informasi aplikasi pada Pengaturan.
- Tombol **HAPUS AST CLIENT** memanggil dialog penghapusan Android. Pemilik harus menyetujui prosesnya.

## Cara pemasangan
1. Unduh kedua APK dari artifact GitHub Actions.
2. Pasang `app-debug.apk` pada HP teknisi.
3. Untuk mengirim aplikasi apa pun, buka bagian **UNIVERSAL APP TRANSFER**, pilih satu atau beberapa file `.apk`, `.xapk`, atau `.apks`, lalu pilih metode transfer yang tersedia, misalnya Quick Share atau Bluetooth.
4. Pelanggan membuka file APK dan menyetujui pemasangan pada perangkatnya. Android mungkin meminta izin memasang aplikasi dari sumber tersebut. XAPK/APKS saat ini hanya ditransfer sebagai arsip dan memerlukan installer yang kompatibel; AST belum mengekstrak atau memasangnya otomatis.
5. Setelah dipasang, pelanggan membuka AST Client dan memilih **BUAT LAPORAN DIAGNOSTIK** untuk membagikan informasi dasar kepada teknisi.

**Catatan OTG:** tombol kirim APK menggunakan Android Sharesheet. Ini tidak menjamin pemasangan langsung melalui kabel OTG. Android standar tidak mengizinkan aplikasi teknisi memasang atau menghapus aplikasi di HP lain secara diam-diam melalui USB. Untuk transfer kabel, dukungan MTP bergantung pada perangkat dan aplikasi sistem yang tersedia.

## Batasan penting
- AST Client bukan remote-control, bukan screen mirroring, dan belum membaca menu internal atau data privat pelanggan.
- Diagnostik saat ini terbatas pada informasi perangkat dasar yang dibagikan secara sukarela.
- Penghapusan Client dilakukan dari HP pelanggan dan membutuhkan persetujuan pemilik. Tidak ada uninstall jarak jauh tersembunyi.
- Tidak ada bypass FRP, Activation Lock/iCloud, passcode, atau mekanisme autentikasi.
- iPhone tidak dapat memasang APK Android. Pemasangan aplikasi iPhone harus melalui metode distribusi resmi Apple; aplikasi Android ini tidak memasang AST Client pada iPhone.
- Android OTG tidak menggantikan Finder/Apple Devices untuk restore iPhone.

## Persyaratan
- Android 8.0 (API 26) atau lebih baru untuk kedua aplikasi.
- HP teknisi mendukung USB Host/OTG untuk pemindaian perangkat USB.
- Transfer dan instalasi APK bergantung pada persetujuan pengguna serta pengaturan keamanan Android.

## Pengujian
Build GitHub Actions yang berhasil hanya membuktikan APK dapat dikompilasi. Tetap uji di HP fisik:
1. Pasang kedua APK pada dua HP Android berbeda.
2. Bagikan APK Client dari HP teknisi ke HP pelanggan.
3. Pasang dengan persetujuan pelanggan.
4. Bagikan laporan diagnostik dari Client.
5. Tekan **HAPUS AST CLIENT** pada HP pelanggan dan setujui dialog Android.
6. Pastikan aplikasi terhapus dari HP pelanggan.

Belum ada klaim bahwa fitur telah diuji secara fisik.
