package labs.void.oxfnd.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = PrimaryText,
    primaryContainer = CardSurface,
    onPrimaryContainer = PrimaryText,
    secondary = AccentCyan,
    onSecondary = PitchBlack,
    surface = DeepGraySurface,
    onSurface = PrimaryText,
    surfaceVariant = CardSurface,
    onSurfaceVariant = SecondaryText,
    background = PitchBlack,
    onBackground = PrimaryText,
    outline = BorderGray,
    outlineVariant = BorderGrayLight
)

@Composable
fun VoidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoledMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (amoledMode) {
        DarkColorScheme.copy(
            background = PitchBlack,
            surface = DeepGraySurface
        )
    } else {
        DarkColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
