import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "studio.mialdea.gasoclaro.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin {
    compilerOptions { jvmTarget = JvmTarget.JVM_17 }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room3.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = libs.plugins.gasoclaro.kmp.library.get().pluginId
            implementationClass = "studio.mialdea.gasoclaro.buildlogic.KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = libs.plugins.gasoclaro.kmp.compose.get().pluginId
            implementationClass = "studio.mialdea.gasoclaro.buildlogic.KmpComposeConventionPlugin"
        }
        register("room") {
            id = libs.plugins.gasoclaro.room.get().pluginId
            implementationClass = "studio.mialdea.gasoclaro.buildlogic.RoomConventionPlugin"
        }
        register("androidApplication") {
            id = libs.plugins.gasoclaro.android.application.get().pluginId
            implementationClass = "studio.mialdea.gasoclaro.buildlogic.AndroidApplicationConventionPlugin"
        }
    }
}
