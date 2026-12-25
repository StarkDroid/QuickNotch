
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$null = Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]

$asTaskGeneric = (
    [System.WindowsRuntimeSystemExtensions].GetMethods() |
    Where-Object {
        $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
        $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
    }
)[0]

$asStreamForRead = (
    [System.IO.WindowsRuntimeStreamExtensions].GetMethods() |
    Where-Object {
        $_.Name -eq 'AsStreamForRead' -and $_.GetParameters().Count -eq 1
    }
)[0]

function Await-Async {
    param(
        [Parameter(Mandatory)] [object] $Operation,
        [Parameter(Mandatory)] [type] $ResultType
    )
    if ($null -eq $Operation) { return $null }
    $task = $asTaskGeneric.MakeGenericMethod($ResultType).Invoke($null, @($Operation))
    $task.Wait(-1) | Out-Null
    return $task.Result
}

function Get-Base64 {
    param([Parameter(Mandatory)] [object] $Reference)
    if ($null -eq $Reference) { return $null }
    try {
        $stream = Await-Async ($Reference.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])
        if ($null -eq $stream) { return $null }
        $netStream = $asStreamForRead.Invoke($null, @($stream))
        $buffer = New-Object System.IO.MemoryStream
        try {
            $netStream.CopyTo($buffer)
        } finally {
            $netStream.Dispose()
        }
        $bytes = $buffer.ToArray()
        $buffer.Dispose()
        if ($bytes.Length -lt 4) { return $null }
        return [Convert]::ToBase64String($bytes)
    } catch {
        return $null
    }
}

$command = $args[0]
if ([string]::IsNullOrWhiteSpace($command)) { $command = 'status' }
$lastId = $args[1]
$lastHaveArt = $args[2]

$manager = $null
for ($attempt = 0; $attempt -lt 3 -and $null -eq $manager; $attempt++) {
    try {
        $manager = Await-Async `
            ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) `
            ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])
    } catch {
        if ($attempt -lt 2) { Start-Sleep -Milliseconds 200 }
    }
}

if ($null -eq $manager) {
    '{"state":"none"}'
    exit 0
}

switch -Wildcard ($command) {
    'toggle' {
        $manager.GetCurrentSession().TryTogglePlayPauseAsync() | Out-Null
        exit 0
    }
    'next' {
        $manager.GetCurrentSession().TrySkipNextAsync() | Out-Null
        exit 0
    }
    'previous' {
        $manager.GetCurrentSession().TrySkipPreviousAsync() | Out-Null
        exit 0
    }
    'seek *' {
        $positionTicks = [int64]($command.Substring(5)) * 10000
        $manager.GetCurrentSession().TryChangePlaybackPositionAsync($positionTicks) | Out-Null
        exit 0
    }
}

$session = $manager.GetCurrentSession()
if ($null -eq $session) {
    '{"state":"none"}'
    exit 0
}

$properties = $null
$timeline = $null
$status = $null
$art = $null

try {
    $properties = Await-Async `
        ($session.TryGetMediaPropertiesAsync()) `
        ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
} catch { }
if ($null -eq $properties) {
    try { $properties = $session.GetMediaProperties() } catch { }
}

try { $timeline = $session.GetTimelineProperties() } catch { }

try { $status = $session.GetPlaybackInfo().PlaybackStatus.ToString() } catch { }
if ($null -eq $status) {
    try { $status = $session.GetPlaybackStatus().ToString() } catch { }
}

$aumid = ''
try { $aumid = [string]$session.SourceAppUserModelId } catch { }

$title = ''
$artist = ''
$album = ''
$id = ''
if ($null -ne $properties) {
    $title = [string]$properties.Title
    $artist = [string]$properties.Artist
    $album = [string]$properties.AlbumTitle
    $id = [string]$properties.GlobalId
}

if ([string]::IsNullOrWhiteSpace($id) -and -not [string]::IsNullOrWhiteSpace($title)) {
    $raw = $aumid + '|' + $title + '|' + $artist + '|' + $album
    $sha1 = [System.Security.Cryptography.SHA1]::Create()
    try {
        $hash = $sha1.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($raw))
        $id = ([System.BitConverter]::ToString($hash) -replace '-', '').ToLowerInvariant().Substring(0, 24)
    } finally {
        $sha1.Dispose()
    }
}

$needArt = $true
if (-not [string]::IsNullOrWhiteSpace($id) -and $id -ceq $lastId -and $lastHaveArt -ne '0') {
    $needArt = $false
}
if ($needArt -and $null -ne $properties) {
    try { $art = Get-Base64 $properties.Thumbnail } catch { $art = $null }
}

$positionMs = 0
$durationMs = 0
if ($null -ne $timeline) {
    $positionMs = [int64]$timeline.Position.TotalMilliseconds
    $durationMs = [int64]$timeline.EndTime.TotalMilliseconds
}

if ([string]::IsNullOrWhiteSpace($title)) {
    '{"state":"none"}'
    exit 0
}

switch ([string]$status) {
    'Playing' { $state = 'playing' }
    'Paused' { $state = 'paused' }
    default { $state = 'stopped' }
}

$payload = [ordered]@{
    state  = $state
    src    = ''
    srcId  = $aumid
    title  = $title
    artist = $artist
    album  = $album
    pos    = $positionMs
    dur    = $durationMs
    id     = $id
}
if (-not [string]::IsNullOrWhiteSpace($art)) { $payload.art = $art }

$payload | ConvertTo-Json -Compress
exit 0