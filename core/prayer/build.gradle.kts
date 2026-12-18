plugins {
    alias(libs.plugins.deino.kmp.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        // Ikon notifikasi pengingat sholat dan audio adzan (res/raw, lihat AUDIO_CREDITS.md).
        androidResources { enable = true }
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            api(projects.core.datastore)
            api(projects.core.platform)
            implementation(projects.core.network)
            implementation(projects.core.database)
            implementation(libs.koin.core)
            implementation(libs.kermit)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
    }
}
