package studio.mialdea.gasoclaro.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure

/** Android app with AGP's built-in Kotlin and Compose. Release signing arrives with the Play setup. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("compose-compiler"))

        val catalog = libs
        val javaVersion = JavaVersion.toVersion(catalog.stringVersion("jvmTarget"))

        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(ProjectConfig.JDK_TOOLCHAIN))
        }
        extensions.configure<ApplicationExtension> {
            namespace = ProjectConfig.BASE_PACKAGE
            compileSdk = catalog.intVersion("android-compileSdk")
            defaultConfig.apply {
                applicationId = ProjectConfig.BASE_PACKAGE
                minSdk = catalog.intVersion("android-minSdk")
                targetSdk = catalog.intVersion("android-targetSdk")
                versionCode = 2
                versionName = "0.2.0"
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions.apply {
                sourceCompatibility = javaVersion
                targetCompatibility = javaVersion
            }
            buildFeatures.compose = true
            buildTypes.getByName("debug").apply {
                applicationIdSuffix = ".debug"
                versionNameSuffix = "-debug"
            }
            buildTypes.getByName("release").apply {
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            }
            testOptions.unitTests.isIncludeAndroidResources = true
            lint.abortOnError = true
            // compileSdk 37 with targetSdk 36 is deliberate: 36 is what Play requires today.
            lint.disable += "OldTargetApi"
        }
    }
}
