package ba.golkviz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Ponuđeni odgovori: kratki (brojevi, "is") u mreži 2 × 2,
 * dugi ("quarter past eleven") jedan ispod drugog, manjim slovima.
 */
@Composable
fun AnswerGrid(options: List<String>, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    if (options.any { it.length > LONG_OPTION }) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                BigButton(option, onClick = { onPick(option) }, textStyle = MaterialTheme.typography.titleLarge, height = 54.dp)
            }
        }
        return
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { option ->
                    BigButton(option, onClick = { onPick(option) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private const val LONG_OPTION = 9
