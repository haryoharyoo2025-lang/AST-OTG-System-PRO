param(
    [string]$MsysRoot = "C:\msys64"
)
$ErrorActionPreference = "Stop"
$bash = Join-Path $MsysRoot "usr\bin\bash.exe"
$bin = Join-Path $MsysRoot "ucrt64\bin"
$destination = Join-Path $PSScriptRoot "tools"

if (-not (Test-Path $bash)) {
    throw "MSYS2 tidak ditemukan di $MsysRoot. Pasang MSYS2 dari https://www.msys2.org/ lalu jalankan skrip ini kembali."
}
New-Item -ItemType Directory -Force -Path $destination | Out-Null

Write-Host "Memperbarui database paket MSYS2..."
& $bash -lc "pacman -Sy --noconfirm"
if ($LASTEXITCODE -ne 0) { throw "Gagal memperbarui database paket MSYS2." }

Write-Host "Memasang libimobiledevice untuk Windows UCRT64..."
& $bash -lc "pacman -S --needed --noconfirm mingw-w64-ucrt-x86_64-libimobiledevice"
if ($LASTEXITCODE -ne 0) { throw "Gagal memasang paket libimobiledevice." }

$tools = @("idevice_id.exe", "ideviceinfo.exe", "idevicediagnostics.exe", "idevicesyslog.exe", "idevicepair.exe")
foreach ($tool in $tools) {
    $source = Join-Path $bin $tool
    if (-not (Test-Path $source)) { throw "File alat tidak ditemukan: $source" }
    Copy-Item $source $destination -Force
}
Get-ChildItem $bin -Filter "*.dll" | ForEach-Object {
    Copy-Item $_.FullName $destination -Force
}
Write-Host "Selesai. Alat dan DLL disalin ke $destination"
Write-Host "Sekarang jalankan AST-Technician-PRO.exe dari folder publish."
