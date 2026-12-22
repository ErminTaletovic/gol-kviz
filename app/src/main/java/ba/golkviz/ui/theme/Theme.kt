package ba.golkviz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import ba.golkviz.R
import androidx.compose.ui.unit.sp

private val Colors = lightColorScheme(
    primary = BihYellow,
    onPrimary = BihBlue,
    secondary = BihBlue,
    onSecondary = Chalk,
    background = Deep,
    onBackground = Chalk,
    surface = PitchDark,
    onSurface = Chalk,
)

/** Baloo 2 (SIL OFL, licenses/Baloo2-OFL.txt): zaobljena, debela slova za naslove i dugmad. */
val Baloo = FontFamily(
    Font(R.font.baloo2_bold, FontWeight.Bold),
    Font(R.font.baloo2_extrabold, FontWeight.ExtraBold),
    Font(R.font.baloo2_extrabold, FontWeight.Black),
)

// Krupna slova: dijete čita brzo i s udaljenosti.
private val Type = Typography(
    displayLarge = TextStyle(fontFamily = Baloo, fontWeight = FontWeight.Black, fontSize = 72.sp, lineHeight = 76.sp),
    displayMedium = TextStyle(fontFamily = Baloo, fontWeight = FontWeight.Black, fontSize = 52.sp, lineHeight = 56.sp),
    headlineMedium = TextStyle(fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 20.sp),
    bodyMedium = TextStyle(fontSize = 17.sp),
)

@Composable
fun GolKvizTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
