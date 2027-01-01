plugins {
    id("gasoclaro.room")
}

kotlin {
    // Only for tests: the SQLite inside the Android library does not load on a computer.
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:network"))
        }
        jvmTest.dependencies {
            implementation(libs.ktor.client.mock)
        }
    }
}
