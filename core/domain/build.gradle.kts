plugins {
    id("gasoclaro.kmp.library")
}

kotlin {
    // Needed by the database tests of core:data, which run on the JVM.
    jvm()
}
