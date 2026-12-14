import com.android.build.api.dsl.ApplicationExtension
import com.deino.buildlogic.libs
import com.deino.buildlogic.pluginId
import com.deino.buildlogic.version
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `deino.android.application`: modul aplikasi Android (titik masuk saja, Kotlin bawaan AGP 9). */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("compose-compiler"))

        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(libs.version("android-compileSdk").toInt()) {
                    minorApiLevel = libs.version("android-compileSdkMinor").toInt()
                }
            }
            defaultConfig {
                minSdk = libs.version("android-minSdk").toInt()
                targetSdk = libs.version("android-targetSdk").toInt()
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures {
                compose = true
            }
            packaging {
                resources {
                    excludes += "/META-INF/{AL2.0,LGPL2.1}"
                }
            }
        }
    }
}
