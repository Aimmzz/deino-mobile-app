import androidx.room3.gradle.RoomExtension
import com.deino.buildlogic.lib
import com.deino.buildlogic.libs
import com.deino.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** `deino.room`: Room 3 (KMP) + KSP untuk semua target, skema diekspor ke `schemas/`. */
class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("room"))

        extensions.configure<RoomExtension> {
            schemaDirectory("$projectDir/schemas")
        }

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                implementation(libs.lib("room-runtime"))
                implementation(libs.lib("sqlite-bundled"))
            }
        }

        dependencies {
            val compiler = libs.lib("room-compiler")
            add("kspAndroid", compiler)
            add("kspIosArm64", compiler)
            add("kspIosSimulatorArm64", compiler)
        }
    }
}
