package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.PitchDark

/**
 * Slaganje rečenice: dijete tapa riječi pravim redom. Tap na već izabranu riječ je vraća nazad.
 * Pamte se indeksi (ne tekst), pa radi i kad se ista riječ ponavlja.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordOrder(words: List<String>, onSubmit: (String) -> Unit, modifier: Modifier = Modifier) {
    var picked by remember(words) { mutableStateOf(listOf<Int>()) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Rečenica koja nastaje
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .background(PitchDark, RoundedCornerShape(16.dp))
                .padding(10.dp),
        ) {
            if (picked.isEmpty()) {
                Text("Tapni riječi redom…", color = Muted, modifier = Modifier.padding(8.dp))
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    picked.forEach { i -> WordChip(words[i], Chalk, BihBlue) { picked = picked - i } }
                }
            }
        }

        // Riječi koje su ostale
        FlowRow(
            Modifier.fillMaxWidth().heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            words.indices.filter { it !in picked }.forEach { i ->
                WordChip(words[i], BihYellow, BihBlue) { picked = picked + i }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton(
                "⌫",
                onClick = { picked = picked.dropLast(1) },
                modifier = Modifier.weight(1f),
                color = Chalk.copy(alpha = 0.3f),
                textColor = Chalk,
                height = 56.dp,
            )
            BigButton(
                "✔",
                onClick = { onSubmit(picked.joinToString(" ") { words[it] }) },
                modifier = Modifier.weight(2f),
                enabled = picked.size == words.size,
                height = 56.dp,
            )
        }
    }
}

@Composable
private fun WordChip(word: String, background: Color, text: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = text),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        Text(word, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 6.dp))
    }
}
