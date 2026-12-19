$path = 'HKCU:\Software\Microsoft\Windows\DWM'
try {
    $raw = [int64](Get-ItemProperty -Path $path -Name AccentColor -ErrorAction Stop).AccentColor
    if ($raw -lt 0) { $raw += 4294967296 }
    $r = $raw -band 0xFF
    $g = ($raw -shr 8) -band 0xFF
    $b = ($raw -shr 16) -band 0xFF
    '{0:X2}{1:X2}{2:X2}' -f $r, $g, $b
} catch {
    try {
        $raw = [int64](Get-ItemProperty -Path $path -Name ColorizationColor -ErrorAction Stop).ColorizationColor
        if ($raw -lt 0) { $raw += 4294967296 }
        $r = ($raw -shr 16) -band 0xFF
        $g = ($raw -shr 8) -band 0xFF
        $b = $raw -band 0xFF
        '{0:X2}{1:X2}{2:X2}' -f $r, $g, $b
    } catch {
        Write-Output 'ERROR'
    }
}
