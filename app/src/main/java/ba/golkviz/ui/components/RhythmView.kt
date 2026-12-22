package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import ba.golkviz.R
import ba.golkviz.game.music.Rhythm
import ba.golkviz.game.music.RhythmSymbol
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk

private val Ink = Color(0xFF1B1B1B)
private val MusicFont = FontFamily(Font(R.font.noto_music))

// Isti zamišljeni prostor kao StaffView: 220 × 100, linije na y = 30…70.
// Jedan znak se crta na kraćem sistemu (W_SINGLE), pa je na ekranu duplo veći.
private const val W = 220f
private const val W_SINGLE = 110f
private const val H = 100f
private const val NOTE_Y = 60f   // g1, 2. linija – vratovi idu gore
private const val STEM_TOP = 25f

/** Znak trajanja ili cijeli takt na linijskom sistemu (bez ključa, kao u ritmičkim vježbama). */
@Composable
fun RhythmView(rhythm: Rhythm, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val glyphs = remember(measurer) {
        val style = TextStyle(color = Ink, fontSize = 40.sp, fontFamily = MusicFont)
        mapOf(
            RhythmSymbol.QUARTER_REST to measurer.measure("\uD834\uDD3D", style),
            RhythmSymbol.EIGHTH_REST to measurer.measure("\uD834\uDD3E", style),
        )
    }

    val single = rhythm.symbols.size == 1 && rhythm.beatsPerMeasure == null
    val w = if (single) W_SINGLE else W

    Canvas(modifier.aspectRatio(w / H).semantics { contentDescription = "Ritam" }) {
        scale(size.width / w, pivot = Offset.Zero) {
            drawRoundRect(Chalk, size = Size(w, H), cornerRadius = CornerRadius(10f))
            for (i in 0..4) drawLine(Ink, Offset(8f, 30f + i * 10f), Offset(w - 8f, 30f + i * 10f), 1.2f)

            var startX = 14f
            if (rhythm.beatsPerMeasure != null) {
                if (rhythm.showTimeSignature) {
                    drawTimeSignature(measurer, rhythm.beatsPerMeasure)
                    startX = 42f
                }
                drawLine(Ink, Offset(W - 10f, 30f), Offset(W - 10f, 70f), 1.6f) // taktna crta na kraju
            }

            val endX = if (single) w - 14f else w - 18f
            val slot = (endX - startX) / rhythm.symbols.size
            rhythm.symbols.forEachIndexed { i, symbol ->
                val x = startX + slot * (i + 0.5f)
                if (i == rhythm.missingIndex) drawMissing(measurer, x) else drawSymbol(symbol, x, glyphs)
            }
        }
    }
}

private fun DrawScope.drawSymbol(symbol: RhythmSymbol, x: Float, glyphs: Map<RhythmSymbol, TextLayoutResult>) {
    when (symbol) {
        RhythmSymbol.WHOLE -> head(x, hollow = true)
        RhythmSymbol.HALF -> { head(x, hollow = true); stem(x) }
        RhythmSymbol.DOTTED_HALF -> { head(x, hollow = true); stem(x); drawCircle(Ink, 1.8f, Offset(x + 11f, NOTE_Y - 5f)) }
        RhythmSymbol.QUARTER -> { head(x, hollow = false); stem(x) }
        RhythmSymbol.EIGHTH -> { head(x, hollow = false); stem(x); flag(x) }
        RhythmSymbol.EIGHTH_PAIR -> {
            val a = x - 8f
            val b = x + 8f
            head(a, hollow = false); stem(a)
            head(b, hollow = false); stem(b)
            drawRect(Ink, Offset(a + 5.8f - 0.7f, STEM_TOP), Size(b - a + 1.4f, 4f)) // greda
        }
        RhythmSymbol.WHOLE_REST -> drawRect(Ink, Offset(x - 7f, 40f), Size(14f, 5f))  // visi ispod 4. linije
        RhythmSymbol.HALF_REST -> drawRect(Ink, Offset(x - 7f, 45f), Size(14f, 5f))   // sjedi na srednjoj liniji
        RhythmSymbol.QUARTER_REST, RhythmSymbol.EIGHTH_REST -> {
            // znak iz fonta je izmjeren u px: preračun na zamišljeni prostor (red teksta → 112, znak ≈ 3 razmaka)
            val g = glyphs.getValue(symbol)
            val k = 112f / g.size.height
            scale(k, pivot = Offset(x, 50f)) {
                drawText(g, topLeft = Offset(x - g.size.width / 2f, 50f - g.size.height / 2f))
            }
        }
    }
}

private fun DrawScope.head(x: Float, hollow: Boolean) {
    rotate(-20f, Offset(x, NOTE_Y)) {
        if (hollow) {
            drawOval(Ink, Offset(x - 6.5f, NOTE_Y - 4.5f), Size(13f, 9f), style = Stroke(2f))
        } else {
            drawOval(Ink, Offset(x - 6.5f, NOTE_Y - 4.5f), Size(13f, 9f))
        }
    }
}

private fun DrawScope.stem(x: Float) =
    drawLine(Ink, Offset(x + 5.8f, NOTE_Y - 1f), Offset(x + 5.8f, STEM_TOP), 1.4f)

private fun DrawScope.flag(x: Float) {
    val s = x + 5.8f
    val path = Path().apply {
        moveTo(s, STEM_TOP)
        cubicTo(s + 2f, STEM_TOP + 7f, s + 10f, STEM_TOP + 9f, s + 7f, STEM_TOP + 19f)
        cubicTo(s + 8f, STEM_TOP + 11f, s + 2f, STEM_TOP + 10f, s, STEM_TOP + 7f)
        close()
    }
    drawPath(path, Ink)
}

private fun DrawScope.drawTimeSignature(measurer: TextMeasurer, beats: Int) {
    val style = TextStyle(color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black)
    // brojevi se mjere u px, a crta se u zamišljenom prostoru: preračun da svaki broj zauzme 2 razmaka (20)
    for ((text, centerY) in listOf(beats.toString() to 40f, "4" to 60f)) {
        val layout = measurer.measure(text, style)
        val k = 22f / layout.size.height
        scale(k, pivot = Offset(24f, centerY)) {
            drawText(layout, topLeft = Offset(24f - layout.size.width / 2f, centerY - layout.size.height / 2f))
        }
    }
}

private fun DrawScope.drawMissing(measurer: TextMeasurer, x: Float) {
    drawRoundRect(BihYellow, Offset(x - 10f, 33f), Size(20f, 34f), CornerRadius(5f))
    val q = measurer.measure("?", TextStyle(color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black))
    val k = 24f / q.size.height
    scale(k, pivot = Offset(x, 50f)) {
        drawText(q, topLeft = Offset(x - q.size.width / 2f, 50f - q.size.height / 2f))
    }
}
