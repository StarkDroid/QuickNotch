package com.starkdroid.quicknotch.media

import com.starkdroid.quicknotch.datasource.AppPaths
import com.starkdroid.quicknotch.datasource.HostPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import java.io.File
import java.util.concurrent.TimeUnit

data class AudioDeviceBattery(
    val name: String?,
    val levelPercent: Int,
    val isAudio: Boolean = true,
    val connectedCount: Int = 1
)

@Serializable
private data class BatteryProbe(
    @SerialName("present") val present: Boolean = false,
    @SerialName("instance") val instance: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("level") val level: Int? = null,
    @SerialName("audio") val audio: Boolean = false,
    @SerialName("count") val count: Int? = null
)

@Serializable
private data class BatteryCache(
    @SerialName("instance") val instance: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("level") val level: Int? = null
)

private val batteryJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

internal object AudioBattery {

    private const val PresencePollMs = 1_000L
    private const val MacPresencePollMs = 10_000L
    private const val LiveProbeTimeoutMs = 8_000L
    private const val BatteryRefreshMs = 30_000L
    private const val BatteryFirstRetryMs = 5_000L
    private const val RefreshTimeoutMs = 40_000L
    private const val MacProbeTimeoutMs = 6_000L

    private val _info = MutableStateFlow<AudioDeviceBattery?>(null)
    val info: StateFlow<AudioDeviceBattery?> = _info.asStateFlow()

    @Volatile
    private var script: File? = null

    @Volatile
    private var activeInstance: String? = null
    @Volatile
    private var cachedInstance: String? = null
    @Volatile
    private var cachedLevel: Int? = null
    @Volatile
    private var cachedName: String? = null

    @Volatile
    private var cachedAudio = false
    private var cachedCount = 1

    @Volatile
    private var isPresent = false

    @Volatile
    private var scope: CoroutineScope? = null
    private var presenceJob: Job? = null
    private var batteryJob: Job? = null

    @Volatile
    private var macWatch: Process? = null

    fun start() {
        if (HostPlatform.isWindows) {
            script = NativeResources.extract("windows/battery.ps1", ".ps1")
            loadPersistedCache()
        }
        stop()
        val active = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = active
        presenceJob = active.launch {
            while (isActive) {
                probePresence()
                delay(if (HostPlatform.isWindows) PresencePollMs else MacPresencePollMs)
            }
        }
        if (HostPlatform.isWindows) {
            batteryJob = active.launch {
                while (isActive) {
                    refreshBattery()
                    delay(if (cachedLevel == null) BatteryFirstRetryMs else BatteryRefreshMs)
                }
            }
        } else {
            startMacWatch()
        }
    }

    fun stop() {
        macWatch?.destroy()
        macWatch = null
        presenceJob?.cancel()
        presenceJob = null
        batteryJob?.cancel()
        batteryJob = null
        scope?.cancel()
        scope = null
    }

    fun poke() {
        val active = scope ?: return
        val now = System.nanoTime()
        synchronized(lock = pokeLock) {
            val last = lastPokeNanos
            if (last != 0L && (now - last) / 1_000_000L < pokeCooldownMs) return
            lastPokeNanos = now
        }
        active.launch {
            probePresence()
            refreshBattery()
        }
    }

    private val pokeLock = Any()
    private var lastPokeNanos = 0L
    private const val pokeCooldownMs = 4_000L

    private fun kickRefresh() {
        val active = scope ?: return
        active.launch { refreshBattery() }
    }

    private fun probePresence() {
        if (!HostPlatform.isWindows) {
            probeMac()
            return
        }
        val file = script ?: return
        val raw = runProcess(
            listOf(
                "powershell.exe",
                "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                "-File", file.absolutePath
            ),
            LiveProbeTimeoutMs
        )
        if (raw == null) {
            return
        }
        val line = raw.lineSequence().firstOrNull { it.startsWith("{") } ?: return
        val snap = runCatching {
            batteryJson.decodeFromString(BatteryProbe.serializer(), line)
        }.getOrNull() ?: return

        if (snap.present) {
            val instance = snap.instance ?: return
            val appeared = instance != activeInstance || cachedInstance != instance
            activeInstance = instance
            isPresent = true
            cachedName = snap.name?.takeIf { it.isNotBlank() } ?: cachedName
            cachedAudio = snap.audio
            if (appeared || cachedLevel == null) kickRefresh()
            val level = if (cachedInstance == instance) cachedLevel else null
            if (snap.count != null) cachedCount = snap.count
            _info.value = if (level != null) {
                AudioDeviceBattery(cachedName, level, cachedAudio, cachedCount)
            } else {
                null
            }
        } else {
            isPresent = false
            activeInstance = null
            cachedCount = 1
            _info.value = null
        }
    }

    private fun refreshBattery() {
        if (!HostPlatform.isWindows) return
        val file = script ?: return
        val instance = activeInstance ?: return
        val raw = runProcess(
            listOf(
                "powershell.exe",
                "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass",
                "-File", file.absolutePath, "-InstanceId", instance
            ),
            RefreshTimeoutMs
        ) ?: return
        val line = raw.lineSequence().firstOrNull { it.startsWith("{") } ?: return
        val snap = runCatching {
            batteryJson.decodeFromString(BatteryProbe.serializer(), line)
        }.getOrNull() ?: return

        if (!isPresent || instance != activeInstance) return

        val level = snap.level ?: return
        cachedInstance = instance
        cachedLevel = level
        cachedName = snap.name?.takeIf { it.isNotBlank() } ?: cachedName
        cachedAudio = snap.audio
        persistCache(instance, cachedName, level)
        _info.value = AudioDeviceBattery(cachedName, level, cachedAudio, cachedCount)
    }

    private fun probeMac(): Boolean {
        val raw = runProcess(listOf("system_profiler", "SPBluetoothDataType"), MacProbeTimeoutMs)
        val candidate = raw?.let { parseSystemProfiler(it) }
        if (candidate != null && candidate.name != null) {
            val activeOutput = macActiveOutputName() ?: return false
            if (activeOutput.isNotEmpty() && macNamesMatch(activeOutput, candidate.name!!)) {
                _info.value = candidate
                return true
            }
            _info.value = null
            return false
        }
        val home = System.getProperty("user.home")
        val plist = home?.let { File(it, "Library/Preferences/com.apple.Bluetooth.plist") }
        if (plist == null || !plist.isFile) {
            _info.value = null
            return false
        }
        val plistRaw = runProcess(
            listOf("plutil", "-convert", "json", "-o", "-", plist.absolutePath),
            MacProbeTimeoutMs
        ) ?: run {
            _info.value = null
            return false
        }
        val parsed = parseMacPlist(plistRaw)
        _info.value = parsed
        return parsed != null
    }

    private fun startMacWatch() {
        val binary = NativeResources.extract("macos/btwatch-bridge", "")
        if (binary == null || !binary.canExecute()) return
        val active = scope ?: return
        active.launch {
            while (isActive) {
                runCatching {
                    val process = ProcessBuilder(binary.absolutePath)
                        .redirectErrorStream(false)
                        .start()
                    macWatch = process
                    process.inputStream.bufferedReader().use { reader ->
                        while (isActive) {
                            val line = reader.readLine() ?: break
                            if (line == "AUDIO" || line == "BT") onMacWatchEvent()
                        }
                    }
                    process.waitFor()
                }
                macWatch = null
                delay(2_000)
            }
        }
    }

    private fun onMacWatchEvent() {
        val active = scope ?: return
        active.launch {
            if (!probeMac()) {
                delay(1_200)
                probeMac()
            }
        }
    }

    private fun macActiveOutputName(): String? {
        val audioRaw = runProcess(listOf("system_profiler", "SPAudioDataType"), MacProbeTimeoutMs) ?: return null
        return macDefaultOutputDevice(audioRaw) ?: ""
    }

    private fun macNamesMatch(a: String, b: String): Boolean {
        val x = a.trim().lowercase()
        val y = b.trim().lowercase()
        return x == y || x.contains(y) || y.contains(x)
    }

    private val macAudioServices = setOf("HFP", "AVRCP", "A2DP", "AACP")
    private val macAudioMinorTypes = setOf("Headphones", "Headset", "Earbuds", "Audio")

    private fun parseSystemProfiler(raw: String): AudioDeviceBattery? {
        val header = raw.indexOf("Connected:")
        if (header < 0) return null
        val sectionStart = header + "Connected:".length
        val notConnected = raw.indexOf("Not Connected:", sectionStart)
        val section = raw.substring(
            sectionStart,
            if (notConnected > sectionStart) notConnected else raw.length
        )

        val headerIndent = countIndent(raw, header)
        val nameRegex = Regex("^\\s{${headerIndent + 4}}\\S.*:$")
        val attrRegex = Regex("^\\s+([^:]+):\\s+(.+)$")

        var current: MacDevice? = null
        val devices = mutableListOf<MacDevice>()
        for (line in section.lineSequence()) {
            if (line.isBlank()) continue
            if (nameRegex.matches(line)) {
                current = MacDevice(line.dropWhile { it == ' ' }.dropLast(1))
                devices.add(current)
            } else {
                val match = attrRegex.find(line) ?: continue
                current?.attrs[match.groupValues[1].trim()] = match.groupValues[2].trim()
            }
        }

        val candidates = devices.mapNotNull { device ->
            macDeviceLevel(device)?.let { (level, audio) -> Triple(device, level, audio) }
        }
        val pick = candidates.firstOrNull { it.third } ?: return null
        val name = pick.first.name.takeIf { it.isNotBlank() }
        return AudioDeviceBattery(name, pick.second, pick.third, devices.size)
    }

    private class MacDevice(val name: String, val attrs: MutableMap<String, String> = mutableMapOf())

    private fun macDeviceLevel(device: MacDevice): Pair<Int, Boolean>? {
        val attrs = device.attrs
        val services = attrs["Services"].orEmpty()
        val minor = attrs["Minor Type"].orEmpty()
        val audio = macAudioServices.any { services.contains(it) } || minor.trim() in macAudioMinorTypes
        val left = attrs["Left Battery Level"]?.extractPercent()
        val right = attrs["Right Battery Level"]?.extractPercent()
        val single = attrs["Battery Level"]?.extractPercent()
        val case = attrs["Case Battery Level"]?.extractPercent()
        val level = when {
            left != null && right != null -> (left + right + 1) / 2
            single != null -> single
            left != null -> left
            right != null -> right
            case != null -> case
            else -> null
        } ?: return null
        return level to audio
    }

    private fun macDefaultOutputDevice(raw: String): String? {
        val devices = raw.indexOf("Devices:")
        if (devices < 0) return null
        val headerIndent = countIndent(raw, devices)
        val nameRegex = Regex("^\\s{${headerIndent + 4}}\\S.*:$")
        val attrRegex = Regex("^\\s+([^:]+):\\s+(.+)$")

        var current: String? = null
        for (line in raw.substring(devices).lineSequence()) {
            if (line.isBlank()) continue
            if (nameRegex.matches(line)) {
                current = line.dropWhile { it == ' ' }.dropLast(1)
            } else {
                val match = attrRegex.find(line) ?: continue
                if (
                    match.groupValues[1].trim() == "Default Output Device" &&
                    match.groupValues[2].trim() == "Yes"
                ) {
                    return current
                }
            }
        }
        return null
    }

    private fun String.extractPercent(): Int? =
        Regex("\\d+").find(this)?.value?.toIntOrNull()

    private fun countIndent(line: String): Int {
        var i = 0
        while (i < line.length && line[i] == ' ') i++
        return i
    }

    private fun countIndent(raw: String, index: Int): Int {
        val lineStart = raw.lastIndexOf('\n', index).let { if (it < 0) 0 else it + 1 }
        val lineEnd = raw.indexOf('\n', index).let { if (it < 0) raw.length else it }
        return countIndent(raw.substring(lineStart, lineEnd))
    }

    private fun parseMacPlist(raw: String): AudioDeviceBattery? {
        val root = runCatching { batteryJson.parseToJsonElement(raw) }.getOrNull() ?: return null
        if (root !is JsonObject) return null
        val cache = root["DeviceCache"] as? JsonObject ?: return null
        for ((_, entry) in cache) {
            val obj = entry as? JsonObject ?: continue
            val connected = obj["Connected"]
            if (connected != null) {
                val on = when (connected) {
                    is JsonPrimitive -> when {
                        connected.booleanOrNull == true -> true
                        connected.booleanOrNull == false -> false
                        else -> (connected.contentOrNull?.toIntOrNull() ?: 0) > 0
                    }
                    else -> false
                }
                if (!on) continue
            }
            val name = (obj["Name"] as? JsonPrimitive)?.contentOrNull
            var best = 0
            for ((key, value) in obj) {
                if (key.startsWith("BatteryPercent")) {
                    val v = (value as? JsonPrimitive)?.intOrNull ?: continue
                    if (v in 0..100 && v > best) best = v
                }
            }
            if (best > 0) {
                return AudioDeviceBattery(name?.takeIf { it.isNotBlank() }, best)
            }
        }
        return null
    }


    private fun runProcess(command: List<String>, timeoutMs: Long): String? {
        return runCatching {
            val process = ProcessBuilder(command).redirectErrorStream(true).start()
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly()
                process.waitFor(2, TimeUnit.SECONDS)
                return null
            }
            process.inputStream.bufferedReader().readText().trim()
        }.getOrNull()
    }

    private fun cacheFile(): File? =
        runCatching { File(AppPaths.configDir, "battery.json") }.getOrNull()

    private fun loadPersistedCache() {
        runCatching {
            val file = cacheFile() ?: return
            if (!file.isFile) return
            val parsed = batteryJson.decodeFromString(BatteryCache.serializer(), file.readText())
            cachedInstance = parsed.instance
            cachedLevel = parsed.level
            cachedName = parsed.name?.takeIf { it.isNotBlank() }
        }
    }

    private fun persistCache(instance: String, name: String?, level: Int) {
        runCatching {
            val file = cacheFile() ?: return
            file.writeText(
                batteryJson.encodeToString(BatteryCache.serializer(), BatteryCache(instance, name, level))
            )
        }
    }
}
