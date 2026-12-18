package ba.golkviz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Colors = lightColorScheme(
    primary = BihYellow,
    onPrimary = BihBlue,
    secondary = BihBlue,
    onSecondary = Chalk,
    background = Pitch,
    onBackground = Chalk,
    surface = PitchDark,
    onSurface = Chalk,
)

// Krupna slova: dijete čita brzo i s udaljenosti.
private val Type = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Black, fontSize = 72.sp),
    displayMedium = TextStyle(fontWeight = FontWeight.Black, fontSize = 52.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp),
    bodyLarge = TextStyle(fontSize = 20.sp),
    bodyMedium = TextStyle(fontSize = 17.sp),
)

@Composable
fun GolKvizTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
