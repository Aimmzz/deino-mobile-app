import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.deino.buildlogic.lib
import com.deino.buildlogic.libs
import com.deino.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** `deino.kmp.compose`: modul KMP + Compose Multiplatform (UI bersama). */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("deino.kmp.library")
        pluginManager.apply(libs.pluginId("compose-multiplatform"))
        pluginManager.apply(libs.pluginId("compose-compiler"))

        extensions.configure<KotlinMultiplatformExtension> {
            // Compose resources butuh Android resources aktif di plugin KMP library.
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                androidResources { enable = true }
            }

            sourceSets.apply {
                commonMain.dependencies {
                    implementation(libs.lib("compose-runtime"))
                    implementation(libs.lib("compose-foundation"))
                    implementation(libs.lib("compose-ui"))
                    implementation(libs.lib("compose-material3"))
                    implementation(libs.lib("compose-components-resources"))
                    implementation(libs.lib("compose-ui-tooling-preview"))
                }
            }
        }

        dependencies {
            add("androidRuntimeClasspath", libs.lib("compose-ui-tooling"))
        }
    }
}
