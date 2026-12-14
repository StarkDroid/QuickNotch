
param([string]$InstanceId = '')

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$BatteryKey = '{104EA319-6EE2-4701-BD47-8DDBF425BBE5},2'

Add-Type -AssemblyName System.Runtime.WindowsRuntime -ErrorAction SilentlyContinue | Out-Null

$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
    $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
})[0]

function Invoke-Async([object]$IAsyncOperation, [Type]$ResultType) {
    $asTask = $asTaskGeneric.MakeGenericMethod($ResultType)
    $netTask = $asTask.Invoke($null, @($IAsyncOperation))
    $netTask.Wait(-1) | Out-Null
    return $netTask.Result
}

function Get-ConnectedBluetooth() {
    $map = @{}
    try {
        [void][Windows.Devices.Bluetooth.BluetoothDevice, Windows.Devices, ContentType = WindowsRuntime]
        [void][Windows.Devices.Enumeration.DeviceInformation, Windows.Devices.Enumeration, ContentType = WindowsRuntime]
        [void][Windows.Devices.Enumeration.DeviceInformationCollection, Windows.Devices.Enumeration, ContentType = WindowsRuntime]

        $selector = [Windows.Devices.Bluetooth.BluetoothDevice]::GetDeviceSelector()
        $collection = Invoke-Async ([Windows.Devices.Enumeration.DeviceInformation]::FindAllAsync($selector)) ([Windows.Devices.Enumeration.DeviceInformationCollection])
        foreach ($di in $collection) {
            try {
                $bd = Invoke-Async ([Windows.Devices.Bluetooth.BluetoothDevice]::FromIdAsync($di.Id)) ([Windows.Devices.Bluetooth.BluetoothDevice])
                if ($null -ne $bd -and $bd.ConnectionStatus.ToString() -eq 'Connected') {
                    $mac = '{0:X12}' -f $bd.BluetoothAddress
                    $map[$mac] = $di.Name
                }
            } catch { }
        }
    } catch { }
    return $map
}

function Get-DeviceName($device) {
    if ([string]::IsNullOrWhiteSpace($device.FriendlyName)) { '' } else { $device.FriendlyName }
}

function Get-DeviceAddress([string]$InstanceId) {
    $m = [regex]::Match($InstanceId, 'DEV_([0-9A-Fa-f]{12})|&([0-9A-Fa-f]{12})_')
    if (-not $m.Success) { return '' }
    if ($m.Groups[1].Value.Length -gt 0) { return $m.Groups[1].Value.ToUpper() }
    return $m.Groups[2].Value.ToUpper()
}

function Get-DeviceBatteryLevel($device) {
    $prop = Get-PnpDeviceProperty -InstanceId $device.InstanceId -KeyName $BatteryKey -ErrorAction SilentlyContinue
    if ($null -eq $prop -or $null -eq $prop.Data) { return $null }
    $level = 0
    if (-not [int]::TryParse([string]$prop.Data, [ref]$level) -or $level -lt 0 -or $level -gt 100) { return $null }
    return $level
}

function Test-IsAudioInstance([string]$InstanceId, [string]$Class) {
    if ($InstanceId -like 'BTHENUM\{0000110A-*' -or   # Audio Source / A2DP SNK
        $InstanceId -like 'BTHENUM\{0000110B-*' -or   # Audio Sink / A2DP MEDIA
        $InstanceId -like 'BTHENUM\{0000110C-*' -or   # AVRCP transport
        $InstanceId -like 'BTHENUM\{0000110D-*' -or   # AVRCP transport
        $InstanceId -like 'BTHENUM\{0000110E-*' -or   # AVRCP transport
        $InstanceId -like 'BTHENUM\{0000111E-*' -or   # Hands-Free AG
        $InstanceId -like 'BTHENUM\{0000111F-*') {    # Hands-Free HF
        return $true
    }
    return ($Class -eq 'MEDIA')
}

if ([string]::IsNullOrWhiteSpace($InstanceId)) {
    $connected = Get-ConnectedBluetooth

    if ($connected.Count -eq 0) {
        '{"present":false}'
        exit 0
    }

    $devices = @(Get-PnpDevice -PresentOnly -ErrorAction SilentlyContinue | Where-Object {
        ($_.Class -in @('Bluetooth', 'BluetoothLE')) -or
        ($_.InstanceId -like 'BTHENUM*') -or
        ($_.InstanceId -like 'BTHLE*') -or
        (($_.Class -eq 'Battery') -and ($_.InstanceId -like 'BTH*'))
    })

    if ($devices.Count -eq 0) {
        '{"present":false}'
        exit 0
    }

    $scored = foreach ($d in $devices) {
        $id = $d.InstanceId
        $score = 10
        if ($id -like 'BTHENUM\{0000111E-*') { $score = 60 }      # Hands-Free AG
        elseif ($id -like 'BTHENUM\{0000111F-*') { $score = 55 }  # Hands-Free HF
        elseif ($id -like 'BTHENUM\{0000110A-*') { $score = 50 }  # A2DP SNK
        elseif ($id -like 'BTHENUM\{0000110B-*') { $score = 45 }  # A2DP (MEDIA)
        elseif ($id -like 'BTHENUM\{0000110C-*' -or $id -like 'BTHENUM\{0000110D-*' -or $id -like 'BTHENUM\{0000110E-*') { $score = 40 }  # AVRCP transports
        elseif ($id -like 'BTHENUM*') { $score = 30 }
        elseif ($d.Class -in @('MEDIA', 'System')) { $score = 20 }
        [PSCustomObject]@{ Score = $score; Device = $d; Address = (Get-DeviceAddress $id) }
    }
    $ordered = @($scored | Sort-Object -Property Score -Descending)

    foreach ($entry in $ordered) {
        if ([string]::IsNullOrWhiteSpace($entry.Address)) { continue }
        if ($connected.ContainsKey($entry.Address)) {
            $payload = [ordered]@{
                present  = $true
                instance = $entry.Device.InstanceId
                name     = Get-DeviceName $entry.Device
                audio    = (Test-IsAudioInstance $entry.Device.InstanceId $entry.Device.Class)
                count    = $connected.Count
            }
            $payload | ConvertTo-Json -Compress
            exit 0
        }
    }

    '{"present":false}'
    exit 0
}
else {
    $device = Get-PnpDevice -PresentOnly -InstanceId $InstanceId -ErrorAction SilentlyContinue
    if ($null -eq $device) {
        '{"present":false}'
        exit 0
    }
    $level = Get-DeviceBatteryLevel $device
    $payload = [ordered]@{
        present  = $true
        instance = $device.InstanceId
        name     = Get-DeviceName $device
        level    = $level
        audio    = (Test-IsAudioInstance $device.InstanceId $device.Class)
    }
    $payload | ConvertTo-Json -Compress
    exit 0
}