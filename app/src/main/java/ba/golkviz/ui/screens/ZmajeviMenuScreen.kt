package ba.golkviz.ui.screens

import ba.golkviz.ui.components.DragonBanner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.game.zmajevi.ZmajeviTopic
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Zmajevi: kviz znanja o reprezentaciji BiH – izbor teme ili sve izmiješano. */
@Composable
fun ZmajeviMenuScreen(
    onTopic: (ZmajeviTopic) -> Unit,
    onAll: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenColumn(scrollable = true) {
        DragonBanner(height = 130.dp)
        Text("🐉 Zmajevi", style = MaterialTheme.typography.headlineMedium)

        Column(
            Modifier
                .fillMaxWidth()
                .background(BihBlue, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Koliko znaš o reprezentaciji?", style = MaterialTheme.typography.titleLarge, color = BihYellow)
            Text("Igrači, selektor, utakmice, stadioni…", style = MaterialTheme.typography.bodyLarge, color = Chalk)
            Text("Stanje: decembar 2026.", style = MaterialTheme.typography.bodyMedium, color = Chalk)
        }

        BigButton(
            "⚽ Sve izmiješano", onClick = onAll,
            color = BihYellow, textStyle = MaterialTheme.typography.titleLarge,
        )
        ZmajeviTopic.entries.forEach { topic ->
            BigButton(
                topic.title, onClick = { onTopic(topic) },
                color = BihBlue, textColor = Chalk, textStyle = MaterialTheme.typography.titleLarge,
            )
        }

        TextButton(onClick = onBack) { Text("← Nazad", color = Muted) }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ZmajeviMenuPreview() = GolKvizTheme { ZmajeviMenuScreen({}, {}, {}) }
