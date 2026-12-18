package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import ba.golkviz.game.ClockFace
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val Ink = Color(0xFF1B1B1B)

/** Analogni sat: kratka plava kazaljka = sati, duga tamna = minute. */
@Composable
fun AnalogClock(face: ClockFace, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val numberStyle = TextStyle(color = Ink, fontWeight = FontWeight.Bold)

    Canvas(
        modifier
            .aspectRatio(1f)
            .semantics { contentDescription = "Sat" }, // vrijeme se namjerno ne izgovara: to je pitanje
    ) {
        val r = min(size.width, size.height) / 2f
        val c = Offset(size.width / 2f, size.height / 2f)

        drawCircle(Chalk, r, c)
        drawCircle(BihBlue, r, c, style = Stroke(r * 0.07f))

        // Crtice za minute i brojevi 1–12
        for (i in 0 until 60) {
            val big = i % 5 == 0
            val outer = pointAt(c, r * 0.9f, i * 6f)
            val inner = pointAt(c, r * (if (big) 0.8f else 0.86f), i * 6f)
            drawLine(Ink, inner, outer, strokeWidth = if (big) r * 0.03f else r * 0.012f)
        }
        // Veličina broja raste sa satom (dio poluprečnika), pa se ne preklapa s crticama ni na malom satu
        val numberSize = (r * 0.16f).toSp()
        for (n in 1..12) {
            val layout = measurer.measure(n.toString(), numberStyle.copy(fontSize = numberSize))
            val p = pointAt(c, r * 0.62f, n * 30f)
            drawText(layout, topLeft = p - Offset(layout.size.width / 2f, layout.size.height / 2f))
        }

        hand(c, r * 0.48f, face.hourAngle, r * 0.08f, BihBlue)   // kratka = sati
        hand(c, r * 0.78f, face.minuteAngle, r * 0.045f, Ink)    // duga = minute
        drawCircle(BihYellow, r * 0.07f, c)
    }
}

private fun DrawScope.hand(c: Offset, length: Float, angle: Float, width: Float, color: Color) =
    drawLine(color, c, pointAt(c, length, angle), strokeWidth = width, cap = StrokeCap.Round)

/** Tačka na kružnici: ugao u stepenima od 12 h, u smjeru kazaljke na satu. */
private fun pointAt(c: Offset, radius: Float, angleDeg: Float): Offset {
    val rad = Math.toRadians(angleDeg.toDouble() - 90.0)
    return Offset(c.x + radius * cos(rad).toFloat(), c.y + radius * sin(rad).toFloat())
}
