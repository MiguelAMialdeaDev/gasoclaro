package studio.mialdea.gasoclaro.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Android and iOS targets, plus the test setup shared by every multiplatform module. */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-multiplatform"))
        pluginManager.apply(libs.pluginId("android-kotlin-multiplatform-library"))

        val catalog = libs
        val moduleNamespace = ProjectConfig.namespaceFor(path)

        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(ProjectConfig.JDK_TOOLCHAIN)

            iosArm64()
            iosSimulatorArm64()

            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                namespace = moduleNamespace
                compileSdk = catalog.intVersion("android-compileSdk")
                minSdk = catalog.intVersion("android-minSdk")
                compilerOptions.jvmTarget.set(JvmTarget.fromTarget(catalog.stringVersion("jvmTarget")))
                // Runs commonTest on the JVM, without an emulator.
                withHostTest {}
            }

            sourceSets.getByName("commonMain").dependencies {
                implementation(catalog.library("kotlinx-coroutines-core"))
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(catalog.library("kotlin-test"))
                implementation(catalog.library("kotlinx-coroutines-test"))
                implementation(catalog.library("turbine"))
            }
            sourceSets.matching { it.name == "androidHostTest" }.configureEach {
                dependencies { implementation(catalog.library("kotlin-test-junit")) }
            }
        }
    }
}
