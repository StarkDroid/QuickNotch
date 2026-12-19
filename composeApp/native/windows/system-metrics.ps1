
param([switch]$Static)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

if ($Static) {
    $os = Get-CimInstance Win32_ComputerSystem -ErrorAction SilentlyContinue
    $gpu = Get-CimInstance Win32_VideoController -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -and ($_.Name -notmatch 'Microsoft (Basic|Remote)') } |
        Select-Object -First 1
    [ordered]@{
        ramTotalBytes = if ($os) { [long]$os.TotalPhysicalMemory } else { 0 }
        gpuName       = if ($gpu) { [string]$gpu.Name } else { $null }
    } | ConvertTo-Json -Compress
    exit 0
}

$baseCounters = @(
    '\Processor(_Total)\% Processor Time',
    '\Memory\Available MBytes',
    '\Network Interface(*)\Bytes Received/sec',
    '\Network Interface(*)\Bytes Sent/sec'
)
$gpuCounter = '\GPU Engine(*)\Utilization Percentage'

$samples = $null
try {
    $samples = Get-Counter -Counter ($baseCounters + $gpuCounter) -SampleInterval 1 -MaxSamples 1 -ErrorAction Stop
} catch {
    $samples = $null
}
if ($null -eq $samples) {
    try {
        $samples = Get-Counter -Counter $baseCounters -SampleInterval 1 -MaxSamples 1 -ErrorAction Stop
    } catch {
        '{}'
        exit 0
    }
}

$all = @($samples.CounterSamples)

function Get-SampleSum([string]$pathLike, [string]$include, [string]$exclude) {
    $sum = 0.0
    foreach ($sample in $all) {
        if ($sample.Path.ToLowerInvariant() -notlike $pathLike) { continue }
        $name = [string]$sample.InstanceName
        if ($include -and ($name -notmatch $include)) { continue }
        if ($exclude -and ($name -match $exclude)) { continue }
        $sum += [double]$sample.CookedValue
    }
    return $sum
}

$pseudo = 'isatap|loopback|teredo|pseudo|vethernet'
$cpu = [math]::Round([math]::Min(100.0, [math]::Max(0.0, (Get-SampleSum '*\processor(_total)\% processor time' '' ''))))
$ramAvailable = [long]((Get-SampleSum '*\memory\available mbytes' '' '') * 1MB)

$gpu = $null
$gpuSamples = @($all | Where-Object { $_.Path.ToLowerInvariant() -like '*\gpu engine(*' })
if ($gpuSamples.Count -gt 0) {
    $gpuRaw = Get-SampleSum '*\gpu engine(*)\utilization percentage' 'engtype_3d' ''
    $gpu = [math]::Round([math]::Min(100.0, [math]::Max(0.0, $gpuRaw)))
}

$diskUsed = $null
try {
    $drive = [System.IO.DriveInfo]::new([System.IO.Path]::GetPathRoot($env:SystemRoot))
    if ($drive.TotalSize -gt 0) {
        $used = ($drive.TotalSize - $drive.AvailableFreeSpace) * 100.0 / $drive.TotalSize
        $diskUsed = [math]::Round($used)
    }
} catch {
    $diskUsed = $null
}

[ordered]@{
    cpuPercent        = [int]$cpu
    ramAvailableBytes = $ramAvailable
    gpuPercent        = if ($null -ne $gpu) { [int]$gpu } else { $null }
    netInBps          = [long](Get-SampleSum '*\network interface(*)\bytes received/sec' '' $pseudo)
    netOutBps         = [long](Get-SampleSum '*\network interface(*)\bytes sent/sec' '' $pseudo)
    diskUsedPercent   = if ($null -ne $diskUsed) { [int]$diskUsed } else { $null }
} | ConvertTo-Json -Compress
exit 0
