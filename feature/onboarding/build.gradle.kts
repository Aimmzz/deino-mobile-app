plugins {
    alias(libs.plugins.deino.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.datastore)
            implementation(projects.core.target)
        }
    }
}
