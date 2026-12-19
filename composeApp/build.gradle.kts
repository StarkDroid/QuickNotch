import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.detekt)
}

detekt {
    toolVersion = libs.versions.detekt.get()
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    baseline = file("$rootDir/config/detekt/baseline.xml")
    source.setFrom(
        files(
            "$projectDir/src/commonMain/kotlin",
            "$projectDir/src/desktopMain/kotlin"
        )
    )
}

fun git(vararg args: String): String? = runCatching {
    providers.exec {
        workingDir(rootProject.projectDir)
        commandLine(listOf("git") + args)
    }.standardOutput.asText.get().trim()
}.getOrNull()?.takeIf { it.isNotEmpty() }

val publishedVersion: String = runCatching {
    Regex("\"latest\"\\s*:\\s*\"([^\"]+)\"")
        .find(rootProject.file("web/src/lib/data/changelog.json").readText())
        ?.groupValues
        ?.get(1)
}.getOrNull()?.takeIf { it.isNotBlank() }
    ?: git("describe", "--tags", "--abbrev=0")?.removePrefix("v")?.substringBefore('-')
    ?: "0.0.0"

val requestedVersion = providers.gradleProperty("appVersion").orNull
version = requestedVersion ?: publishedVersion
val appVersion = requestedVersion ?: run {
    val stamp = listOfNotNull(
        git("rev-parse", "--short=7", "HEAD"),
        "dirty".takeIf { git("status", "--porcelain", "--untracked-files=normal") != null }
    ).joinToString(".")
    if (stamp.isEmpty()) "$publishedVersion-dev" else "$publishedVersion-dev+$stamp"
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}

fun oauthSetting(property: String, environment: String): String =
    (providers.gradleProperty(property).orNull
        ?: providers.environmentVariable(environment).orNull
        ?: localProperties.getProperty(property))
        .orEmpty()
        .trim()

val googleClientId: String = oauthSetting("googleClientId", "QUICKNOTCH_GOOGLE_CLIENT_ID")
val googleClientSecret: String = oauthSetting("googleClientSecret", "QUICKNOTCH_GOOGLE_CLIENT_SECRET")

val generateAppVersion by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/appVersion")
    val current = appVersion
    inputs.property("version", current)
    outputs.dir(outputDir)
    doLast {
        val packageDir = outputDir.get().asFile.resolve("com/starkdroid/quicknotch")
        packageDir.mkdirs()
        packageDir.resolve("AppVersion.kt").writeText(
            """
            package com.starkdroid.quicknotch

            /**
             * The version this binary was built as. Injected by the
             * `generateAppVersion` Gradle task; never edit by hand.
             */
            internal object AppVersion {
                const val VERSION: String = "$current"
            }
            """.trimIndent() + "\n"
        )
    }
}

val generateOAuthConfig by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/oauthConfig")
    val clientId = googleClientId
    val clientSecret = googleClientSecret
    inputs.property("clientId", clientId)
    inputs.property("clientSecret", clientSecret)
    outputs.dir(outputDir)
    outputs.cacheIf { false }
    doLast {
        fun literal(value: String): String = value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("$", "\\$")
        val packageDir = outputDir.get().asFile.resolve("com/starkdroid/quicknotch")
        packageDir.mkdirs()
        packageDir.resolve("OAuthConfig.kt").writeText(
            """
            package com.starkdroid.quicknotch

            /**
             * The Google OAuth client this binary signs in with. Injected by the
             * `generateOAuthConfig` Gradle task; never edit by hand. The client id
             * is public, the secret comes from the build environment and is not
             * in the repository.
             */
            internal object OAuthConfig {
                const val CLIENT_ID: String = "${literal(clientId)}"
                const val CLIENT_SECRET: String = "${literal(clientSecret)}"
            }
            """.trimIndent() + "\n"
        )
    }
}

val hostOsName = System.getProperty("os.name").lowercase()
val hostIsMac = hostOsName.contains("mac") || hostOsName.contentEquals("darwin")
val hostIsWindows = hostOsName.contains("windows")

kotlin {
    jvm("desktop")

    sourceSets {
        val desktopMain by getting

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.cio)
            implementation(libs.kotlinx.datetime)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.jna)
            implementation(libs.jna.platform)
            implementation(libs.sqlite.jdbc)
            runtimeOnly(libs.slf4j.nop)
        }
    }
}

kotlin.sourceSets.getByName("desktopMain").kotlin.srcDir(layout.buildDirectory.dir("generated/appVersion"))
kotlin.sourceSets.getByName("desktopMain").kotlin.srcDir(layout.buildDirectory.dir("generated/oauthConfig"))
tasks.matching { it.name.startsWith("compileKotlin") }.configureEach {
    dependsOn(generateAppVersion)
    dependsOn(generateOAuthConfig)
}

val syncWindowsBridge by tasks.registering(Copy::class) {
    from("native/windows")
    into("src/desktopMain/resources/windows")
}

val packageInnoInstaller by tasks.registering {
    group = "compose desktop"
    description = "Builds the Inno Setup bootstrapper EXE around the jpackage MSI."
    dependsOn("packageMsi", generateAppVersion)
    onlyIf { hostIsWindows }

    val msi = layout.buildDirectory.file("compose/binaries/main/msi/QuickNotch-$version.msi")
    val outputDir = layout.buildDirectory.dir("compose/binaries/main/inno")
    val script = project.file("installer/quicknotch.iss")
    val license = project.file("../LICENSE")
    val icon = project.file("quicknotch.ico")
    inputs.file(msi)
    inputs.file(script)
    inputs.file(license)
    inputs.file(icon)
    outputs.dir(outputDir)

    doLast {
        val iscc = listOf(
            "C:\\Program Files (x86)\\Inno Setup 6\\ISCC.exe",
            "C:\\Program Files\\Inno Setup 6\\ISCC.exe"
        ).map(::File).firstOrNull { it.isFile }
            ?: throw GradleException(
                "Inno Setup 6 (ISCC.exe) is required for the Windows installer. " +
                    "Install it, or run packageMsi for the MSI only."
            )
        val out = outputDir.get().asFile
        out.mkdirs()
        project.exec {
            commandLine(
                iscc.absolutePath,
                "/DMyAppVersion=$version",
                "/DMyMsi=${msi.get().asFile.absolutePath}",
                "/DMyOutputDir=${out.absolutePath}",
                "/DMyLicense=${license.absolutePath}",
                "/DMyIcon=${icon.absolutePath}",
                script.absolutePath
            )
        }
    }
}

tasks.matching { it.name == "packageDistributionForCurrentOS" }.configureEach {
    dependsOn(packageInnoInstaller)
}
val compileMacNowPlayingBridge by tasks.registering(Exec::class) {
    onlyIf { hostIsMac }
    doFirst {
        project.file("src/desktopMain/resources/macos").mkdirs()
    }
    workingDir = project.file("native/macos")
    commandLine(
        "cc",
        "-O2",
        "-mmacosx-version-min=12.0",
        "-fobjc-arc",
        "-framework", "Foundation",
        "nowplaying_bridge.m",
        "-o", project.file("src/desktopMain/resources/macos/nowplaying-bridge")
    )
}

val compileMacBtWatchBridge by tasks.registering(Exec::class) {
    onlyIf { hostIsMac }
    doFirst {
        project.file("src/desktopMain/resources/macos").mkdirs()
    }
    workingDir = project.file("native/macos")
    commandLine(
        "cc",
        "-O2",
        "-mmacosx-version-min=12.0",
        "-fobjc-arc",
        "-framework", "Foundation",
        "-framework", "CoreAudio",
        "btwatch_bridge.m",
        "-o", project.file("src/desktopMain/resources/macos/btwatch-bridge")
    )
}

val compileMacPassthroughBridge by tasks.registering(Exec::class) {
    onlyIf { hostIsMac }
    doFirst {
        project.file("src/desktopMain/resources/macos").mkdirs()
    }
    workingDir = project.file("native/macos")
    commandLine(
        "cc",
        "-O2",
        "-mmacosx-version-min=12.0",
        "-fobjc-arc",
        "-dynamiclib",
        "-framework", "Foundation",
        "-framework", "AppKit",
        "-framework", "QuartzCore",
        "-framework", "UserNotifications",
        "passthrough_bridge.m",
        "-o", project.file("src/desktopMain/resources/macos/passthrough-bridge.dylib")
    )
}

val compileMacArtworkBridge by tasks.registering(Exec::class) {
    onlyIf { hostIsMac }
    doFirst {
        project.file("src/desktopMain/resources/macos").mkdirs()
    }
    workingDir = project.file("native/macos")
    commandLine(
        "cc",
        "-O2",
        "-mmacosx-version-min=12.0",
        "-fobjc-arc",
        "-dynamiclib",
        "-framework", "Foundation",
        "artwork_bridge.m",
        "-o", project.file("src/desktopMain/resources/macos/artwork-bridge.dylib")
    )
}
val syncMacArtworkDriver by tasks.registering(Copy::class) {
    from("native/macos") {
        include("artwork-driver.pl")
    }
    into("src/desktopMain/resources/macos")
}

val compileMacGameWatchBridge by tasks.registering(Exec::class) {
    onlyIf { hostIsMac }
    doFirst {
        project.file("src/desktopMain/resources/macos").mkdirs()
    }
    workingDir = project.file("native/macos")
    commandLine(
        "cc",
        "-O2",
        "-mmacosx-version-min=12.0",
        "-fobjc-arc",
        "-dynamiclib",
        "-framework", "Foundation",
        "-framework", "AppKit",
        "-framework", "CoreGraphics",
        "gamewatch_bridge.m",
        "-o", project.file("src/desktopMain/resources/macos/gamewatch-bridge.dylib")
    )
}

val bridgeBuildTasks = listOf(
    syncWindowsBridge, compileMacNowPlayingBridge, compileMacBtWatchBridge,
    compileMacPassthroughBridge, compileMacArtworkBridge, compileMacGameWatchBridge, syncMacArtworkDriver
)
tasks.named("desktopJar") { dependsOn(bridgeBuildTasks) }
tasks.named("desktopProcessResources") { dependsOn(bridgeBuildTasks) }

if (hostIsMac) {
    tasks.matching { it.name == "run" }.configureEach {
        (this as JavaExec).doFirst {
            args("-ApplePersistenceIgnoreStateQuietly", "YES")
        }
    }
}

tasks.matching { it.name == "run" }.configureEach {
    (this as JavaExec).doFirst {
        environment("QUICKNOTCH_DEV_RUN", "1")
    }
}

compose.resources {
    packageOfResClass = "com.starkdroid.quicknotch.generated.resources"
}

compose.desktop {
    application {
        mainClass = "com.starkdroid.quicknotch.MainKt"

        jvmArgs += listOf("--add-opens", "java.desktop/java.awt=ALL-UNNAMED")
        if (hostIsMac) {
            jvmArgs += listOf(
                "--add-opens", "java.desktop/sun.lwawt=ALL-UNNAMED",
                "--add-opens", "java.desktop/sun.lwawt.macosx=ALL-UNNAMED"
            )
        }
        if (hostIsWindows) {
            jvmArgs += listOf("--add-opens", "java.desktop/sun.awt.windows=ALL-UNNAMED")
        }


        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Dmg)
            packageName = "QuickNotch"
            vendor = "VelocityApps"
            packageVersion = project.version.toString()
            description = "Floating notch and dock app launcher for Windows and macOS"
            copyright = "© 2026 VelocityApps. All rights reserved."
            windows {
                iconFile.set(project.file("quicknotch.ico"))
                upgradeUuid = "8e97f012-3a5c-4f8e-9d22-b2d99d3e8e1a"
                dirChooser = true
                menuGroup = "QuickNotch"
                shortcut = true
                menu = true
            }
            macOS {
                iconFile.set(project.file("quicknotch.icns"))
                bundleID = "com.starkdroid.quicknotch"
                dockName = "QuickNotch"
                appCategory = "public.app-category.utilities"
            }

            buildTypes.release.proguard {
                isEnabled = false
            }
        }
    }
}

configurations.all {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.skiko") {
            useVersion(libs.versions.skiko.get())
            because("macOS hardware rendering requires the fixed Metal backend")
        }
    }
}
