import com.deino.buildlogic.lib
import com.deino.buildlogic.libs
import com.deino.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `deino.feature`: modul fitur (domain + data + presentation sebagai package).
 * Fitur boleh bergantung ke core:*, tidak ke fitur lain.
 */
class FeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("deino.kmp.compose")
        pluginManager.apply(libs.pluginId("kotlin-serialization"))

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.apply {
                commonMain.dependencies {
                    implementation(project(":core:common"))
                    implementation(project(":core:designsystem"))

                    implementation(libs.lib("androidx-lifecycle-viewmodel-compose"))
                    implementation(libs.lib("androidx-lifecycle-runtime-compose"))
                    implementation(libs.lib("androidx-navigation-compose"))
                    implementation(libs.lib("kotlinx-serialization-json"))

                    implementation(libs.lib("koin-core"))
                    implementation(libs.lib("koin-compose"))
                    implementation(libs.lib("koin-compose-viewmodel"))
                }
                commonTest.dependencies {
                    implementation(libs.lib("koin-test"))
                }
            }
        }
    }
}
