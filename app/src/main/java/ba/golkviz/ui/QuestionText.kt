package ba.golkviz.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle

/** Kratki računi (7 × 8 = ?) krupno; duže engleske rečenice manjim slovima da stanu. */
@Composable
fun questionStyle(text: String): TextStyle =
    if (text.length > 14) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayMedium
