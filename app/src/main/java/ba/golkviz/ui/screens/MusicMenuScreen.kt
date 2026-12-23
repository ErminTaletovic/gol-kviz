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
import ba.golkviz.game.StaffNote
import ba.golkviz.game.music.NoteNaming
import ba.golkviz.game.music.MusicSign
import ba.golkviz.game.music.Notes
import ba.golkviz.game.music.Rhythm
import ba.golkviz.game.music.RhythmSymbol
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.components.RhythmView
import ba.golkviz.ui.components.SignView
import ba.golkviz.ui.components.StaffView
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.PitchDark

/** Muzika: kratka lekcija za svaku temu, pa dugme za igru. Ostale teme stižu u sljedećim koracima. */
@Composable
fun MusicMenuScreen(
    naming: NoteNaming,
    onStaff: () -> Unit,
    onKeys: () -> Unit,
    onDurations: () -> Unit,
    onMeasures: () -> Unit,
    onSigns: () -> Unit,
    onEar: () -> Unit,
    onSongs: () -> Unit,
    onBack: () -> Unit,
) {
    val names = (0..7).joinToString(" ") { Notes.name(it, naming) }
    ScreenColumn(scrollable = true) {
        Text("🎹 Muzičko", style = MaterialTheme.typography.headlineMedium)

        Lesson(
            title = "Note na linijama (violinski ključ)",
            lines = listOf(
                "Od c1 do c2: $names",
                Notes.staffMnemonic(naming),
                "c1 ima svoju malu pomoćnu liniju ispod.",
            ),
            button = "IGRAJ: note",
            onPlay = onStaff,
            picture = { StaffView(StaffNote(4), Modifier.fillMaxWidth()) }, // g1 na 2. liniji – tu "kreće" G-ključ
        )

        Lesson(
            title = "Klavijatura",
            lines = listOf(
                "Crne tipke idu u grupama: 2 pa 3.",
                "${Notes.name(0, naming)} je lijevo od dvije crne, ${Notes.name(3, naming)} lijevo od tri crne.",
                "Tapni tipku – čuje se ton! 🎵",
            ),
            button = "IGRAJ: klavijatura",
            onPlay = onKeys,
        )

        Lesson(
            title = "Trajanje nota i pauza",
            lines = listOf(
                "Cijela nota = 4 dobe · polovinka = 2",
                "Polovinka s tačkom = 3 · četvrtinka = 1 · osminka = ½",
                "Pauza traje isto kao nota istog imena.",
            ),
            button = "IGRAJ: trajanje",
            onPlay = onDurations,
            picture = { RhythmView(Rhythm(MENU_EXAMPLE, beatsPerMeasure = 4, showTimeSignature = true), Modifier.fillMaxWidth()) },
        )

        Lesson(
            title = "Takt",
            lines = listOf(
                "Mjera 3/4: u taktu su 3 dobe, svaka traje kao četvrtinka.",
                "Saberi dobe u taktu – zbir je gornji broj.",
                "🔊 U igri možeš poslušati ritam.",
            ),
            button = "IGRAJ: takt",
            onPlay = onMeasures,
        )

        Lesson(
            title = "Muzički znakovi",
            lines = listOf(
                "Ključevi, taktna i završna crta, ponavljanje",
                "povisilica · snizilica · razrješilica",
                "p tiho · mf srednje · f glasno",
            ),
            button = "IGRAJ: znakovi",
            onPlay = onSigns,
            picture = { SignView(MusicSign.REPEAT, Modifier.fillMaxWidth()) },
        )

        Lesson(
            title = "Sluh 🎧",
            lines = listOf(
                "Telefon odsvira tonove – ti slušaš.",
                "Je li drugi ton viši, niži ili isti?",
                "Kuda ide melodija: gore ili dolje?",
            ),
            button = "IGRAJ: sluh",
            onPlay = onEar,
        )

        Lesson(
            title = "Sviraj uz klavijaturu 🎹",
            lines = listOf(
                "Pjesmice od c1 do c2: tekuća nota svijetli.",
                "Sviraj na ekranu, ili na svojoj klavijaturi.",
                "Bez greške = GOL! ⚽",
            ),
            button = "IGRAJ: sviranje",
            onPlay = onSongs,
        )
        TextButton(onClick = onBack) { Text("← Nazad", color = Muted) }
    }
}

@Composable
private fun Lesson(
    title: String,
    lines: List<String>,
    button: String,
    onPlay: () -> Unit,
    picture: (@Composable () -> Unit)? = null,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PitchDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = BihYellow)
        picture?.invoke()
        lines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
        BigButton(button, onClick = onPlay, textStyle = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MusicMenuPreview() = GolKvizTheme { MusicMenuScreen(NoteNaming.LETTERS, {}, {}, {}, {}, {}, {}, {}, {}) }

/** Primjer takta 4/4 u lekciji: četvrtinka, dvije osminke, polovinka. */
private val MENU_EXAMPLE = listOf(RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH_PAIR, RhythmSymbol.HALF)
