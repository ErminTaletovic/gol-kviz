package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import ba.golkviz.game.StaffNote


// Crta se u zamišljenom prostoru 220 × 100 pa se skalira. Linije su na y = 30, 40, 50, 60, 70.
private const val W = 220f
private const val H = NOTATION_H
private const val BOTTOM_LINE = 70f // e1
private const val NOTE_X = 140f

/** y koordinata note: e1 (step 2) je na donjoj liniji, svaki korak gore je pola razmaka. */
private fun yOf(step: Int) = BOTTOM_LINE - (step - 2) * 5f

/** Linijski sistem s violinskim ključem i jednom četvrtinkom. */
@Composable
fun StaffView(note: StaffNote, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    // Violinski ključ iz ugrađenog fonta Noto Music (OFL), da izgleda isto na svakom telefonu
    val clef = remember(measurer) {
        measurer.measure("\uD834\uDD1E", TextStyle(color = Ink, fontSize = 60.sp, fontFamily = MusicFont))
    }

    Canvas(modifier.aspectRatio(W / H).semantics { contentDescription = "Nota na linijama" }) {
        val s = size.width / W
        scale(s, pivot = Offset.Zero) {
            paper(W)

            // Violinski (G) ključ: spirala oko 2. linije (g1). Veličina iz mjere teksta, da stane između y 14 i 88.
            val clefScale = 74f / clef.size.height
            scale(clefScale, pivot = Offset(12f, 14f)) {
                drawText(clef, topLeft = Offset(12f, 14f))
            }

            val y = yOf(note.step)
            if (note.step == 0) drawLine(Ink, Offset(NOTE_X - 11f, y), Offset(NOTE_X + 11f, y), 1.4f) // pomoćna linija za c1

            noteHead(NOTE_X, y)
            noteStem(NOTE_X, y, up = note.step < 6) // od srednje linije (h1) naviše vrat ide dolje
        }
    }
}
