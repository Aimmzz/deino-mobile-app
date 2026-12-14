plugins {
    alias(libs.plugins.deino.android.application)
}

android {
    namespace = "com.deino.android"

    defaultConfig {
        applicationId = "com.deino.app"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.koin.android)
    implementation(libs.kermit)
}
