package ba.golkviz.ui.screens

import ba.golkviz.ui.components.GolTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import ba.golkviz.data.Player
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.data.ParentSettings
import ba.golkviz.game.FactStats
import ba.golkviz.game.ParentReport
import ba.golkviz.game.Progress
import ba.golkviz.game.Repetition
import ba.golkviz.game.music.NoteNaming
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.ChoiceRow
import ba.golkviz.ui.formatTables
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.ScreenBrush
import ba.golkviz.ui.theme.PitchDark
import kotlin.math.roundToInt

private val RewardOptions = listOf(5, 10, 15, 20, 30)
private val RepetitionOptions = listOf(
    "Isključeno" to Repetition.OFF,
    "Normalno" to Repetition.NORMAL,
    "Jako" to Repetition.STRONG,
)

/** Roditeljski ekran: napredak, najteži računi i postavke. */
@Composable
fun ParentScreen(
    progress: Progress,
    goalsToday: Int,
    stats: Map<String, FactStats>,
    settings: ParentSettings,
    onRewardMinutes: (Int) -> Unit,
    onRewardText: (String) -> Unit,
    onPlayer: (Player) -> Unit,
    onChildName: (String, String) -> Unit,
    onNoteNaming: (NoteNaming) -> Unit,
    onRepetition: (Repetition) -> Unit,
    onChangePin: () -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }
    val (mulAnswers, mulAccuracy) = ParentReport.overall(ParentReport.multiplication(stats))
    val (divAnswers, divAccuracy) = ParentReport.overall(ParentReport.division(stats))
    val (engAnswers, engAccuracy) = ParentReport.overall(ParentReport.english(stats))
    val (musAnswers, musAccuracy) = ParentReport.overall(ParentReport.music(stats))
    val (bihAnswers, bihAccuracy) = ParentReport.overall(ParentReport.zmajevi(stats))

    CompositionLocalProvider(LocalContentColor provides Chalk) {
        Column(
            Modifier
                .fillMaxSize()
                .background(ScreenBrush)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("👤 Roditelji", style = MaterialTheme.typography.headlineMedium)
            settings.fullName?.let { Text("Igra: $it", style = MaterialTheme.typography.titleLarge, color = BihYellow) }

            Section("Napredak") {
                Text("Otključane tablice: ${formatTables(progress.unlockedTables)}")
                Text("Golova danas: $goalsToday")
                Text("Množenje: $mulAnswers odgovora" + (mulAccuracy?.let { ", tačnih ${percent(it)}" } ?: ""))
                Text("Dijeljenje: $divAnswers odgovora" + (divAccuracy?.let { ", tačnih ${percent(it)}" } ?: ""))
                Text("Engleski: $engAnswers odgovora" + (engAccuracy?.let { ", tačnih ${percent(it)}" } ?: ""))
                Text("Muzičko: $musAnswers odgovora" + (musAccuracy?.let { ", tačnih ${percent(it)}" } ?: ""))
                Text("Zmajevi: $bihAnswers odgovora" + (bihAccuracy?.let { ", tačnih ${percent(it)}" } ?: ""))
            }

            Section("Tačnost po tablici (množenje)") {
                ParentReport.tableAccuracy(stats).forEach { (table, value) -> AccuracyRow(table, value) }
            }

            Section("Najteži računi") {
                val hardest = ParentReport.hardestFacts(stats)
                if (hardest.isEmpty()) {
                    Text("Još nema promašaja – svaka čast! ⚽", color = Muted)
                }
                hardest.forEach { fact ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(fact.label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Text("promašeno ${fact.misses} od ${fact.attempts}", color = Muted)
                    }
                }
                Text("Ovi računi ${(settings.player ?: Player.GIRL).say("joj", "mu")} automatski dolaze češće.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }

            Section("Nagrada nakon pehara (minuta)") {
                ChoiceRow(RewardOptions.map { "$it" to it }, settings.rewardMinutes, onRewardMinutes)
                OutlinedTextField(
                    value = settings.rewardText,
                    onValueChange = onRewardText,
                    label = { Text("Za šta je nagrada") },
                    placeholder = { Text("npr. za vijesti o reprezentaciji") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Chalk, unfocusedTextColor = Chalk,
                        focusedBorderColor = BihYellow, unfocusedBorderColor = Muted,
                        focusedLabelColor = BihYellow, unfocusedLabelColor = Muted, cursorColor = BihYellow,
                    ),
                )
                Text(
                    "Na peharu piše: \"Nagrada: ${settings.rewardMinutes} minuta ${settings.rewardText}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }

            Section("Muzičko: nazivi nota") {
                ChoiceRow(
                    listOf("C D E F G A H" to NoteNaming.LETTERS, "do re mi fa sol" to NoteNaming.SOLFEGE),
                    settings.noteNaming,
                    onNoteNaming,
                )
            }

            Section("Dijete") {
                GolTextField(
                    settings.childFirstName, { onChildName(it, settings.childLastName) }, "Ime",
                    Modifier.fillMaxWidth(), words = true,
                )
                GolTextField(
                    settings.childLastName, { onChildName(settings.childFirstName, it) }, "Prezime",
                    Modifier.fillMaxWidth(), words = true,
                )
                ChoiceRow(listOf("Djevojčica" to Player.GIRL, "Dječak" to Player.BOY), settings.player ?: Player.GIRL, onPlayer)
                Text(
                    "Ime se vidi u pozdravu i na peharu. Čuva se samo na ovom telefonu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }

            Section("Pametno ponavljanje") {
                ChoiceRow(RepetitionOptions, settings.repetition, onRepetition)
                Text(
                    "Koliko češće dolaze računi koje promašuje.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }

            BigButton("Promijeni PIN", onClick = onChangePin, color = Chalk, textColor = BihBlue)
            BigButton("Obriši napredak", onClick = { confirmReset = true }, color = PitchDark, textColor = Chalk)
            BigButton("Zatvori", onClick = onClose)
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Obrisati napredak?") },
            text = { Text("Brišu se otključane tablice, golovi i statistika računa. Postavke i PIN ostaju.") },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; onReset() }) { Text("Obriši") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Odustani") }
            },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PitchDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = BihYellow)
        content()
    }
}

/** "7  [██████░░░]  85 %" – tačnost jedne tablice; "—" ako još nije vježbana. */
@Composable
private fun AccuracyRow(table: Int, accuracy: Double?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("$table", modifier = Modifier.width(32.dp), style = MaterialTheme.typography.titleLarge)
        Box(
            Modifier
                .weight(1f)
                .height(14.dp)
                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(7.dp))
        ) {
            if (accuracy != null) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(accuracy.toFloat().coerceIn(0.02f, 1f))
                        .background(BihYellow, RoundedCornerShape(7.dp))
                )
            }
        }
        Text(
            accuracy?.let { percent(it) } ?: "—",
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.End,
            color = if (accuracy == null) Muted else Chalk,
        )
    }
}

private fun percent(value: Double) = "${(value * 100).roundToInt()}\u00A0%" // tvrdi razmak: "%" ne prelazi u novi red

@Preview(showSystemUi = true)
@Composable
private fun ParentPreview() = GolKvizTheme {
    ParentScreen(
        progress = Progress(level = 1),
        goalsToday = 12,
        stats = mapOf("7x8" to FactStats(5, 3), "6x9" to FactStats(4, 2), "2x5" to FactStats(6, 0)),
        settings = ParentSettings(),
        onRewardMinutes = {}, onRewardText = {}, onPlayer = {}, onChildName = { _, _ -> }, onNoteNaming = {}, onRepetition = {}, onChangePin = {}, onReset = {}, onClose = {},
    )
}
