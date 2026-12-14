plugins {
    alias(libs.plugins.deino.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.target)
            implementation(projects.core.prayer)
            implementation(projects.core.datastore)
        }
    }
}
