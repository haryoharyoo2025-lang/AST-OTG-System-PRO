using System.Diagnostics;
using System.Text;

namespace ASTTechnician;

internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new MainForm());
    }
}

internal sealed class MainForm : Form
{
    private readonly ComboBox devices = new() { DropDownStyle = ComboBoxStyle.DropDownList, Width = 430 };
    private readonly TextBox output = new() { Multiline = true, ReadOnly = true, ScrollBars = ScrollBars.Both, WordWrap = false, Dock = DockStyle.Fill, Font = new Font("Consolas", 9.5f) };
    private readonly Label status = new() { AutoSize = true, Text = "STATUS: SIAP — sambungkan iPhone melalui kabel USB." };
    private readonly Button refresh = new() { Text = "CARI IPHONE", AutoSize = true };
    private readonly Button readInfo = new() { Text = "BACA INFORMASI PERANGKAT", AutoSize = true };
    private readonly Button diagnostics = new() { Text = "BACA DIAGNOSTIK YANG TERSEDIA", AutoSize = true };
    private readonly Button syslog = new() { Text = "AMBIL LOG 8 DETIK", AutoSize = true };
    private readonly Button export = new() { Text = "SIMPAN LAPORAN", AutoSize = true };
    private string lastReport = "";
    private bool busy;

    public MainForm()
    {
        Text = "AST Technician PRO — iPhone Service Console";
        StartPosition = FormStartPosition.CenterScreen;
        MinimumSize = new Size(900, 620);
        Size = new Size(1120, 760);
        BackColor = Color.FromArgb(14, 22, 36);
        ForeColor = Color.White;

        var heading = new Label
        {
            Text = "AST TECHNICIAN PRO",
            Font = new Font("Segoe UI", 20, FontStyle.Bold),
            ForeColor = Color.FromArgb(57, 210, 177),
            AutoSize = true,
            Padding = new Padding(0, 0, 0, 8)
        };
        var subtitle = new Label
        {
            Text = "Konsol servis iPhone • pembacaan identitas, informasi perangkat, diagnostik yang diizinkan, dan log",
            AutoSize = true,
            ForeColor = Color.Gainsboro,
            Padding = new Padding(0, 0, 0, 12)
        };

        var toolbar = new FlowLayoutPanel { Dock = DockStyle.Top, AutoSize = true, WrapContents = true, Padding = new Padding(0, 8, 0, 8) };
        toolbar.Controls.AddRange([devices, refresh, readInfo, diagnostics, syslog, export]);
        var top = new FlowLayoutPanel { Dock = DockStyle.Top, FlowDirection = FlowDirection.TopDown, AutoSize = true, WrapContents = false, Padding = new Padding(16) };
        top.Controls.Add(heading);
        top.Controls.Add(subtitle);
        top.Controls.Add(toolbar);
        top.Controls.Add(status);

        Controls.Add(output);
        Controls.Add(top);

        refresh.Click += async (_, _) => await RefreshDevices();
        readInfo.Click += async (_, _) => await ReadDeviceInfo();
        diagnostics.Click += async (_, _) => await ReadDiagnostics();
        syslog.Click += async (_, _) => await ReadSyslog();
        export.Click += (_, _) => SaveReport();

        output.BackColor = Color.FromArgb(20, 31, 49);
        output.ForeColor = Color.FromArgb(225, 235, 245);
        output.Margin = new Padding(16);
        Append("AST Technician PRO dimulai.\r\n");
        Append("Hubungkan iPhone, buka kunci layar, lalu tekan Trust/Percayai jika diminta.\r\n");
        Append("Catatan: aplikasi ini tidak melewati passcode atau Activation Lock.\r\n\r\n");
        Shown += async (_, _) => await RefreshDevices();
    }

    private string? SelectedUdid => devices.SelectedItem?.ToString();

    private async Task RefreshDevices()
    {
        if (!await BeginOperation()) return;
        try
        {
            var result = await RunTool("idevice_id", ["-l"], 12000);
            devices.Items.Clear();
            foreach (var line in result.Stdout.Split(['\r', '\n'], StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries))
                devices.Items.Add(line);

            if (devices.Items.Count > 0)
            {
                devices.SelectedIndex = 0;
                SetStatus($"IPHONE TERDETEKSI: {devices.Items.Count}. Pilih perangkat lalu baca informasinya.");
                Append($"\r\n[USB] Ditemukan {devices.Items.Count} perangkat iOS.\r\n");
            }
            else
            {
                SetStatus("IPHONE BELUM TERDETEKSI — periksa kabel data, driver Apple, Trust, dan alat libimobiledevice.");
                Append("\r\n[USB] Tidak ada iPhone yang terdeteksi oleh idevice_id.\r\n");
            }
            if (!string.IsNullOrWhiteSpace(result.Stderr)) Append(result.Stderr + "\r\n");
        }
        catch (Exception ex) { ShowToolError(ex); }
        finally { EndOperation(); }
    }

    private async Task ReadDeviceInfo()
    {
        var udid = SelectedUdid;
        if (udid is null) { SetStatus("Pilih perangkat terlebih dahulu."); return; }
        if (!await BeginOperation()) return;
        try
        {
            SetStatus("Membaca informasi iPhone...");
            var result = await RunTool("ideviceinfo", ["-u", udid], 25000);
            var report = $"AST TECHNICIAN PRO — INFORMASI PERANGKAT\r\nUDID: {udid}\r\nWAKTU: {DateTime.Now:yyyy-MM-dd HH:mm:ss}\r\n\r\n{result.Stdout}";
            lastReport = report;
            AppendSection("INFORMASI PERANGKAT", report, result);
            SetStatus(result.ExitCode == 0 ? "PEMBACAAN INFORMASI SELESAI." : "PEMBACAAN GAGAL — lihat pesan alat/izin di panel.");
        }
        catch (Exception ex) { ShowToolError(ex); }
        finally { EndOperation(); }
    }

    private async Task ReadDiagnostics()
    {
        var udid = SelectedUdid;
        if (udid is null) { SetStatus("Pilih perangkat terlebih dahulu."); return; }
        if (!await BeginOperation()) return;
        try
        {
            SetStatus("Meminta data diagnostik yang diekspos iOS...");
            var result = await RunTool("idevicediagnostics", ["-u", udid, "diagnostics"], 30000);
            var report = $"AST TECHNICIAN PRO — DIAGNOSTIK YANG TERSEDIA\r\nUDID: {udid}\r\nWAKTU: {DateTime.Now:yyyy-MM-dd HH:mm:ss}\r\n\r\n{result.Stdout}";
            lastReport = report;
            AppendSection("DIAGNOSTIK IOS", report, result);
            SetStatus(result.ExitCode == 0 ? "PERMINTAAN DIAGNOSTIK SELESAI. Data bergantung pada iOS/perangkat." : "DIAGNOSTIK TIDAK TERSEDIA ATAU DITOLAK OLEH PERANGKAT.");
        }
        catch (Exception ex) { ShowToolError(ex); }
        finally { EndOperation(); }
    }

    private async Task ReadSyslog()
    {
        var udid = SelectedUdid;
        if (udid is null) { SetStatus("Pilih perangkat terlebih dahulu."); return; }
        if (!await BeginOperation()) return;
        try
        {
            SetStatus("Mengambil log perangkat selama 8 detik...");
            var result = await RunTool("idevicesyslog", ["-u", udid], 10000, 8000);
            var report = $"AST TECHNICIAN PRO — POTONGAN SYSLOG\r\nUDID: {udid}\r\nWAKTU: {DateTime.Now:yyyy-MM-dd HH:mm:ss}\r\n\r\n{result.Stdout}";
            lastReport = report;
            AppendSection("SYSLOG (8 DETIK)", report, result);
            SetStatus("Pengambilan log selesai. Log dapat memuat data pribadi; simpan dan bagikan dengan hati-hati.");
        }
        catch (Exception ex) { ShowToolError(ex); }
        finally { EndOperation(); }
    }

    private void SaveReport()
    {
        if (string.IsNullOrWhiteSpace(lastReport)) { SetStatus("Belum ada hasil untuk disimpan."); return; }
        using var dialog = new SaveFileDialog { Filter = "Text report (*.txt)|*.txt", FileName = $"AST-iPhone-report-{DateTime.Now:yyyyMMdd-HHmmss}.txt" };
        if (dialog.ShowDialog(this) == DialogResult.OK)
        {
            File.WriteAllText(dialog.FileName, lastReport, Encoding.UTF8);
            SetStatus("Laporan tersimpan: " + dialog.FileName);
        }
    }

    private async Task<(int ExitCode, string Stdout, string Stderr)> RunTool(string tool, string[] args, int timeoutMs, int? stopAfterMs = null)
    {
        var local = Path.Combine(AppContext.BaseDirectory, "tools", tool + ".exe");
        var executable = File.Exists(local) ? local : tool + ".exe";
        var psi = new ProcessStartInfo(executable) { UseShellExecute = false, RedirectStandardOutput = true, RedirectStandardError = true, CreateNoWindow = true };
        foreach (var arg in args) psi.ArgumentList.Add(arg);
        using var process = new Process { StartInfo = psi };
        process.Start();
        var stdout = process.StandardOutput.ReadToEndAsync();
        var stderr = process.StandardError.ReadToEndAsync();
        using var timeout = new CancellationTokenSource(stopAfterMs ?? timeoutMs);
        try { await process.WaitForExitAsync(timeout.Token); }
        catch (OperationCanceledException)
        {
            if (!process.HasExited) process.Kill(true);
            await process.WaitForExitAsync();
        }
        var outText = await stdout;
        var errText = await stderr;
        return (process.ExitCode, outText, errText);
    }

    private void AppendSection(string title, string report, (int ExitCode, string Stdout, string Stderr) result)
    {
        Append($"\r\n========== {title} ==========\r\n");
        Append(report);
        if (!string.IsNullOrWhiteSpace(result.Stderr)) Append("\r\n[STDERR]\r\n" + result.Stderr);
        Append($"\r\n[EXIT CODE: {result.ExitCode}]\r\n");
    }

    private void Append(string text) => output.AppendText(text);
    private void SetStatus(string text) => status.Text = "STATUS: " + text;
    private async Task<bool> BeginOperation()
    {
        if (busy) return false;
        busy = true;
        ToggleButtons(false);
        await Task.Yield();
        return true;
    }
    private void EndOperation() { busy = false; ToggleButtons(true); }
    private void ToggleButtons(bool enabled)
    {
        refresh.Enabled = enabled; readInfo.Enabled = enabled; diagnostics.Enabled = enabled; syslog.Enabled = enabled; export.Enabled = enabled;
    }
    private void ShowToolError(Exception ex)
    {
        SetStatus("ALAT TIDAK DAPAT DIJALANKAN: " + ex.Message);
        Append("\r\n[ERROR] " + ex.Message + "\r\n");
        Append("Pastikan idevice_id.exe, ideviceinfo.exe, idevicediagnostics.exe, dan idevicesyslog.exe tersedia di folder tools atau PATH.\r\n");
    }
}
