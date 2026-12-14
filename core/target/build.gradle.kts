plugins {
    alias(libs.plugins.deino.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            api(projects.core.prayer)
            implementation(projects.core.quran)
            implementation(projects.core.database)
            implementation(libs.koin.core)
        }
    }
}
