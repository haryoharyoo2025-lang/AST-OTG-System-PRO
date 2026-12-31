# AST Technician PRO — Windows

Aplikasi konsol servis Windows untuk iPhone melalui kabel USB. Aplikasi menggunakan utilitas libimobiledevice yang tersedia secara terbuka; ini bukan salinan proprietary 3uTools.

## Persyaratan

- Windows 10/11 64-bit.
- Apple Devices atau Apple Mobile Device Support/driver yang kompatibel.
- iPhone menyala, kabel USB mendukung data, perangkat dibuka kuncinya, dan pemilik menyetujui Trust.
- MSYS2 UCRT64 untuk menyediakan utilitas libimobiledevice.

## Menyiapkan alat komunikasi iPhone

1. Pasang MSYS2 dari situs resminya: https://www.msys2.org/
2. Buka PowerShell di folder `AST-Technician-Windows`.
3. Jalankan:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\setup-libusb-tools.ps1
   ```
4. Skrip memasang paket `mingw-w64-ucrt-x86_64-libimobiledevice` melalui pacman dan menyalin utilitas serta DLL UCRT64 ke folder `tools`.
5. Sambungkan iPhone, buka kunci, lalu tekan Trust/Percayai jika diminta.

Paket libimobiledevice UCRT64 menyediakan utilitas seperti `idevice_id`, `ideviceinfo`, `idevicediagnostics`, dan `idevicesyslog`. Lihat katalog paket MSYS2: https://packages.msys2.org/packages/mingw-w64-ucrt-x86_64-libimobiledevice

## Fungsi aplikasi

- Deteksi iPhone dan UDID melalui USB.
- Membaca informasi perangkat yang diekspos iOS.
- Meminta diagnostik iOS yang tersedia.
- Mengambil potongan syslog selama 8 detik.
- Menyimpan hasil terakhir sebagai laporan teks.

## Build aplikasi

Buka `ASTTechnician.csproj` dengan Visual Studio 2022 atau jalankan:

```powershell
dotnet publish .\ASTTechnician.csproj -c Release -r win-x64 --self-contained true /p:PublishSingleFile=true
```

Workflow GitHub Actions juga membangun aplikasi dan mengunggah artifact bernama `AST-Technician-PRO-Windows-x64`.

## Batasan teknis

Hasil bergantung pada model, versi iOS, driver, pairing/Trust, dan layanan yang diizinkan perangkat. iOS tidak memberikan akses universal ke seluruh isi perangkat, status kesehatan semua komponen, atau data motherboard. Log dan diagnostik mentah bukan vonis kerusakan. Pengujian layar, kamera, mikrofon, speaker, korsleting, dan jalur motherboard memerlukan prosedur tes khusus serta alat ukur fisik. Aplikasi tidak membuka passcode, tidak menghapus Activation Lock, dan tidak mengekstrak data privat yang dilindungi.

Gunakan hanya pada perangkat milik sendiri atau perangkat client dengan izin pemilik. Log dapat mengandung informasi pribadi.
