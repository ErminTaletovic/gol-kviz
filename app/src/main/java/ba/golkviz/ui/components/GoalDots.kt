package ba.golkviz.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk

/** Traka napretka u segmentima (npr. 2 od 5 golova), kao u modernom mockupu. */
@Composable
fun GoalDots(scored: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(10.dp)
                    .background(if (i < scored) BihYellow else Chalk.copy(alpha = 0.14f), RoundedCornerShape(50))
            )
        }
    }
}
