plugins {
    alias(libs.plugins.deino.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.doa)
            implementation(projects.core.platform)
            implementation(projects.core.target)
        }
    }
}
