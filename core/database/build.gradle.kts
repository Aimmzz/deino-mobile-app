plugins {
    alias(libs.plugins.deino.kmp.library)
    alias(libs.plugins.deino.room)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
    }
}
