plugins {
    alias(libs.plugins.deino.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            implementation(libs.koin.core)
        }
    }
}
