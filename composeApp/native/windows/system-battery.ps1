
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$battery = @(Get-CimInstance Win32_Battery -ErrorAction SilentlyContinue)
if ($battery.Count -eq 0) {
    '{"present":false}'
    exit 0
}

$b = $battery | Where-Object { $null -ne $_.EstimatedChargeRemaining } | Select-Object -First 1
if ($null -eq $b) {
    '{"present":false}'
    exit 0
}

$level = [int]$b.EstimatedChargeRemaining
$status = [int]$b.BatteryStatus
$charging = (6, 7, 8, 9) -contains $status
$onAc = (2, 3, 6, 7, 8, 9) -contains $status

[ordered]@{
    present  = $true
    level    = $level
    charging = $charging
    ac       = $onAc
} | ConvertTo-Json -Compress
exit 0