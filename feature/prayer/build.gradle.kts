plugins {
    alias(libs.plugins.deino.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.prayer)
            implementation(projects.core.platform)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}
