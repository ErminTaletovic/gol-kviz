package ba.golkviz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Ponuđeni odgovori: kratki (brojevi, "is") u mreži 2 × 2,
 * dugi ("quarter past eleven") jedan ispod drugog, manjim slovima.
 */
@Composable
fun AnswerGrid(options: List<String>, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    if (options.any { it.length > LONG_OPTION }) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // vrlo dugi odgovori ("povisi notu za pola stepena") malo sitnije, da stanu u jedan red
            val style = if (options.any { it.length > VERY_LONG_OPTION }) {
                MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp)
            } else {
                MaterialTheme.typography.titleLarge
            }
            options.forEach { option ->
                GlassButton(option, onClick = { onPick(option) }, textStyle = style, height = 52.dp)
            }
        }
        return
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { option ->
                    GlassButton(option, onClick = { onPick(option) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private const val LONG_OPTION = 9
private const val VERY_LONG_OPTION = 22
