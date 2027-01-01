package studio.mialdea.gasoclaro.shared.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Generated with Material Color Utilities from the seed #0B5D57 (Fidelity), contrast checked to AA. */
internal val LightColors = lightColorScheme(
    primary = Color(0xFF00443F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0B5D57),
    onPrimaryContainer = Color(0xFF8ED3CB),
    secondary = Color(0xFF4A6360),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCAE5E1),
    onSecondaryContainer = Color(0xFF4E6764),
    tertiary = Color(0xFF602E19),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF7C442D),
    onTertiaryContainer = Color(0xFFFFB69A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    surfaceDim = Color(0xFFD8DBD9),
    surface = Color(0xFFF8FAF8),
    background = Color(0xFFF8FAF8),
    surfaceBright = Color(0xFFF8FAF8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F4F2),
    surfaceContainer = Color(0xFFECEEED),
    surfaceContainerHigh = Color(0xFFE6E9E7),
    surfaceContainerHighest = Color(0xFFE0E3E1),
    onSurface = Color(0xFF191C1C),
    onBackground = Color(0xFF191C1C),
    onSurfaceVariant = Color(0xFF3F4947),
    outline = Color(0xFF6F7977),
    outlineVariant = Color(0xFFBEC9C6),
    inverseSurface = Color(0xFF2D3130),
    inverseOnSurface = Color(0xFFEFF1F0),
    inversePrimary = Color(0xFF8ED3CB),
    scrim = Color(0xFF000000),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF8ED3CB),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF0B5D57),
    onPrimaryContainer = Color(0xFF8ED3CB),
    secondary = Color(0xFFB1CCC8),
    onSecondary = Color(0xFF1C3532),
    secondaryContainer = Color(0xFF354E4B),
    onSecondaryContainer = Color(0xFFA3BEBA),
    tertiary = Color(0xFFFFB599),
    onTertiary = Color(0xFF52230E),
    tertiaryContainer = Color(0xFF7C442D),
    onTertiaryContainer = Color(0xFFFFB69A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceDim = Color(0xFF101413),
    surface = Color(0xFF101413),
    background = Color(0xFF101413),
    surfaceBright = Color(0xFF363A39),
    surfaceContainerLowest = Color(0xFF0B0F0E),
    surfaceContainerLow = Color(0xFF191C1C),
    surfaceContainer = Color(0xFF1D2020),
    surfaceContainerHigh = Color(0xFF272B2A),
    surfaceContainerHighest = Color(0xFF323535),
    onSurface = Color(0xFFE0E3E1),
    onBackground = Color(0xFFE0E3E1),
    onSurfaceVariant = Color(0xFFBEC9C6),
    outline = Color(0xFF899391),
    outlineVariant = Color(0xFF3F4947),
    inverseSurface = Color(0xFFE0E3E1),
    inverseOnSurface = Color(0xFF2D3130),
    inversePrimary = Color(0xFF1F6963),
    scrim = Color(0xFF000000),
)

@Composable
fun GasoclaroTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
