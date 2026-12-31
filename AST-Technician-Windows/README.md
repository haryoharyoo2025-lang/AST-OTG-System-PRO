# AST Technician PRO — Windows

AST Technician PRO adalah konsol servis Windows untuk membaca informasi iPhone yang memang diekspos oleh iOS melalui layanan perangkat Apple. Alur kerjanya: sambungkan iPhone via USB → buka kunci dan tekan **Trust/Percayai** → deteksi UDID → baca informasi → minta diagnostik yang tersedia → ambil potongan syslog → simpan laporan.

## Persyaratan

1. Windows 10/11 64-bit.
2. Apple Devices atau komponen driver Apple Mobile Device yang sesuai sudah terpasang.
3. Perangkat iPhone menyala, kabel mendukung data, layar dapat dibuka, dan pemilik menyetujui permintaan Trust.
4. Program CLI **libimobiledevice** tersedia. Letakkan file berikut di folder `tools` di samping EXE, atau tambahkan folder program ke PATH:
   - `idevice_id.exe`
   - `ideviceinfo.exe`
   - `idevicediagnostics.exe`
   - `idevicesyslog.exe`

## Fungsi saat ini

- Deteksi perangkat iOS dan UDID.
- Membaca keluaran `ideviceinfo` (informasi perangkat yang diizinkan).
- Meminta keluaran diagnostik yang disediakan iOS melalui `idevicediagnostics`.
- Mengambil potongan syslog selama 8 detik.
- Menyimpan hasil terakhir sebagai laporan teks.

## Batasan penting

Ini bukan salinan proprietary 3uTools dan tidak mengklaim akses penuh ke semua data iPhone. Hasil tergantung model, versi iOS, status pairing/Trust, driver, dan izin yang diberikan perangkat. Aplikasi tidak membuka passcode, tidak menghapus Activation Lock, tidak mengekstrak data privat yang dilindungi, dan tidak menjamin dapat mengidentifikasi komponen motherboard yang rusak. Pemeriksaan short/korsleting memerlukan pengukuran hardware (multimeter, bench power supply, thermal camera) dan skema yang sesuai.

## Build

Buka `ASTTechnician.csproj` dengan Visual Studio 2022 atau jalankan:

```powershell
dotnet publish .\ASTTechnician.csproj -c Release -r win-x64 --self-contained true /p:PublishSingleFile=true
```

File hasil berada di `bin\Release\net8.0-windows\win-x64\publish\`.
