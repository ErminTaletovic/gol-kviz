package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk

/**
 * Utakmica kojom je BiH izborila SP 2026 (ostaje kao uspomena). Aplikacija nema internet, pa se tekst mijenja ručno ovdje
 * nakon nove utakmice.
 */
private object LastMatch {
    const val WHEN = "Utakmica za SP · 31. 3. 2026. · finale baraža"
    const val SCORE = "BiH 1:1 Italija · penali 4:1"
    const val STORY = "Donnarummi zabili sva 4 penala – idemo na SP! 🇧🇦"
}

/** Plava kartica s rezultatom utakmice za SP, na početnom ekranu. */
@Composable
fun LastMatchCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BihBlue, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(LastMatch.WHEN, fontSize = 14.sp, color = Chalk, textAlign = TextAlign.Center)
        Text(
            LastMatch.SCORE,
            color = BihYellow,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Text(LastMatch.STORY, style = MaterialTheme.typography.bodyMedium, color = Chalk, textAlign = TextAlign.Center)
    }
}
