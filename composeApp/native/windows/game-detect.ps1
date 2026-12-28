
param(
    [int]$ParentPid = 0,
    [int]$IntervalMs = 1500,
    [switch]$Once
)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;
using System.Text;

public static class QnGameWatch
{
    [StructLayout(LayoutKind.Sequential)]
    public struct RECT { public int Left; public int Top; public int Right; public int Bottom; }

    [StructLayout(LayoutKind.Sequential)]
    public struct MONITORINFO
    {
        public int cbSize;
        public RECT rcMonitor;
        public RECT rcWork;
        public uint dwFlags;
    }

    [DllImport("user32.dll")]
    public static extern IntPtr GetForegroundWindow();

    [DllImport("user32.dll")]
    public static extern bool GetWindowRect(IntPtr hWnd, out RECT rect);

    [DllImport("user32.dll")]
    public static extern IntPtr MonitorFromWindow(IntPtr hWnd, uint flags);

    [DllImport("user32.dll")]
    public static extern bool GetMonitorInfo(IntPtr hMonitor, ref MONITORINFO info);

    [DllImport("user32.dll", CharSet = CharSet.Unicode)]
    public static extern int GetClassName(IntPtr hWnd, StringBuilder name, int count);

    [DllImport("user32.dll")]
    public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);

    [DllImport("shell32.dll")]
    public static extern int SHQueryUserNotificationState(out int state);
}
"@

$selfPid = $PID
$shellClasses = @(
    'Progman', 'WorkerW', 'Shell_TrayWnd', 'Shell_SecondaryTrayWnd',
    'MultitaskingViewFrame', 'ForegroundStaging', 'XamlExplorerHostIslandWindow',
    'TaskListThumbnailWnd', 'Windows.UI.Core.CoreWindow'
)

function Write-Probe([string]$line) {
    [Console]::Out.WriteLine($line)
    [Console]::Out.Flush()
}

function Test-ParentAlive {
    if ($ParentPid -le 0) { return $true }
    try {
        $null = [System.Diagnostics.Process]::GetProcessById($ParentPid)
        return $true
    } catch {
        return $false
    }
}

function Get-GameLine {
    try {
        $hwnd = [QnGameWatch]::GetForegroundWindow()
        if ($hwnd -eq [IntPtr]::Zero) { return '0||' }

        $classBuffer = New-Object System.Text.StringBuilder 256
        [void][QnGameWatch]::GetClassName($hwnd, $classBuffer, 256)
        if ($shellClasses -contains $classBuffer.ToString()) { return '0||' }

        $ownerPid = 0
        [void][QnGameWatch]::GetWindowThreadProcessId($hwnd, [ref]$ownerPid)
        if ($ownerPid -eq 0 -or $ownerPid -eq $selfPid -or $ownerPid -eq $ParentPid) { return '0||' }

        $process = $null
        try { $process = [System.Diagnostics.Process]::GetProcessById($ownerPid) } catch { return '0||' }
        if ($null -eq $process) { return '0||' }
        if ($process.ProcessName -eq 'explorer' -or $process.ProcessName -eq 'QuickNotch') { return '0||' }

        $rect = New-Object QnGameWatch+RECT
        $hasRect = [QnGameWatch]::GetWindowRect($hwnd, [ref]$rect)

        $info = New-Object QnGameWatch+MONITORINFO
        $info.cbSize = [System.Runtime.InteropServices.Marshal]::SizeOf($info)
        $monitor = [QnGameWatch]::MonitorFromWindow($hwnd, 2)
        $hasMonitor = [QnGameWatch]::GetMonitorInfo($monitor, [ref]$info)

        $covers = $false
        if ($hasRect -and $hasMonitor) {
            $covers =
                ($rect.Left -le ($info.rcMonitor.Left + 2)) -and
                ($rect.Top -le ($info.rcMonitor.Top + 2)) -and
                ($rect.Right -ge ($info.rcMonitor.Right - 2)) -and
                ($rect.Bottom -ge ($info.rcMonitor.Bottom - 2))
        }

        $state = 0
        [void][QnGameWatch]::SHQueryUserNotificationState([ref]$state)

        if ($covers -or $state -eq 3) {
            return '1|' + $process.ProcessName + '|' + $ownerPid
        }
        return '0||'
    } catch {
        return '0||'
    }
}

if ($Once) {
    Write-Probe (Get-GameLine)
    exit 0
}

while (Test-ParentAlive) {
    Write-Probe (Get-GameLine)
    Start-Sleep -Milliseconds $IntervalMs
}
