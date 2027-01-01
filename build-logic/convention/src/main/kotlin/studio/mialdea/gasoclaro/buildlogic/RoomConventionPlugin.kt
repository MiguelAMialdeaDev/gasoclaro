package studio.mialdea.gasoclaro.buildlogic

import androidx.room3.gradle.RoomExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

/** gasoclaro.kmp.library plus Room with its own SQLite, the same version on every platform. */
class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("gasoclaro-kmp-library"))
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("room3"))

        val catalog = libs
        extensions.configure<RoomExtension> {
            schemaDirectory(layout.projectDirectory.dir("schemas").asFile.path)
        }
        extensions.configure<KotlinMultiplatformExtension> {
            // Room asks for an `expect object` to create the database, and those still warn.
            compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }

            sourceSets.getByName("commonMain").dependencies {
                // api: the database class handed to the DI module extends RoomDatabase.
                api(catalog.library("room3-runtime"))
                implementation(catalog.library("sqlite-bundled"))
            }
            // Room generates code per target. Lazy, so targets declared by the module count too.
            targets.matching { it.platformType != KotlinPlatformType.common }.configureEach {
                val kspConfiguration = "ksp" + name.replaceFirstChar { it.uppercase() }
                configurations.matching { it.name == kspConfiguration }.configureEach {
                    project.dependencies.add(name, catalog.library("room3-compiler"))
                }
            }
        }
    }
}
