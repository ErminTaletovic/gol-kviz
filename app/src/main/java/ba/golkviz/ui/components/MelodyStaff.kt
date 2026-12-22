package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import ba.golkviz.game.music.MelodyNote
import ba.golkviz.game.music.Melodies
import ba.golkviz.ui.theme.BihYellow

private const val W = 220f
private const val PER_PAGE = 8
private const val FIRST_X = 52f
private const val LAST_X = 208f

/**
 * Melodija na linijama, po 8 nota ("stranica" u kojoj je tekuća nota).
 * Odsvirane note su blijede, tekuća je na žutoj podlozi, ostale crne.
 */
@Composable
fun MelodyStaff(notes: List<MelodyNote>, current: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val clef = remember(measurer) {
        measurer.measure("\uD834\uDD1E", TextStyle(color = Ink, fontSize = 60.sp, fontFamily = MusicFont))
    }
    val page = (current.coerceAtMost(notes.size - 1) / PER_PAGE) * PER_PAGE
    val visible = notes.drop(page).take(PER_PAGE)
    val slot = (LAST_X - FIRST_X) / (PER_PAGE - 1)

    Canvas(modifier.aspectRatio(W / NOTATION_H).semantics { contentDescription = "Melodija" }) {
        scale(size.width / W, pivot = Offset.Zero) {
            paper(W)
            glyph(clef, 24f, 51f, 74f)

            visible.forEachIndexed { i, note ->
                val index = page + i
                val x = FIRST_X + slot * i
                val step = Melodies.stepOf(note.midi)
                val y = 70f - (step - 2) * 5f
                val color = if (index < current) Ink.copy(alpha = 0.3f) else Ink

                if (index == current) {
                    drawRoundRect(BihYellow, Offset(x - 10f, 22f), Size(20f, 58f), CornerRadius(6f))
                }
                if (step == 0) drawLine(color, Offset(x - 10f, y), Offset(x + 10f, y), 1.4f) // pomoćna linija za c1

                val up = step < 6
                noteHead(x, y, hollow = note.beats >= 2.0, color = color)
                if (note.beats < 4.0) noteStem(x, y, up = up, color = color)
                if (note.beats == 0.5 && up) noteFlag(x, y - 35f, color)
                if (note.beats == 1.5 || note.beats == 3.0) drawCircle(color, 1.8f, Offset(x + 10f, y - 3f)) // tačka
            }
        }
    }
}
