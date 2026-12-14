plugins {
    alias(libs.plugins.deino.kmp.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            api(projects.core.datastore)
            implementation(projects.core.network)
            implementation(projects.core.database)
            implementation(libs.koin.core)
            implementation(libs.kermit)
        }
    }
}
