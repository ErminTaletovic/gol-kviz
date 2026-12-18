package ba.golkviz.ui.screens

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
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.PitchDark

/** Engleski: kratka lekcija na bosanskom za svaku temu, pa dugme za igru. */
@Composable
fun EnglishMenuScreen(
    timeAdvanced: Boolean,
    onToBe: () -> Unit,
    onPlural: () -> Unit,
    onTime: () -> Unit,
    onSentences: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenColumn(scrollable = true) {
        Text("🇬🇧 Engleski", style = MaterialTheme.typography.headlineMedium)

        Lesson(
            title = "to be (biti)",
            lines = listOf(
                "I am · you are",
                "he / she / it is",
                "we / they are",
                "Jedna osoba ili stvar → is, više njih → are.",
            ),
            button = "IGRAJ: am / is / are",
            onPlay = onToBe,
        )

        Lesson(
            title = "Množina",
            lines = listOf(
                "cat → cats · box → boxes",
                "baby → babies · knife → knives",
                "child → children (nepravilno)",
            ),
            button = "IGRAJ: množina",
            onPlay = onPlural,
        )

        Lesson(
            title = "Koliko je sati? (telling the time)",
            lines = listOf(
                "3:00 three o'clock · 3:15 quarter past three",
                "3:30 half past three (kod nas: pola četiri!)",
                "3:45 quarter to four",
                "Kratka kazaljka = sati, duga = minute.",
                if (timeAdvanced) {
                    "🔓 Sada i: ten past, twenty to, five to…"
                } else {
                    "🔒 Kad savladaš četvrtine: ten past, twenty to…"
                },
            ),
            button = "IGRAJ: sat",
            onPlay = onTime,
        )

        Lesson(
            title = "Kratke rečenice",
            lines = listOf(
                "Tapni riječi pravim redom.",
                "Red riječi: ko? → šta radi? → ostalo",
                "I + like + football.",
            ),
            button = "IGRAJ: rečenice",
            onPlay = onSentences,
        )

        TextButton(onClick = onBack) { Text("← Nazad", color = Muted) }
    }
}

@Composable
private fun Lesson(title: String, lines: List<String>, button: String, onPlay: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PitchDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = BihYellow)
        lines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
        BigButton(button, onClick = onPlay, textStyle = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showSystemUi = true)
@Composable
private fun EnglishMenuPreview() = GolKvizTheme { EnglishMenuScreen(timeAdvanced = false, {}, {}, {}, {}, {}) }
