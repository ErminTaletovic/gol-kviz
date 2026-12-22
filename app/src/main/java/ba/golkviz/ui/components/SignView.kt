package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import ba.golkviz.game.music.MusicSign
import ba.golkviz.game.music.MusicSign.*

private const val W = 220f

/** Muzički znak u kontekstu: na linijama, uz notu, kako ga dijete vidi u notama. */
@Composable
fun SignView(sign: MusicSign, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val text = remember(measurer, sign) {
        val music = TextStyle(color = Ink, fontSize = 40.sp, fontFamily = MusicFont)
        val dynamic = TextStyle(color = Ink, fontSize = 40.sp, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)
        when (sign) {
            TREBLE_CLEF -> measurer.measure("\uD834\uDD1E", music)
            BASS_CLEF -> measurer.measure("\uD834\uDD22", music)
            SHARP -> measurer.measure("\u266F", music)
            FLAT -> measurer.measure("\u266D", music)
            NATURAL -> measurer.measure("\u266E", music)
            FERMATA -> measurer.measure("\uD834\uDD10", music)
            PIANO -> measurer.measure("p", dynamic)
            MEZZO_FORTE -> measurer.measure("mf", dynamic)
            FORTE -> measurer.measure("f", dynamic)
            else -> null
        }
    }

    Canvas(modifier.aspectRatio(W / NOTATION_H).semantics { contentDescription = "Muzički znak" }) {
        scale(size.width / W, pivot = Offset.Zero) {
            paper(W)
            drawSign(sign, text)
        }
    }
}

private fun DrawScope.drawSign(sign: MusicSign, text: TextLayoutResult?) {
    when (sign) {
        TREBLE_CLEF -> glyph(text!!, 110f, 51f, 74f)
        BASS_CLEF -> glyph(text!!, 110f, 58f, 112f)
        BARLINE -> {
            quarterOnG(70f); quarterOnG(150f)
            drawLine(Ink, Offset(110f, 30f), Offset(110f, 70f), 1.6f)
        }
        FINAL_BARLINE -> {
            quarterOnG(70f); quarterOnG(120f)
            drawLine(Ink, Offset(168f, 30f), Offset(168f, 70f), 1.6f)
            drawRect(Ink, Offset(174f, 30f), Size(5f, 40f))
        }
        REPEAT -> {
            quarterOnG(60f); quarterOnG(110f)
            drawCircle(Ink, 2.3f, Offset(158f, 45f)); drawCircle(Ink, 2.3f, Offset(158f, 55f))
            drawLine(Ink, Offset(166f, 30f), Offset(166f, 70f), 1.6f)
            drawRect(Ink, Offset(172f, 30f), Size(5f, 40f))
        }
        SHARP, FLAT, NATURAL -> {
            quarterOnG(128f)
            // sredina znaka na liniji note (g1); svaki znak iz fonta ima malo drugačiji položaj u redu teksta
            val cy = when (sign) { FLAT -> 47f; SHARP -> 39f; else -> 52f }
            glyph(text!!, 106f, cy, 112f)
        }
        PIANO, MEZZO_FORTE, FORTE -> {
            quarterOnG(80f); quarterOnG(140f)
            glyph(text!!, 110f, 86f, 30f)
        }
        CRESCENDO, DECRESCENDO -> {
            quarterOnG(60f); quarterOnG(110f); quarterOnG(160f)
            val (open, closed) = if (sign == CRESCENDO) 175f to 45f else 45f to 175f
            drawLine(Ink, Offset(closed, 85f), Offset(open, 77f), 1.8f)
            drawLine(Ink, Offset(closed, 85f), Offset(open, 93f), 1.8f)
        }
        FERMATA -> {
            quarterOnG(110f)
            glyph(text!!, 110f, 22f, 76f)
        }
        STACCATO -> {
            quarterOnG(85f); quarterOnG(135f)
            drawCircle(Ink, 2.2f, Offset(85f, 69f)); drawCircle(Ink, 2.2f, Offset(135f, 69f))
        }
        LEGATO -> {
            quarterOnG(70f); quarterOnG(110f); quarterOnG(150f)
            val slur = Path().apply {
                moveTo(68f, 68f)
                quadraticTo(110f, 88f, 152f, 68f)
                quadraticTo(110f, 84f, 68f, 68f)
                close()
            }
            drawPath(slur, Ink)
            drawPath(slur, Ink, style = Stroke(0.8f))
        }
    }
}
