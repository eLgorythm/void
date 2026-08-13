package labs.voidapp.oxfnd.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PitchBlack = Color(0xFF000000)
val DeepGraySurface = Color(0xFF121212)
val CardSurface = Color(0xFF181818)
val BorderGray = Color(0xFF242424)
val PrimaryText = Color(0xFFFFFFFF)
val SecondaryText = Color(0xFF8E8E93)
val MutedText = Color(0xFF636366)
val AccentBlue = Color(0xFF3B82F6)
val AccentGreen = Color(0xFF22C55E)

private val HighDensityColorScheme = darkColorScheme(
    primary = PrimaryText,
    onPrimary = PitchBlack,
    secondary = AccentBlue,
    onSecondary = PrimaryText,
    background = PitchBlack,
    onBackground = PrimaryText,
    surface = DeepGraySurface,
    onSurface = PrimaryText,
    surfaceVariant = CardSurface,
    onSurfaceVariant = SecondaryText,
    outline = BorderGray
)

@Composable
fun VOIDTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HighDensityColorScheme,
        content = content
    )
}
