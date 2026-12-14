plugins {
    alias(libs.plugins.deino.kmp.compose)
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.deino.core.designsystem.resources"
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            // Permintaan izin runtime (lokasi, notifikasi).
            implementation(libs.androidx.activity.compose)
        }
    }
}
