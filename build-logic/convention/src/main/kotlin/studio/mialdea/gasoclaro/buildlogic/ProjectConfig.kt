package studio.mialdea.gasoclaro.buildlogic

internal object ProjectConfig {
    const val BASE_PACKAGE = "studio.mialdea.gasoclaro"

    /** Robolectric needs JDK 21 to emulate SDK 36 and above. */
    const val JDK_TOOLCHAIN = 21

    /** ":core:domain" becomes "studio.mialdea.gasoclaro.core.domain". */
    fun namespaceFor(projectPath: String): String =
        (listOf(BASE_PACKAGE) + projectPath.split(':').filter { it.isNotBlank() }).joinToString(".")
}
