package studio.mialdea.gasoclaro.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** gasoclaro.kmp.library plus Compose Multiplatform and its resources. */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("gasoclaro-kmp-library"))
        pluginManager.apply(libs.pluginId("compose-multiplatform"))
        pluginManager.apply(libs.pluginId("compose-compiler"))

        val catalog = libs
        val moduleNamespace = ProjectConfig.namespaceFor(path)

        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                // Without this, Compose resources are missing at runtime on Android.
                androidResources { enable = true }
            }
            sourceSets.getByName("commonMain").dependencies {
                implementation(catalog.library("compose-runtime"))
                implementation(catalog.library("compose-foundation"))
                implementation(catalog.library("compose-ui"))
                implementation(catalog.library("compose-material3"))
                implementation(catalog.library("compose-components-resources"))
            }
        }
        extensions.configure<ComposeExtension> {
            extensions.configure<ResourcesExtension> {
                packageOfResClass = "$moduleNamespace.resources"
            }
        }
    }
}
