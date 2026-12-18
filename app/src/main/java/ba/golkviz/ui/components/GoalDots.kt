package ba.golkviz.ui.components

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

/** Kružići koji pokazuju koliko je golova dato u rundi (npr. 2 od 5). */
@Composable
fun GoalDots(scored: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(total) { i ->
            val filled = i < scored
            Box(
                Modifier
                    .size(26.dp)
                    .border(3.dp, Chalk, CircleShape)
                    .background(if (filled) BihYellow else Chalk.copy(alpha = 0.15f), CircleShape)
            )
        }
    }
}
