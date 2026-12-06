# Reads the Windows accent colour used by the DWM (Almost Aero glass accents /
# Windows 11 personalised title bars) and prints it as "RRGGBB" on stdout, or
# "ERROR" when the registry value is unavailable (e.g. accents disabled).
# The DWM stores AccentColor as an ABGR DWORD: the low byte is red, then green,
# then blue, with alpha in the high byte - parse accordingly.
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
        # Fallback: ColorizationColor is ARGB, not ABGR.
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
