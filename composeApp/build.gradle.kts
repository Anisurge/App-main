import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.gradle.api.tasks.bundling.Zip
import java.io.File
import java.util.Properties

val keystorePropertiesFile = rootProject.file("key.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(keystorePropertiesFile.inputStream())
}

val localEnvFile = rootProject.file(".env.local")
val localEnvProperties = Properties()
if (localEnvFile.exists()) {
    localEnvProperties.load(localEnvFile.inputStream())
}

fun envOrProperty(name: String, defaultValue: String = ""): String {
    val gradleKey = name.lowercase().split('_').let { parts ->
        parts.first() + parts.drop(1).joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }
    }
    return project.findProperty(gradleKey)?.toString()
        ?: System.getenv(name)
        ?: localEnvProperties.getProperty(name)
        ?: defaultValue
}

val appVersionName = project.findProperty("appVersion")?.toString() ?: libs.versions.app.version.get()
val appBuildNum = project.findProperty("appBuildNumber")?.toString()?.toIntOrNull() ?: libs.versions.app.buildNumber.get().toInt()
val crashReporterUrl = envOrProperty("CRASH_REPORTER_URL")
val crashReporterAppName = envOrProperty("CRASH_REPORTER_APP_NAME", "AniSurge")
val crashReporterApiKey = envOrProperty("CRASH_REPORTER_API_KEY")
val discordClientId = envOrProperty("DISCORD_CLIENT_ID")
val discordLargeImageKey = envOrProperty("DISCORD_LARGE_IMAGE_KEY", "logo")
val discordSmallImageKey = envOrProperty("DISCORD_SMALL_IMAGE_KEY", "play")
val releaseStoreFile = keystoreProperties.getProperty("storeFile")?.takeIf { it.isNotBlank() }?.let { file(it) }
val hasReleaseSigningConfig = listOf("keyAlias", "keyPassword", "storePassword")
    .all { !keystoreProperties.getProperty(it).isNullOrBlank() } && releaseStoreFile?.exists() == true

// Sanitize version for installers (e.g., "0.9.9-20260316" -> "0.9.9")
val numericVersion = appVersionName.split("-")[0].split("+")[0]
// Ensure it has 3 parts for Windows (e.g., "0.9" -> "0.9.0")
val windowsVersion = numericVersion.split(".").let {
    when (it.size) {
        1 -> "${it[0]}.0.0"
        2 -> "${it[0]}.${it[1]}.0"
        3 -> "${it[0]}.${it[1]}.${it[2]}"
        else -> "${it[0]}.${it[1]}.${it[2]}" // Take first 3
    }
}
// Linux RPM version (no dashes, dots only)
val linuxVersion = appVersionName.replace("-", ".")

// macOS DMG version: jpackage requires MAJOR > 0, so remap 0.x.y → 1.x.y
val macosVersion = numericVersion.split(".").let {
    val major = it[0].toIntOrNull() ?: 0
    val adjustedMajor = if (major == 0) 1 else major
    when (it.size) {
        1 -> "$adjustedMajor.0.0"
        2 -> "$adjustedMajor.${it[1]}.0"
        3 -> "$adjustedMajor.${it[1]}.${it[2]}"
        else -> "$adjustedMajor.${it[1]}.${it[2]}"
    }
}

// nav 2.9.0 → savedstate 1.3.6 → compose.ui:1.10.1 → skiko-awt:0.9.37.4 (JVM JAR)
// compose.desktop.currentOs:1.8.0 pins skiko-awt-runtime-linux-x64:0.8.18 (native .so)
// The 0.8.18 .so lacks glFlush() → UnsatisfiedLinkError at runtime.
// Force ALL skiko artifacts to the version the JVM JAR already resolved to.
configurations.all {
    resolutionStrategy {
        force("com.squareup.okhttp3:okhttp:${libs.versions.okhttp.get()}")
        force("com.squareup.okhttp3:okhttp-sse:${libs.versions.okhttp.get()}")
        eachDependency {
            if (requested.group == "org.jetbrains.skiko") {
                useVersion("0.9.37.4")
                because("Align Skiko native runtime with JVM JAR version resolved by compose.ui:1.10.1")
            }
            if (requested.group == "com.squareup.okhttp3" && requested.name.startsWith("okhttp")) {
                useVersion(libs.versions.okhttp.get())
                because("Align OkHttp artifacts to a single version")
            }
        }
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kmpAppIconGenerator)
    alias(libs.plugins.buildConfig)
    alias(libs.plugins.googleServices)
}

kotlin {
    androidTarget()
    jvm("desktop")

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    // iOS targets are prepared but require commonMain JVM refactoring first.
    // See iosMain/ stubs and .github/workflows/build-release.yml for CI setup.
    // iosArm64()
    // iosSimulatorArm64()

    jvmToolchain(21)

    sourceSets {
        val desktopMain by getting

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            // Ktor HTTP client
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.websockets)
            // DataStore for session persistence
            implementation(libs.datastore.preferences.core)
            // Image loading
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
            // Date/time
            implementation(libs.kotlinx.datetime)
            // Glassmorphism blur
            implementation(libs.haze)
            // FileKit (cross-platform native folder picker)
            implementation(libs.filekit.dialogs.compose)
            // Okio (path support for DataStore)
            implementation(libs.okio)
            // Lightweight HTML parsing (ASX pipelines / scrapers)
            implementation("org.jsoup:jsoup:1.19.1")
            // NOTE: CloudStream/Aniyomi extension runtimes and their heavy transitive
            // deps (Rhino, Jackson, NewPipeExtractor, TMDB, cryptography, …) were removed
            // to cut desktop package size. Only Anisurge `.asx` packs remain.
        }

        androidMain.dependencies {
            implementation(libs.apng.core)
            implementation(libs.coil.gif)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.biometric)
            implementation(libs.androidx.lifecycle.process)
            implementation("androidx.fragment:fragment:1.8.9")
            implementation(libs.backdrop)
            implementation(libs.kyant.shapes)
            implementation(libs.okhttp.core)
            implementation(libs.okhttp.sse)
            implementation(libs.kotlinx.coroutines.android)
            implementation("androidx.browser:browser:1.8.0")
            // Native libmpv for Android (has ASS support via libass)
            implementation("dev.jdtech.mpv:libmpv:0.5.1")
            implementation("net.java.dev.jna:jna:5.14.0@aar")

            // MediaSession for earphone/headphone media button support
            implementation(libs.androidx.media3.session)
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.exoplayer.hls)
            implementation(libs.androidx.media3.ui)
            implementation(libs.androidx.media3.transformer)
            implementation(libs.rxffmpeg)

            // Google Cast (Chromecast / Cast TVs) — stream URL casting, not iframe
            implementation(libs.play.services.cast.framework)
            implementation(libs.androidx.mediarouter)
            // MediaRouteChooserDialog extends AppCompatDialog
            implementation("androidx.appcompat:appcompat:1.7.0")

            // SAF Document access
            implementation("androidx.documentfile:documentfile:1.0.1")

            // QR generation and scanning for Android TV pairing
            implementation(libs.zxing.core)
            implementation(libs.zxing.android.embedded)
            // CloudStream AAR removed — ASX-only extensions.
        }

        desktopMain.dependencies {
            implementation(libs.apng.core)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            // QR generation (2FA setup + pairing)
            implementation(libs.zxing.core)
            // JNA for getting AWT canvas WID for MPV playback
            implementation(libs.jna)

            // JNativeHook for cross-platform global media keys (earphone play/pause)
            implementation(libs.jnativehook)
            // D-Bus is Linux-only. The native transport requires libc which crashes on Windows.
            if (System.getProperty("os.name").lowercase().contains("linux")) {
                implementation(libs.dbus.java)
            } else {
                compileOnly(libs.dbus.java)
            }
            // JAVE: only ship FFmpeg native for the *target* OS (jave-all-deps pulls
            // win32+win64+linux*+osx ≈ 190MB into every package).
            implementation("ws.schild:jave-core:3.5.0")
            val osName = System.getProperty("os.name").lowercase()
            val osArch = System.getProperty("os.arch").lowercase()
            val packagingWindows = gradle.startParameter.taskNames.any {
                it.contains("WindowsPortable", ignoreCase = true) ||
                    it.contains("packageMsi", ignoreCase = true) ||
                    it.contains("packageExe", ignoreCase = true)
            }
            when {
                packagingWindows || osName.contains("win") ->
                    implementation("ws.schild:jave-nativebin-win64:3.5.0")
                osName.contains("mac") || osName.contains("darwin") -> {
                    if (osArch.contains("aarch64") || osArch.contains("arm")) {
                        implementation("ws.schild:jave-nativebin-osxm1:3.5.0")
                    } else {
                        implementation("ws.schild:jave-nativebin-osx64:3.5.0")
                    }
                }
                else -> implementation("ws.schild:jave-nativebin-linux64:3.5.0")
            }
            // CloudStream JVM host removed — ASX-only extensions.
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

afterEvaluate {
    // Firebase Cloud Messaging (phone flavor only)
    val phoneConfigs = listOf(
        "phoneImplementation",
        "phoneDebugImplementation",
        "phoneReleaseImplementation"
    )
    phoneConfigs
        .filter { configurations.findByName(it) != null }
        .forEach { configName ->
            dependencies.add(configName, "com.google.firebase:firebase-messaging:24.1.0")
        }
}

buildConfig {
    packageName("com.r3ap3redit.anisurgex")
    buildConfigField("APP_VERSION", appVersionName)
    buildConfigField("APP_BUILD_NUMBER", appBuildNum)
    buildConfigField("CRASH_REPORTER_URL", crashReporterUrl)
    buildConfigField("CRASH_REPORTER_APP_NAME", crashReporterAppName)
    buildConfigField("CRASH_REPORTER_API_KEY", crashReporterApiKey)
    buildConfigField("DISCORD_CLIENT_ID", discordClientId)
    buildConfigField("DISCORD_LARGE_IMAGE_KEY", discordLargeImageKey)
    buildConfigField("DISCORD_SMALL_IMAGE_KEY", discordSmallImageKey)
}

android {
    namespace = "com.r3ap3redit.anisurgex"
    base.archivesName.set("anisurgex")
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    // Configure JVM target for Android
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Kotlin target options can also be here if using the newest KMP + AGP
    // but we'll stick to the androidTarget() registration above.

    defaultConfig {
        applicationId = "com.r3ap3redit.anisurgex"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appBuildNum
        versionName = appVersionName
        manifestPlaceholders["appLabel"] = "AniSurgeX"
        manifestPlaceholders["forceTvUi"] = "false"
        manifestPlaceholders["activityOrientation"] = "unspecified"
    }

    flavorDimensions += "device"
    productFlavors {
        create("phone") {
            dimension = "device"
        }
        create("tv") {
            dimension = "device"
            applicationIdSuffix = ".tv"
            versionNameSuffix = "-tv"
            manifestPlaceholders["appLabel"] = "AniSurgeX TV"
            manifestPlaceholders["forceTvUi"] = "true"
            manifestPlaceholders["activityOrientation"] = "landscape"
        }
    }

    sourceSets.getByName("phone").manifest.srcFile(
        "src/androidPhoneMain/AndroidManifest.xml"
    )

    buildFeatures {
        compose = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    signingConfigs {
        create("release") {
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
            storeFile = releaseStoreFile
            storePassword = keystoreProperties.getProperty("storePassword")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            signingConfig = if (hasReleaseSigningConfig) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    applicationVariants.all {
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.ApkVariantOutputImpl
            output.outputFileName = output.outputFileName.replace("composeApp-", "anisurgex-")
        }
    }
}

val androidPermissionNamespace = "http://schemas.android.com/apk/res/android"

tasks.register("checkAndroidForegroundServicePermissions") {
    group = "verification"
    description = "Verifies Android foreground service declarations have matching manifest permissions."

    val manifestFile = layout.projectDirectory.file("src/androidMain/AndroidManifest.xml")
    inputs.file(manifestFile)

    doLast {
        val manifest = manifestFile.asFile
        val document = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder().parse(manifest)

        val declaredPermissions = mutableSetOf<String>()
        val permissionNodes = document.getElementsByTagName("uses-permission")
        for (i in 0 until permissionNodes.length) {
            val node = permissionNodes.item(i) as org.w3c.dom.Element
            val name = node.getAttributeNS(androidPermissionNamespace, "name")
            if (name.isNotBlank()) declaredPermissions += name
        }

        val typePermissions = mapOf(
            "camera" to "android.permission.FOREGROUND_SERVICE_CAMERA",
            "connectedDevice" to "android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE",
            "dataSync" to "android.permission.FOREGROUND_SERVICE_DATA_SYNC",
            "health" to "android.permission.FOREGROUND_SERVICE_HEALTH",
            "location" to "android.permission.FOREGROUND_SERVICE_LOCATION",
            "mediaPlayback" to "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            "mediaProjection" to "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION",
            "microphone" to "android.permission.FOREGROUND_SERVICE_MICROPHONE",
            "phoneCall" to "android.permission.FOREGROUND_SERVICE_PHONE_CALL",
            "remoteMessaging" to "android.permission.FOREGROUND_SERVICE_REMOTE_MESSAGING",
            "specialUse" to "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
            "systemExempted" to "android.permission.FOREGROUND_SERVICE_SYSTEM_EXEMPTED",
        )

        val requiredPermissions = mutableSetOf<String>()
        val serviceNodes = document.getElementsByTagName("service")
        for (i in 0 until serviceNodes.length) {
            val service = serviceNodes.item(i) as org.w3c.dom.Element
            val typeValue = service.getAttributeNS(androidPermissionNamespace, "foregroundServiceType")
            if (typeValue.isBlank() || typeValue == "none") continue

            requiredPermissions += "android.permission.FOREGROUND_SERVICE"
            typeValue.split('|')
                .map { it.trim() }
                .filter { it.isNotBlank() && it != "none" && it != "shortService" }
                .forEach { type ->
                    val permission = typePermissions[type]
                        ?: error("Unknown foregroundServiceType '$type' in ${manifest.relativeTo(projectDir)}. Update checkAndroidForegroundServicePermissions if this is a valid new Android type.")
                    requiredPermissions += permission
                }
        }

        val missingPermissions = requiredPermissions - declaredPermissions
        check(missingPermissions.isEmpty()) {
            "AndroidManifest.xml is missing foreground service permission(s): ${missingPermissions.sorted().joinToString(", ")}"
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("checkAndroidForegroundServicePermissions")
}

val googleServicesJsonCandidates = listOf(
    project.file("src/phone/debug/google-services.json"),
    project.file("src/debug/phone/google-services.json"),
    project.file("src/phone/google-services.json"),
    project.file("src/debug/google-services.json"),
    project.file("google-services.json")
)
val hasGoogleServicesJson = googleServicesJsonCandidates.any { it.isFile }

// TV flavor does not use Firebase notifications. Phone builds use Firebase only when
// a private google-services.json is available, so local/open-source builds still compile.
tasks.matching { it.name.endsWith("GoogleServices") }.configureEach {
    val isTvVariant = name.startsWith("processTv")
    enabled = !isTvVariant && hasGoogleServicesJson
}

compose {
    resources {
        packageOfResClass = "anisurge.composeapp.generated.resources"
    }
}

compose.desktop {
    application {
        mainClass = "com.r3ap3redit.anisurgex.MainKt"

        // Use Java 21 toolchain for running the application
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
        }.get().metadata.installationPath.asFile.absolutePath

        jvmArgs += listOf(
            "--add-opens=jdk.security.auth/com.sun.security.auth.module=ALL-UNNAMED",
            "--add-exports=jdk.security.auth/com.sun.security.auth.module=ALL-UNNAMED",
            "-Dfile.encoding=UTF-8"
        )

        nativeDistributions {
            // Compose registers AppImage when the `linux { }` DSL runs — even on macOS CI hosts.
            // Gate formats AND platform blocks by host OS (see compose-multiplatform #3814).
            val hostOs = System.getProperty("os.name").lowercase()
            val onMac = "mac" in hostOs || "darwin" in hostOs
            val onLinux = "linux" in hostOs
            val onWindows = "win" in hostOs

            when {
                onMac -> targetFormats(TargetFormat.Dmg)
                onLinux -> targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.AppImage)
                onWindows -> targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            }

            packageName = "AniSurgeX"
            packageVersion = appVersionName
            description = "AniSurgeX — Multi-Platform Edition"
            copyright = "© 2026 AniSurge"
            vendor = "AniSurge"

            modules("jdk.security.auth", "jdk.crypto.ec", "java.desktop", "jdk.unsupported")

            if (onLinux) {
                linux {
                    iconFile.set(project.file("src/desktopMain/resources/logo.png"))
                    packageVersion = "${appVersionName.replace("-", ".")}.$appBuildNum"
                    shortcut = true
                    appCategory = "AudioVideo;Video;X-Entertainment;"
                    // Desktop playback requires libmpv (Fedora: mpv-libs; Debian: libmpv2).
                    // jpackage does not always map these into Requires:/Depends: cleanly across
                    // distros, so document in native/README.txt and surface a runtime install
                    // hint when libmpv cannot be loaded (see LibMpv / VideoPlayerSurface).
                }
            }

            if (onWindows) {
                windows {
                    iconFile.set(project.file("src/desktopMain/resources/logo.ico"))
                    packageVersion = windowsVersion
                    msiPackageVersion = windowsVersion
                    exePackageVersion = windowsVersion
                    // Per-user install avoids MSI 2318 ("file does not exist") when users lack admin rights.
                    perUserInstall = true
                    upgradeUuid = "d7e9b1a0-3f2d-4e9b-8a1c-5d6e7f8a9b0c"
                    shortcut = true
                    menu = true
                    menuGroup = "AniSurgeX"
                }
            }

            if (onMac) {
                macOS {
                    iconFile.set(project.file("src/desktopMain/resources/logo.icns"))
                    packageVersion = macosVersion
                    bundleID = "com.r3ap3redit.anisurgex"
                }
            }
        }
    }
}

tasks.register<Zip>("createPortableZip") {
    val osName = System.getProperty("os.name").lowercase()
    val platform = when {
        osName.contains("win") -> "windows"
        osName.contains("linux") -> "linux"
        osName.contains("mac") -> "macos"
        else -> "portable"
    }

    group = "compose desktop"
    description = "Creates a portable zip of the application"
    from("build/compose/binaries/main/app")
    archiveFileName.set("AniSurgeX-${appVersionName}.${appBuildNum}-${platform}-portable.zip")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
    dependsOn("createDistributable")
    // Ensure this runs after other packaging tasks if they are in the graph to avoid implicit dependency warnings
    mustRunAfter(tasks.matching { it.name.startsWith("package") })
}

// ── Windows portable zip from any host (Fedora/Linux CI with Wine optional) ──
// jpackage packageExe only works on Windows. This task rebuilds a runnable
// Windows layout: Temurin JRE windows-x64 + skiko windows runtime + app jars
// + mpv-2.dll at the zip root. Output matches createPortableZip naming.
val skikoVersionForWindows = "0.9.37.4"
val windowsJreVersion = "21.0.11_10"
val windowsJreUrl =
    "https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.11%2B10/OpenJDK21U-jre_x64_windows_hotspot_21.0.11_10.zip"
val skikoWindowsUrl =
    "https://repo1.maven.org/maven2/org/jetbrains/skiko/skiko-awt-runtime-windows-x64/$skikoVersionForWindows/skiko-awt-runtime-windows-x64-$skikoVersionForWindows.jar"

tasks.register("createWindowsPortableZip") {
    group = "compose desktop"
    description =
        "Cross-compile a Windows portable zip (JRE + skiko-windows + mpv-2.dll). Works on Linux/macOS hosts."

    dependsOn("createDistributable")

    val versionName = appVersionName
    val buildNum = appBuildNum
    val cacheDir = layout.buildDirectory.dir("windows-portable-cache")
    val stageDir = layout.buildDirectory.dir("compose/binaries/main/windows-portable/AniSurgeX")
    val distDir = layout.buildDirectory.dir("distributions")
    val zipName = "AniSurgeX-${versionName}.${buildNum}-windows-portable.zip"
    val mpvDll = project.file("src/desktopMain/resources/native/mpv-2.dll")
    val linuxAppJars = layout.buildDirectory.dir("compose/binaries/main/app/AniSurgeX/lib/app")

    inputs.dir(linuxAppJars)
    inputs.file(mpvDll).optional()
    outputs.file(distDir.map { it.file(zipName) })

    doLast {
        require(mpvDll.exists()) {
            "Missing $mpvDll — download libmpv Windows build (mpv-2.dll) into " +
                "composeApp/src/desktopMain/resources/native/ (see native/README.txt)"
        }

        val cache = cacheDir.get().asFile.also { it.mkdirs() }
        val jreZip = cache.resolve("OpenJDK21U-jre_x64_windows_hotspot_${windowsJreVersion}.zip")
        val skikoJar = cache.resolve("skiko-awt-runtime-windows-x64-$skikoVersionForWindows.jar")

        fun download(url: String, dest: File) {
            if (dest.exists() && dest.length() > 1_000_000L) {
                println("[createWindowsPortableZip] using cached ${dest.name}")
                return
            }
            println("[createWindowsPortableZip] downloading $url")
            dest.parentFile.mkdirs()
            ant.invokeMethod(
                "get",
                mapOf(
                    "src" to url,
                    "dest" to dest,
                    "skipexisting" to false,
                ),
            )
            require(dest.exists() && dest.length() > 0L) { "Download failed: $url → $dest" }
        }

        download(windowsJreUrl, jreZip)
        download(skikoWindowsUrl, skikoJar)

        val stage = stageDir.get().asFile
        delete(stage)
        stage.mkdirs()
        val appDir = stage.resolve("app").also { it.mkdirs() }
        val runtimeDir = stage.resolve("runtime")

        // Unpack Windows JRE (zip root is jdk-21.0.11+10-jre or similar).
        // Temurin ships read-only CDS archives (classes.jsa); wipe first so re-runs
        // do not hit "Permission denied" when Gradle copy tries to overwrite them.
        val jreUnpacked = cache.resolve("jre-unpacked")
        if (jreUnpacked.exists()) {
            jreUnpacked.walkBottomUp().forEach { f ->
                f.setWritable(true)
                f.delete()
            }
        }
        jreUnpacked.mkdirs()
        copy {
            from(zipTree(jreZip))
            into(jreUnpacked)
            // Ensure we can re-copy/delete on subsequent builds
            fileMode = "0644".toInt(8)
            dirMode = "0755".toInt(8)
        }
        // Force user write on everything (CDS .jsa comes read-only from the zip)
        jreUnpacked.walkTopDown().forEach { it.setWritable(true) }

        val unpackedRoot = jreUnpacked.walkTopDown()
            .firstOrNull { it.isDirectory && it.resolve("bin/java.exe").exists() }
            ?: error("Could not find bin/java.exe inside Windows JRE zip")
        copy {
            from(unpackedRoot)
            into(runtimeDir)
            fileMode = "0644".toInt(8)
            dirMode = "0755".toInt(8)
        }
        runtimeDir.walkTopDown().forEach { it.setWritable(true) }

        // App jars from current-OS createDistributable, swap Skiko native runtime
        val excludeName = listOf(
            "skiko-awt-runtime-linux",
            "skiko-awt-runtime-macos",
            "libskiko-linux",
            "libskiko-macos",
            "dbus-java-transport-native-unixsocket",
            "AniSurgeX.cfg", // rewritten below
        )
        copy {
            from(linuxAppJars) {
                exclude { el ->
                    val n = el.file.name
                    excludeName.any { n.contains(it) } ||
                        n.endsWith(".so") ||
                        n.endsWith(".dylib")
                }
            }
            into(appDir)
        }
        copy {
            from(skikoJar)
            into(appDir)
            rename { "skiko-awt-runtime-windows-x64-$skikoVersionForWindows.jar" }
        }
        // jpackage extracts native skiko next to jars and sets -Dskiko.library.path=$APPDIR.
        // Without the .dll (and icudtl.dat) on disk, Windows fails with:
        //   UnsatisfiedLinkError: Can't load library: ...\app\skiko-windows-x64.dll
        copy {
            from(zipTree(skikoJar)) {
                include("skiko-windows-x64.dll")
                include("skiko-windows-x64.dll.sha256")
                include("icudtl.dat")
            }
            into(appDir)
        }

        // Compose resources dir (logo etc.) — empty native/ is fine; DLL sits at zip root
        val resourcesDir = appDir.resolve("resources")
        resourcesDir.mkdirs()
        val logo = project.file("src/desktopMain/resources/logo.png")
        if (logo.exists()) {
            copy {
                from(logo)
                into(resourcesDir)
            }
        }
        // All native Windows libs at zip root + app/ (LibMpv probes next to AniSurgeX.exe / user.dir)
        val nativeDir = project.file("src/desktopMain/resources/native")
        val winNatives = nativeDir.listFiles { f ->
            f.isFile && (f.name.endsWith(".dll", ignoreCase = true) || f.name.equals("ffmpeg.exe", ignoreCase = true))
        }?.toList().orEmpty().ifEmpty { listOf(mpvDll) }
        copy {
            from(winNatives)
            into(stage)
        }
        copy {
            from(winNatives)
            into(appDir)
        }

        // Native PE launcher (cross-built on Linux via zig). jpackage packageExe still
        // requires a Windows host for MSI/setup-style installers.
        val launcherSrc = project.file("native-windows/anisurgex_launcher.c")
        val launcherExe = project.file("native-windows/AniSurgeX.exe")
        val zigCandidates = listOf(
            layout.buildDirectory.get().asFile.resolve("windows-portable-cache/zig-linux-x86_64-0.14.0/zig"),
            File("/usr/bin/zig"),
            File(System.getProperty("user.home"), ".local/bin/zig"),
        )
        val zig = zigCandidates.firstOrNull { it.canExecute() }
        if (launcherSrc.exists() && zig != null) {
            println("[createWindowsPortableZip] building AniSurgeX.exe with ${zig.absolutePath}")
            exec {
                commandLine(
                    zig.absolutePath, "cc",
                    "-target", "x86_64-windows-gnu",
                    "-O2", "-s",
                    launcherSrc.absolutePath,
                    "-o", launcherExe.absolutePath,
                    "-luser32", "-lshell32", "-lgdi32", "-lkernel32",
                )
            }
            // Zig often emits CONSOLE subsystem even with WinMain — force GUI (no cmd window).
            val pePatch = project.file("native-windows/pe_set_gui_subsystem.py")
            if (pePatch.exists() && launcherExe.exists()) {
                exec {
                    commandLine("python3", pePatch.absolutePath, launcherExe.absolutePath)
                }
            }
        }
        if (launcherExe.exists()) {
            copy {
                from(launcherExe)
                into(stage)
            }
        } else {
            println("[createWindowsPortableZip] WARN: AniSurgeX.exe missing — only .bat launcher will ship")
        }

        // Fallback .bat — prefer javaw (no console); use start so the batch window can exit.
        val bat = stage.resolve("AniSurgeX.bat")
        bat.writeText(
            """
            @echo off
            setlocal
            set "DIR=%~dp0"
            set "JAVA=%DIR%runtime\bin\javaw.exe"
            if not exist "%JAVA%" set "JAVA=%DIR%runtime\bin\java.exe"
            set "APPDIR=%DIR%app"
            if not exist "%JAVA%" (
              echo AniSurgeX: bundled Java runtime not found.
              echo Expected: %DIR%runtime\bin\javaw.exe
              pause
              exit /b 1
            )
            rem Prefer bundled libmpv beside this launcher
            set "PATH=%DIR%;%PATH%"
            start "" "%JAVA%" ^
              -Dfile.encoding=UTF-8 ^
              -Dcompose.application.resources.dir="%APPDIR%\resources" ^
              -Dcompose.application.configure.swing.globals=true ^
              -Dskiko.library.path="%APPDIR%" ^
              -Djpackage.app-version=${versionName}.${buildNum} ^
              --add-opens=jdk.security.auth/com.sun.security.auth.module=ALL-UNNAMED ^
              --add-exports=jdk.security.auth/com.sun.security.auth.module=ALL-UNNAMED ^
              -cp "%APPDIR%\*" ^
              com.r3ap3redit.anisurgex.MainKt %*
            endlocal
            """.trimIndent() + "\n",
        )

        // README for end users
        stage.resolve("README-WINDOWS.txt").writeText(
            """
            AniSurgeX ${versionName}.${buildNum} — Windows portable

            1. Unzip this folder anywhere (keep the whole AniSurgeX/ directory).
            2. Double-click AniSurgeX.exe to launch (AniSurgeX.bat is a fallback).
            3. mpv-2.dll is included for desktop video playback (libmpv).

            First launch may take a few seconds while Skiko extracts native libs.
            SmartScreen may warn on unsigned builds — see signing/WINDOWS_SIGNING.md.

            Note: this is a portable PE launcher + bundled JRE, not a jpackage MSI.
            For a signed setup.exe/MSI, build on Windows:
              gradlew packageExe createPortableZip -PappVersion=$versionName -PappBuildNumber=$buildNum
            """.trimIndent() + "\n",
        )

        val dist = distDir.get().asFile.also { it.mkdirs() }
        // Convenience copy of the launcher next to the zip (not runnable alone)
        if (launcherExe.exists()) {
            copy {
                from(launcherExe)
                into(dist)
            }
        }
        val outZip = dist.resolve(zipName)
        if (outZip.exists()) outZip.delete()

        // Prefer system zip — Ant Zip chokes on large native jars / CDS archives
        val zipBin = listOf("/usr/bin/zip", "/bin/zip").firstOrNull { File(it).canExecute() }
        if (zipBin != null) {
            exec {
                workingDir = stage.parentFile
                commandLine(zipBin, "-r", "-q", outZip.absolutePath, "AniSurgeX")
            }
        } else {
            // Fallback: Gradle Zip archive (slower, but no external tool)
            ant.withGroovyBuilder {
                "zip"("destfile" to outZip.absolutePath, "duplicate" to "preserve") {
                    "zipfileset"("dir" to stage.parentFile.absolutePath, "includes" to "AniSurgeX/**")
                }
            }
        }

        require(outZip.exists() && outZip.length() > 50_000_000L) {
            "Windows portable zip missing or too small: $outZip (${outZip.length()} bytes)"
        }
        println("[createWindowsPortableZip] wrote ${outZip.absolutePath} (${outZip.length() / 1024 / 1024} MB)")
    }
}

// Keep large mpv natives out of the desktop JAR — inject into the app image instead
// (Windows: mpv-2.dll tree; Linux: lib/mpv/*.so from scripts/bundle-linux-libmpv.sh).
tasks.matching { it.name == "desktopProcessResources" }.configureEach {
    (this as? org.gradle.language.jvm.tasks.ProcessResources)?.exclude(
        "native/**/*.dll",
        "native/**/*.so",
        "native/**/*.so.*",
        "native/**/*.dylib",
        "native/linux/**",
    )
}

/**
 * Copy libmpv (+ companion DLLs / ffmpeg.exe) into the Windows jpackage app image.
 */
fun Project.injectWindowsNativeLibs(appImageRoot: File) {
    if (!appImageRoot.isDirectory) return
    val nativeDir = file("src/desktopMain/resources/native")
    if (!nativeDir.isDirectory) {
        logger.warn("[injectWindowsNativeLibs] missing $nativeDir — Windows builds need mpv-2.dll (see native/README.txt)")
        return
    }
    val dlls = nativeDir.listFiles { f ->
        f.isFile && (f.name.endsWith(".dll", ignoreCase = true) || f.name.equals("ffmpeg.exe", ignoreCase = true))
    }.orEmpty()
    if (dlls.isEmpty()) {
        logger.warn("[injectWindowsNativeLibs] no DLLs in $nativeDir — playback will fail on Windows")
        return
    }
    copy {
        from(dlls)
        into(appImageRoot)
    }
    val appDir = appImageRoot.resolve("app")
    if (appDir.isDirectory) {
        copy {
            from(dlls)
            into(appDir)
        }
        val resourcesDir = appDir.resolve("resources")
        resourcesDir.mkdirs()
        copy {
            from(dlls)
            into(resourcesDir)
        }
    }
    logger.lifecycle(
        "[injectWindowsNativeLibs] copied ${dlls.size} native file(s) into ${appImageRoot.name}",
    )
}

/**
 * Copy bundled Linux libmpv tree into `lib/mpv/` and ensure launchers export LD_LIBRARY_PATH.
 *
 * Source: `src/desktopMain/resources/native/linux/` produced by
 * `scripts/bundle-linux-libmpv.sh` (CI / local) before packaging.
 */
fun Project.injectLinuxNativeLibs(appImageRoot: File) {
    if (!appImageRoot.isDirectory) return
    val candidates = listOf(
        file("src/desktopMain/resources/native/linux"),
        file("src/desktopMain/resources/native"),
    )
    val libDir = candidates.firstOrNull { dir ->
        dir.isDirectory && dir.listFiles()?.any {
            it.isFile && (it.name == "libmpv.so.2" || it.name.startsWith("libmpv.so"))
        } == true
    }
    if (libDir == null) {
        logger.warn(
            "[injectLinuxNativeLibs] no bundled libmpv under native/linux — " +
                "run scripts/bundle-linux-libmpv.sh before packaging (system mpv-libs still works)",
        )
        return
    }
    val files = libDir.listFiles { f ->
        f.isFile && (
            f.name.endsWith(".so") ||
                f.name.contains(".so.") ||
                f.name == "BUNDLE.txt"
            )
    }.orEmpty()
    if (files.none { it.name.startsWith("libmpv") }) {
        logger.warn("[injectLinuxNativeLibs] $libDir has no libmpv.so* — skip")
        return
    }
    val dest = appImageRoot.resolve("lib/mpv")
    dest.mkdirs()
    copy {
        from(files)
        into(dest)
    }
    // Also next to jars for absolute-path probes
    val appDir = appImageRoot.resolve("lib/app")
    if (appDir.isDirectory) {
        val res = appDir.resolve("resources/native")
        res.mkdirs()
        copy {
            from(files.filter { it.name.startsWith("libmpv") })
            into(res)
        }
    }
    patchLinuxLaunchersForMpv(appImageRoot, dest)
    logger.lifecycle(
        "[injectLinuxNativeLibs] copied ${files.size} libs → ${dest.relativeTo(appImageRoot)} " +
            "(${files.sumOf { it.length() } / (1024 * 1024)} MB)",
    )
}

/** Prepend LD_LIBRARY_PATH=…/lib/mpv to jpackage bin scripts and AppRun. */
fun Project.patchLinuxLaunchersForMpv(appImageRoot: File, @Suppress("UNUSED_PARAMETER") mpvDir: File) {
    // Escape $ for shell — Kotlin string templates would otherwise eat them.
    val injectBlock = """
        # Bundled libmpv (AniSurgeX) — resolve deps next to the app image
        MPV_LIB_DIR="${'$'}(cd "${'$'}(dirname "${'$'}0")/.." && pwd)/lib/mpv"
        if [ -d "${'$'}MPV_LIB_DIR" ]; then
          export LD_LIBRARY_PATH="${'$'}MPV_LIB_DIR${'$'}{LD_LIBRARY_PATH:+:${'$'}LD_LIBRARY_PATH}"
        fi
    """.trimIndent()

    val binDir = appImageRoot.resolve("bin")
    if (binDir.isDirectory) {
        binDir.listFiles()?.filter { it.isFile && it.canRead() }?.forEach { script ->
            val text = script.readText()
            if ("lib/mpv" in text || "MPV_LIB_DIR" in text) return@forEach
            val patched = when {
                text.contains("DIR=") || text.contains("app_path=") -> {
                    val lines = text.lines().toMutableList()
                    val idx = lines.indexOfFirst {
                        it.contains("DIR=") || it.trimStart().startsWith("app_path=")
                    }
                    if (idx >= 0) {
                        lines.add(idx + 1, injectBlock)
                        lines.joinToString("\n").let { if (text.endsWith("\n") && !it.endsWith("\n")) "$it\n" else it }
                    } else {
                        text
                    }
                }
                text.startsWith("#!") -> {
                    val nl = text.indexOf('\n')
                    if (nl >= 0) {
                        text.substring(0, nl + 1) + injectBlock + "\n" + text.substring(nl + 1)
                    } else {
                        text
                    }
                }
                else -> text
            }
            if (patched != text) {
                script.writeText(patched)
                script.setExecutable(true)
                logger.lifecycle("[injectLinuxNativeLibs] patched launcher ${script.name}")
            }
        }
    }

    val appRun = appImageRoot.resolve("AppRun")
    if (appRun.isFile && "lib/mpv" !in appRun.readText()) {
        appRun.writeText(
            """
            #!/bin/sh
            SELF=${'$'}(dirname "${'$'}(readlink -f "${'$'}0")")
            if [ -d "${'$'}SELF/lib/mpv" ]; then
              export LD_LIBRARY_PATH="${'$'}SELF/lib/mpv${'$'}{LD_LIBRARY_PATH:+:${'$'}LD_LIBRARY_PATH}"
            fi
            exec "${'$'}SELF/bin/Anisurge" "${'$'}@"
            """.trimIndent() + "\n",
        )
        appRun.setExecutable(true)
        logger.lifecycle("[injectLinuxNativeLibs] patched AppRun for lib/mpv")
    }
}

fun Project.desktopAppImageRoots(): List<File> = listOf(
    layout.buildDirectory.get().asFile.resolve("compose/binaries/main/app/AniSurgeX"),
    layout.buildDirectory.get().asFile.resolve("compose/binaries/main/app/Anisurge"),
    layout.buildDirectory.get().asFile.resolve("compose/binaries/main/appimage/AniSurgeX"),
)

// Inject natives after packaging tasks that (re)build the app image.
tasks.matching {
    it.name == "createDistributable" ||
        it.name == "packageMsi" ||
        it.name == "packageExe" ||
        it.name == "packageDeb" ||
        it.name == "packageRpm" ||
        it.name == "packageReleaseMsi" ||
        it.name == "packageReleaseExe" ||
        it.name == "packageReleaseDeb" ||
        it.name == "packageReleaseRpm"
}.configureEach {
    doLast {
        val osName = System.getProperty("os.name").lowercase()
        val roots = project.desktopAppImageRoots().filter { it.isDirectory }
        when {
            "win" in osName -> roots.forEach { project.injectWindowsNativeLibs(it) }
            "linux" in osName -> roots.forEach { project.injectLinuxNativeLibs(it) }
        }
    }
}

// Portable zip + AppImage staging — inject before archive / appimagetool.
tasks.named("createPortableZip").configure {
    doFirst {
        val osName = System.getProperty("os.name").lowercase()
        val roots = project.desktopAppImageRoots().filter { it.isDirectory }
        when {
            "win" in osName -> roots.forEach { project.injectWindowsNativeLibs(it) }
            "linux" in osName -> roots.forEach { project.injectLinuxNativeLibs(it) }
        }
    }
}

val linux = System.getProperty("os.name").lowercase().let { "linux" in it }

if (linux) {
    tasks.register("prepareAppImageDir") {
        group = "compose desktop"
        description = "Copies AppRun, .desktop, and icon into the jpackage app-image directory for manual appimagetool conversion"

        dependsOn("createDistributable")

        doLast {
            val outputDir = layout.buildDirectory.dir("compose/binaries/main/app/AniSurgeX").get().asFile

            copy {
                from(projectDir.resolve("linux-appimage")) {
                    include("AppRun", "Anisurge.desktop")
                }
                from(project.file("src/desktopMain/resources/logo.png")) {
                    rename { "AniSurgeX.png" }
                }
                into(outputDir)
            }

            // Ensure AppRun is executable
            outputDir.resolve("AppRun").setExecutable(true, false)

            // Re-inject after AppRun copy (createDistributable may have run earlier)
            project.injectLinuxNativeLibs(outputDir)
        }
    }

    tasks.register("buildLinuxAppImage") {
        group = "compose desktop"
        description = "Builds an AppImage using appimagetool (requires appimagetool on PATH)"

        dependsOn("prepareAppImageDir")

        val appDir = layout.buildDirectory.dir("compose/binaries/main/app/AniSurgeX").get().asFile
        val outDir = layout.buildDirectory.dir("compose/binaries/main/appimage").get().asFile
        val versionName = appVersionName
        val buildNum = appBuildNum

        inputs.dir(appDir)

        val outputFile = outDir.resolve("AniSurgeX-${versionName}.${buildNum}-linux-x86_64.AppImage")

        outputs.file(outputFile)

        doFirst {
            outDir.mkdirs()
            copy {
                from(appDir)
                into(outDir.resolve("AniSurgeX"))
            }
        }

        doLast {
            exec {
                workingDir = outDir.resolve("AniSurgeX")
                commandLine("appimagetool", ".", outputFile.absolutePath)
            }
            delete(outDir.resolve("AniSurgeX"))
        }
    }

    tasks.matching { it.name == "createPortableZip" }.configureEach {
        mustRunAfter("buildLinuxAppImage")
    }
}
