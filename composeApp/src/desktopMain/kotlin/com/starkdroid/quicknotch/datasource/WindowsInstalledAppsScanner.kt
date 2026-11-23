package com.starkdroid.quicknotch.datasource

import com.starkdroid.quicknotch.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * A deliberately curated Windows application list.
 *
 * The old scanner walked every Start Menu shortcut, desktop shortcut and
 * uninstall registry key. That surfaces launchers, uninstallers, redistributables,
 * documentation and administrative MMCs next to real apps. `Get-StartApps` is
 * the shell's own Start Menu index: it already knows Win32 apps and Store/UWP
 * apps (Settings, Xbox, Store) and excludes most of the installer debris.
 *
 * We still keep a small curated system-tool set, because a few tools are not
 * Start Menu entries, and a strict Start-Menu fallback for old/blocked
 * PowerShell hosts. The fallback is intentionally shallow; it is not the old
 * registry walk.
 */
object WindowsInstalledAppsScanner {

    /** Name fragments that read as installer/help/admin debris, not apps. */
    private val NOISE_NAME_TERMS = listOf(
        "uninstall", "remove", "repair", "modify", "check for updates", "update",
        "help", "readme", "release notes", "license", "website", "about ",
        "manual", "manuals", "documentation", "configure", "setup", "installer",
        "install additional", "example", "sample", "support", "contact",
        "privacy", "terms", "visual c++", "redistributable", "distributable",
        "runtime", "sdk", "driver", "administrative", "system tools",
        "windows kits", "debug", "performance monitor", "resource monitor",
        "event viewer", "component services", "computer management",
        "character map", "click to do", "icloud drive", "inno setup",
        "feedback hub", "quick assist", "windows system", "windows accessories",
        "windows tools", "windows ease of access", "powershell ise", "(x86)",
        "registry editor", "system information", "iscsi initiator", "odbc",
        "fax and scan", "memory diagnostic", "recovery drive", "defragment",
        "disk cleanup", "steps recorder", "live captions", "magnifier",
        "narrator", "on-screen keyboard", "voice access", "private browsing",
        "start command prompt", "node.js command prompt", "module docs",
        "reset preferences"
    )

    /** Short names that are inherently not launchable apps. */
    private val NOISE_EXACT_NAMES = setOf(
        "contacts", "services", "task scheduler", "system configuration",
        "local security policy", "windows firewall", "windows powershell ise", "run"
    )

    /** Path fragments that mark a shortcut/registry artefact as non-app content. */
    private val NOISE_PATH_TERMS = listOf(
        "\\examples\\", "\\samples\\", "\\support\\", "\\documentation\\",
        "\\inno setup", "\\visual c++", "\\administrative tools", "\\windows kits",
        "\\redist", "\\uninstall", "\\help"
    )

    /** Only top-level Start Menu shortcuts are considered in the fallback. */
    private const val START_MENU_MAX_DEPTH = 2

    private const val SETTINGS_URI = "ms-settings:"

    /** Shell help/document shortcuts occasionally survive as Start entries. */
    private val NON_APP_EXTENSIONS = setOf("chm", "htm", "html", "url", "pdf", "txt", "msc")

    suspend fun scanAllInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val results = linkedMapOf<String, AppItem>()
        scanSystemTools(results)
        val shellLoaded = scanStartApps(results)
        if (!shellLoaded) scanStartMenuFallback(results)
        results.values
            .filter { it.name.isNotBlank() && !isNoise(it.name, it.executablePath) }
            .distinctBy { it.name.lowercase() }
            .sortedBy { it.name.lowercase() }
    }

    // ── Shell Start Menu index ───────────────────────────────────────────────

    /**
     * `Get-StartApps` returns both Win32 and packaged apps with a launchable
     * AppID. Writing to a file avoids pipe-buffer blocking on machines with
     * many apps; the command is one-shot and the scan is cached.
     */
    private fun scanStartApps(results: MutableMap<String, AppItem>): Boolean {
        val output = queryStartApps() ?: return false
        var sawApp = false
        output.lineSequence().forEach { line ->
            val parts = line.trim().split('\t', limit = 2)
            if (parts.size != 2) return@forEach
            val name = displayName(parts[0])
            val appId = parts[1].trim()
            if (name.isBlank() || appId.isBlank() || isNoise(name, appId)) return@forEach
            val item = toAppItem(name, appId) ?: return@forEach
            sawApp = true
            // The curated PowerShell tool and the Start Menu's "Windows
            // PowerShell" are the same app; let the curated row win.
            val key = if (name.equals("Windows PowerShell", true)) {
                "powershell"
            } else {
                item.name.lowercase()
            }
            results.putIfAbsent(key, item)
        }
        return sawApp
    }

    private fun queryStartApps(): String? {
        val outputFile = runCatching {
            File.createTempFile("quicknotch-startapps-", ".txt")
        }.getOrNull() ?: return null
        return try {
            val path = outputFile.absolutePath.replace("'", "''")
            val command = "[Console]::OutputEncoding=[Text.Encoding]::UTF8; " +
                "Get-StartApps | ForEach-Object { \$_.Name + [char]9 + \$_.AppID } | " +
                "Out-File -LiteralPath '$path' -Encoding utf8"
            val process = runCatching {
                ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-NonInteractive",
                    "-ExecutionPolicy", "Bypass",
                    "-Command", command
                ).redirectErrorStream(true).start()
            }.getOrNull()
            if (process == null) {
                null
            } else {
                val finished = process.waitFor(15, TimeUnit.SECONDS)
                if (!finished) {
                    process.destroyForcibly()
                    process.waitFor(2, TimeUnit.SECONDS)
                }
                if (!finished) null else outputFile.readText(Charsets.UTF_8).removePrefix("\uFEFF")
            }
        } finally {
            outputFile.delete()
        }
    }

    /**
     * Resolve a shell AppID to either a real executable (Win32 Start Menu
     * entries on known folders) or an `AppsFolder` launch id (packaged apps,
     * Control Panel, Settings, Xbox, Store).
     */
    private fun toAppItem(name: String, appId: String): AppItem? {
        val resolved = ShellAppIdResolver.resolve(appId) ?: return null
        val launchPath = if (resolved.isUwp) "shell:AppsFolder\\$appId" else resolved.path
        return AppItem(
            id = "start_" + appId.lowercase().hashCode().toString(16),
            name = name,
            executablePath = launchPath,
            iconPath = launchPath,
            isUwp = resolved.isUwp,
            uwpAppUserModelId = if (resolved.isUwp) appId else null
        )
    }

    private fun displayName(raw: String): String {
        val trimmed = raw.trim()
        val name = if (trimmed.endsWith(".url", true) || trimmed.endsWith(".lnk", true)) {
            trimmed.dropLast(4)
        } else {
            trimmed
        }
        return when (name.lowercase()) {
            "xbox" -> "Xbox"
            else -> name
        }
    }

    // ── Curated system tools ─────────────────────────────────────────────────

    /**
     * A few launchable tools are not Start Menu entries (or need a stable
     * path rather than an AppID). Start Menu entries of the same name do not
     * replace these because they are inserted first.
     */
    private fun scanSystemTools(map: MutableMap<String, AppItem>) {
        val winDir = System.getenv("WINDIR") ?: "C:\\Windows"
        val system32 = "$winDir\\System32"
        val tools = listOf(
            systemApp("File Explorer", "$winDir\\explorer.exe"),
            systemApp("Command Prompt", "$system32\\cmd.exe"),
            systemApp("PowerShell", "$system32\\WindowsPowerShell\\v1.0\\powershell.exe"),
            systemApp("Task Manager", "$system32\\Taskmgr.exe"),
            systemApp("Notepad", "$winDir\\notepad.exe"),
            systemApp("Calculator", "$system32\\calc.exe"),
            systemApp("Paint", "$system32\\mspaint.exe"),
            systemApp("Snipping Tool", "$system32\\SnippingTool.exe"),
            systemApp("Control Panel", "$system32\\control.exe"),
            systemApp(
                "Settings",
                "ms-settings:",
                iconPath = "$winDir\\ImmersiveControlPanel\\SystemSettings.exe"
            ),
            uwpApp("Xbox", "Microsoft.GamingApp_8wekyb3d8bbwe!Microsoft.Xbox.App"),
            uwpApp("Microsoft Store", "Microsoft.WindowsStore_8wekyb3d8bbwe!App")
        )
        tools.filterNotNull().forEach { map.putIfAbsent(it.name.lowercase(), it) }
    }

    private fun systemApp(name: String, path: String, iconPath: String? = null): AppItem? =
        when {
            path == SETTINGS_URI -> AppItem(
                id = "sys_settings",
                name = name,
                executablePath = path,
                iconPath = iconPath?.takeIf { File(it).isFile }
            )
            File(path).isFile -> AppItem(
                id = "sys_" + name.lowercase().replace(' ', '_'),
                name = name,
                executablePath = File(path).absolutePath,
                iconPath = File(path).absolutePath
            )
            else -> null
        }

    private fun uwpApp(name: String, appId: String): AppItem = AppItem(
        id = "uwp_" + appId.lowercase().hashCode().toString(16),
        name = name,
        executablePath = "shell:AppsFolder\\$appId",
        iconPath = "shell:AppsFolder\\$appId",
        isUwp = true,
        uwpAppUserModelId = appId
    )

    // ── Strict fallback (old / blocked PowerShell hosts) ─────────────────────

    /**
     * Only used when `Get-StartApps` yields nothing. The old recursive
     * desktop/registry walk is deliberately gone: this scans two Start Menu
     * levels, skips installer/help folders, and never invents a main exe from
     * an uninstall registry entry.
     */
    private fun scanStartMenuFallback(map: MutableMap<String, AppItem>) {
        val appData = System.getenv("APPDATA")
        val progData = System.getenv("ProgramData")
        val dirs = listOfNotNull(
            appData?.let { File(it, "Microsoft/Windows/Start Menu/Programs") },
            progData?.let { File(it, "Microsoft/Windows/Start Menu/Programs") }
        )
        dirs.forEach { dir ->
            if (!dir.exists() || !dir.isDirectory) return@forEach
            runCatching {
                dir.walkTopDown()
                    .maxDepth(START_MENU_MAX_DEPTH)
                    .filter { it.isFile && it.extension.equals("lnk", true) }
                    .forEach { file ->
                        val name = displayName(file.nameWithoutExtension)
                        if (isNoise(name, file.absolutePath)) return@forEach
                        val item = AppItem(
                            id = "start_" + file.absolutePath.lowercase().hashCode().toString(16),
                            name = name,
                            executablePath = file.absolutePath,
                            iconPath = file.absolutePath
                        )
                        map.putIfAbsent(name.lowercase(), item)
                    }
            }
        }
    }

    // ── Noise rules ──────────────────────────────────────────────────────────

    private fun isNoise(name: String, pathOrId: String): Boolean {
        val lowerName = name.lowercase()
        val lowerPath = pathOrId.lowercase()
        val extension = lowerPath.substringAfterLast('.', "")
        return lowerName in NOISE_EXACT_NAMES ||
            NOISE_NAME_TERMS.any { lowerName.contains(it) } ||
            NOISE_NAME_TERMS.any { lowerPath.contains(it) } ||
            NOISE_PATH_TERMS.any { lowerPath.contains(it) } ||
            extension in NON_APP_EXTENSIONS
    }
}

/**
 * Turns a `Get-StartApps` AppID into something `AppLauncher` can start.
 *
 * AppIDs come in four shapes: packaged/UWP ids (`Name!App`), shell namespace
 * ids (`Microsoft.Windows.ControlPanel`), known-folder paths
 * (`{GUID}\Vendor\App.exe`) and plain executable paths.
 */
private object ShellAppIdResolver {

    data class Launch(val path: String, val isUwp: Boolean)

    fun resolve(appId: String): Launch? = when {
        // Packaged apps and shell-owned entries (Settings, Control Panel,
        // Explorer, Store, Xbox, auto-generated Start entries).
        appId.contains('!') || appId.startsWith("Microsoft.", true) ||
            appId.startsWith("windows.", true) -> Launch(appId, isUwp = true)
        appId.startsWith("file:///", true) -> fileUriLaunch(appId)
        appId.startsWith("{") -> knownFolderLaunch(appId)
        appId.contains('\\') || appId.contains('/') -> executable(appId)
        // A simple shell id (e.g. Adobe.CreativeCloud) is launchable through
        // the AppsFolder namespace, same as a packaged app.
        else -> Launch(appId, isUwp = true)
    }

    private fun fileUriLaunch(appId: String): Launch? =
        runCatching { java.net.URI(appId).path }.getOrNull()
            ?.removePrefix("/")
            ?.let(::executable)

    private fun knownFolderLaunch(appId: String): Launch? {
        val folderId = appId.substringBefore('}') + "}"
        val rest = appId.substringAfter("}\\", missingDelimiterValue = "")
        val root = knownFolder(folderId)
        return if (root != null && rest.isNotBlank()) {
            executable(File(root, rest).absolutePath)
        } else {
            null
        }
    }

    private fun executable(path: String): Launch? =
        File(path)
            .takeIf { it.isFile && it.extension.equals("exe", ignoreCase = true) }
            ?.let { Launch(it.absolutePath, isUwp = false) }

    private fun knownFolder(id: String): String? = when (id) {
        "{6D809377-6AF0-444B-8957-A3773F02200E}" -> System.getenv("ProgramFiles") ?: "C:\\Program Files"
        "{7C5A40EF-A0FB-4BFC-874A-C0F2E0B9FA8E}" ->
            System.getenv("ProgramFiles(x86)") ?: "C:\\Program Files (x86)"
        "{1AC14E77-02E7-4E5D-B744-2EB1AE5198B7}" ->
            (System.getenv("SystemRoot") ?: "C:\\Windows") + "\\System32"
        "{D65231B0-B2F1-4857-A4CE-A8E7C6EA7D27}" ->
            (System.getenv("SystemRoot") ?: "C:\\Windows") + "\\SysWOW64"
        "{F38BF404-1D43-42F2-9305-67DE0B28FC23}" ->
            System.getenv("SystemRoot") ?: "C:\\Windows"
        else -> null
    }
}
