plugins {
    alias(libs.plugins.deino.kmp.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            implementation(projects.core.designsystem)
            implementation(projects.core.network)
            implementation(projects.core.database)
            implementation(projects.core.datastore)
            implementation(projects.core.platform)
            implementation(projects.core.quran)
            implementation(projects.core.prayer)
            implementation(projects.core.target)
            implementation(projects.feature.home)
            implementation(projects.feature.quran)
            implementation(projects.feature.prayer)
            implementation(projects.feature.target)
            implementation(projects.feature.profile)
            implementation(projects.feature.doa)
            implementation(projects.feature.qibla)
            implementation(projects.feature.fasting)
            implementation(projects.feature.learn)
            implementation(projects.feature.onboarding)
            implementation(projects.core.doa)

            implementation(libs.androidx.navigation.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kermit)
        }
    }
}
