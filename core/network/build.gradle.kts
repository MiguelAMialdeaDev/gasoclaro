plugins {
    id("gasoclaro.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    // Needed by the database tests of core:data, which run on the JVM.
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            // api: the platform chooses the HTTP engine and hands it over.
            api(libs.ktor.client.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
        }
    }
}
