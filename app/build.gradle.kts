@file:Suppress("UnstableApiUsage")
@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.android.multiplatform)
}

group = libs.versions.packageName.get()

kotlin {
    jvmToolchain(libs.versions.java.get().toInt())

    android {
        namespace = libs.versions.packageName.get() + ".app"
        compileSdk {
            version = release(libs.versions.targetAndroid.get().toInt()) {
                if (libs.versions.targetAndroidMinor.get().isNotEmpty()) {
                    minorApiLevel = libs.versions.targetAndroidMinor.get().toInt()
                }
            }
        }
        minSdk = libs.versions.minAndroid.get().toInt()

        withJava()
        androidResources {
            enable = true
        }
        compilerOptions {
            jvmTarget.set(JvmTarget.valueOf("JVM_" + libs.versions.java.get()))
        }
    }

    iosArm64 {
        binaries.framework {
            baseName = "App"
            isStatic = true
            binaryOption("bundleId", libs.versions.packageName.get())
            binaryOption("bundleShortVersionString", libs.versions.versionName.get())
            binaryOption("bundleVersion", libs.versions.versionCode.get())
        }
    }

    swiftPMDependencies {
        iosMinimumDeploymentTarget.set(libs.versions.minIOS.get())
        swiftPackage(
            url = "https://github.com/firebase/firebase-ios-sdk",
            version = libs.versions.ios.firebase.get(),
            products = listOf(
                "FirebaseCore",
                "FirebaseAnalytics",
                "FirebaseCrashlytics",
                "FirebasePerformance"
            )
        )
        swiftPackage(
            url = "https://github.com/d-date/google-mlkit-swiftpm",
            version = libs.versions.ios.mlkit.get(),
            products = listOf(
                "MLKitBarcodeScanning"
            )
        )
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(kotlin("stdlib-common"))
                implementation(libs.runtime)
                implementation(libs.foundation)
                implementation(libs.ui)
                implementation(libs.components.resources)
                implementation(libs.ui.tooling.preview)
                implementation(libs.material3)
                implementation(libs.lifecycle.viewmodel.compose)
                implementation(libs.lifecycle.runtime.compose)
                implementation(libs.navigation.compose)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.auth)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.coil.compose)
                implementation(libs.coil.network.ktor)
                implementation(libs.datastore)
                implementation(libs.datastore.preferences)
                implementation(kotlincrypto.random.crypto.rand)
                implementation(kotlincrypto.hash.sha2)
                implementation(libs.kotlinx.datetime)
                implementation(libs.qr.kit)
            }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
        androidMain.dependencies {
            implementation(libs.material)

            implementation(libs.ktor.client.android)

            implementation(libs.camera.core)
            implementation(libs.camera.lifecycle)
            implementation(libs.camera.view)
            implementation(libs.camera.camera2)

            implementation(libs.barcode.scanning)

            implementation(libs.browser)

            implementation(libs.app.update)
            implementation(libs.app.update.ktx)

            implementation(libs.google.services)
            implementation(libs.coroutines.play.services)

            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics.ndk)
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.perf)
        }
        iosArm64Main.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "org.esncy.esnscanner.resources.common"
}

tasks.register("generateVersionXcconfig") {
    description = "Generates the version file for Xcode."
    val configFile = project.rootDir.resolve("iosApp/Configuration/Version.xcconfig")

    doLast {
        val content = """
            // This file is auto-generated by Gradle. Do not edit.
            MARKETING_VERSION = ${libs.versions.versionName.get()}
            CURRENT_PROJECT_VERSION = ${libs.versions.versionCode.get()}
            IOS_MINIMUM_VERSION = ${libs.versions.minIOS.get()}
        """.trimIndent()
        configFile.writeText(content)
    }
}