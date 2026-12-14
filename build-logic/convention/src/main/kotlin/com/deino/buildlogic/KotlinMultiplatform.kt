package com.deino.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Konfigurasi dasar semua modul KMP Deino:
 * target Android (plugin KMP library AGP 9) + iOS arm64 & simulator arm64.
 */
internal fun Project.configureKotlinMultiplatform(kotlin: KotlinMultiplatformExtension) {
    kotlin.apply {
        (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
            namespace = deinoNamespace
            compileSdk {
                version = release(libs.version("android-compileSdk").toInt()) {
                    minorApiLevel = libs.version("android-compileSdkMinor").toInt()
                }
            }
            minSdk = libs.version("android-minSdk").toInt()
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
            // Tes commonTest dijalankan di JVM lewat :testAndroidHostTest
            withHostTest {}
        }

        iosArm64()
        iosSimulatorArm64()

        applyDefaultHierarchyTemplate()

        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
        }

        sourceSets.apply {
            commonMain.dependencies {
                implementation(libs.lib("kotlinx-coroutines-core"))
            }
            commonTest.dependencies {
                implementation(kotlin("test"))
                implementation(libs.lib("kotlinx-coroutines-test"))
            }
        }
    }
}
