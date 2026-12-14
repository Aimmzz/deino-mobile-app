plugins {
    alias(libs.plugins.deino.kmp.compose)
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.deino.core.designsystem.resources"
}
