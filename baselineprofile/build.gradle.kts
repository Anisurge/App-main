plugins {
    id("com.android.test")
    id("org.jetbrains.kotlin.android")
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.r3ap3redit.mizuki.baselineprofile"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    defaultConfig {
        minSdk = 28
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":composeApp"

    flavorDimensions += "device"
    productFlavors {
        create("phone") { dimension = "device" }
        create("tv") { dimension = "device" }
    }

    experimentalProperties["android.experimental.self-instrumenting"] = true
}

// TV has no generator run; only the phone startup profile is collected.
androidComponents {
    beforeVariants(selector().withFlavor("device" to "tv")) { variant ->
        variant.enable = false
    }
}

baselineProfile {
    useConnectedDevices = true
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.benchmark.macro)
    implementation(libs.androidx.junit)
    implementation(libs.androidx.uiautomator)
}
