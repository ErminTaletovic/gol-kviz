package ba.golkviz.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Plavo-žute boje (kao zastava BiH) i zeleni teren. Moderni, tamni stil (kartice s tankim rubom).
val BihBlue = Color(0xFF002395)
val BihYellow = Color(0xFFFECB00)
val Pitch = Color(0xFF2E8B3D)          // teren u sceni gola
val Deep = Color(0xFF0F2416)           // podloga ekrana
val PitchDark = Color(0xFF173822)      // kartice i sekundarna dugmad
val CardBorder = Color(0x1FFFFFFF)     // tanki svijetli rub kartica (12 %)
val Glass = Color(0x14FFFFFF)          // "staklena" dugmad (8 %)
val Chalk = Color(0xFFFFFFFF)
val Muted = Color(0xFFA9C7B0)
val HintText = Color(0xFFFFE680)

/** Podloga ekrana: tamnozeleni prelaz odozgo (malo svjetlije) prema dnu. */
val ScreenBrush = Brush.verticalGradient(listOf(Color(0xFF16351F), Deep))
