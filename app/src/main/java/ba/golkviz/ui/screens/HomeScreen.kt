package ba.golkviz.ui.screens

import androidx.compose.ui.text.style.TextAlign
import ba.golkviz.ui.components.SubjectTile
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import java.time.LocalDate
import ba.golkviz.game.Matches
import ba.golkviz.ui.components.HomeFooter
import ba.golkviz.ui.components.DragonHero
import ba.golkviz.ui.components.NextMatchCard
import ba.golkviz.ui.components.BestOfBihCard
import ba.golkviz.ui.components.BrandTitle
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ba.golkviz.ui.theme.Chalk
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.formatTables
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

@Composable
fun HomeScreen(
    goalsToday: Int,
    tables: Set<Int>,
    soundOn: Boolean,
    onPlay: () -> Unit,
    onDivision: () -> Unit,
    onEnglish: () -> Unit,
    onMusic: () -> Unit,
    onZmajevi: () -> Unit,
    onToggleSound: () -> Unit,
    onParent: () -> Unit,
    today: LocalDate = LocalDate.now(),
    childName: String? = null,
    dragonTime: Long? = null, // samo za snimke ekrana: fiksan trenutak animacije
) {
    ScreenColumn(scrollable = true) {
        // Gornji red: roditelji lijevo, zvuk desno
        val soundLabel = if (soundOn) "Zvuk uključen" else "Zvuk isključen"
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onParent) { Text("👤 Roditelji", color = Muted) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onToggleSound, modifier = Modifier.semantics { contentDescription = soundLabel }) {
                Text(if (soundOn) "🔊" else "🔇", fontSize = 26.sp)
            }
        }

        BestOfBihCard()
        DragonHero(Modifier.fullBleed(24.dp), timeMillis = dragonTime)
        if (Matches.NEXT.isUpcoming(today)) NextMatchCard(today)

        BrandTitle()
        if (childName != null) {
            Text("Zdravo, $childName! 🐉", style = MaterialTheme.typography.headlineMedium, color = Chalk, textAlign = TextAlign.Center)
        }
        Text("Golova danas: $goalsToday", style = MaterialTheme.typography.titleLarge)
        Text("Tablice: ${formatTables(tables)}", style = MaterialTheme.typography.bodyLarge, color = Muted)

        // Četiri predmeta u mreži 2 × 2, a ispod kviz o reprezentaciji preko cijele širine
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SubjectTile("✖️", "Množenje", onClick = onPlay, modifier = Modifier.weight(1f))
            SubjectTile("➗", "Dijeljenje", onClick = onDivision, modifier = Modifier.weight(1f), color = Chalk)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SubjectTile("🇬🇧", "Engleski", onClick = onEnglish, modifier = Modifier.weight(1f), color = BihBlue, textColor = Chalk)
            SubjectTile("🎹", "Muzičko", onClick = onMusic, modifier = Modifier.weight(1f), glass = true)
        }
        BigButton(
            "🐉 Zmajevi – kviz o reprezentaciji", onClick = onZmajevi,
            color = BihYellow, textStyle = MaterialTheme.typography.titleMedium, height = 56.dp,
        )

        Spacer(Modifier.height(8.dp))
        HomeFooter()
    }
}

/** Element preko cijele širine ekrana, iako je kolona uvučena za [padding] s obje strane. */
private fun Modifier.fullBleed(padding: Dp) = layout { measurable, constraints ->
    val extra = (padding * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Preview(showSystemUi = true)
@Composable
private fun HomePreview() = GolKvizTheme { HomeScreen(3, setOf(2, 5, 10), soundOn = true, onPlay = {}, onDivision = {}, onEnglish = {}, onMusic = {}, onZmajevi = {}, onToggleSound = {}, onParent = {}) }
