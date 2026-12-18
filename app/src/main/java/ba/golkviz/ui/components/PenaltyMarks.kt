package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk

/** Penali kao na TV-u: žuti krug = gol, ✕ = odbranjeno, prazan krug = još nije izveden. */
@Composable
fun PenaltyMarks(results: List<Boolean>, kicks: Int, modifier: Modifier = Modifier) {
    val scored = results.count { it }
    Row(
        modifier.semantics { contentDescription = "$scored golova od ${results.size} penala" },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(kicks) { i ->
            val result = results.getOrNull(i)
            Box(
                Modifier
                    .size(34.dp)
                    .border(3.dp, Chalk, CircleShape)
                    .background(
                        when (result) {
                            true -> BihYellow
                            false -> Chalk.copy(alpha = 0.25f)
                            null -> Chalk.copy(alpha = 0.08f)
                        },
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when (result) {
                    true -> Text("⚽", fontSize = 16.sp)
                    false -> Text("✕", color = Chalk, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    null -> Text("${i + 1}", color = Chalk.copy(alpha = 0.6f), fontSize = 14.sp)
                }
            }
        }
    }
}

