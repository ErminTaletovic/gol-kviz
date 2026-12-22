package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ba.golkviz.game.music.Notes
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import kotlinx.coroutines.delay

private val KeyBlack = Color(0xFF1B1B1B)
private val KeyEdge = Color(0xFF9AA5A0)

/**
 * Klavijatura od [lowMidi] do [highMidi] (zadano c1–c2). Tap na tipku zove [onKey] s MIDI brojem.
 * [highlight] obilježi jednu tipku (npr. tačnu nakon promašaja); [enabled] = false samo prikazuje.
 */
@Composable
fun PianoKeyboard(
    onKey: (Int) -> Unit,
    modifier: Modifier = Modifier,
    lowMidi: Int = 60,
    highMidi: Int = 72,
    highlight: Int? = null,
    enabled: Boolean = true,
    height: Dp = 150.dp,
) {
    val whites = (lowMidi..highMidi).filter { Notes.isWhite(it) }
    val blacks = (lowMidi..highMidi).filter { !Notes.isWhite(it) }
    var pressed by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(pressed) {
        if (pressed != null) {
            delay(180)
            pressed = null
        }
    }

    /** Pravougaonici tipki za datu širinu i visinu. Crne su iznad bijelih, pa se provjeravaju prve. */
    fun layout(size: Size): Pair<Map<Int, Rect>, Map<Int, Rect>> {
        val keyW = size.width / whites.size
        val white = whites.mapIndexed { i, m -> m to Rect(i * keyW, 0f, (i + 1) * keyW, size.height) }.toMap()
        val black = blacks.associateWith { m ->
            val leftWhite = whites.indexOf(m - 1)
            val center = (leftWhite + 1) * keyW
            Rect(center - keyW * 0.3f, 0f, center + keyW * 0.3f, size.height * 0.6f)
        }
        return white to black
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = "Klavijatura" }
            .pointerInput(enabled, whites) {
                if (!enabled) return@pointerInput
                detectTapGestures { tap ->
                    val (white, black) = layout(Size(size.width.toFloat(), size.height.toFloat()))
                    val key = black.entries.firstOrNull { it.value.contains(tap) }?.key
                        ?: white.entries.firstOrNull { it.value.contains(tap) }?.key
                    if (key != null) {
                        pressed = key
                        onKey(key)
                    }
                }
            },
    ) {
        val (white, black) = layout(size)
        val r = CornerRadius(6.dp.toPx())
        white.forEach { (midi, rect) ->
            val color = when (midi) {
                pressed -> BihYellow
                highlight -> BihYellow
                else -> Chalk
            }
            drawRoundRect(color, rect.topLeft, rect.size, r)
            drawRoundRect(KeyEdge, rect.topLeft, rect.size, r, style = Stroke(1.5.dp.toPx()))
        }
        black.forEach { (midi, rect) ->
            val color = if (midi == pressed || midi == highlight) BihBlue else KeyBlack
            drawRoundRect(color, rect.topLeft, rect.size, r)
        }
        // mala tačka na c1, kao orijentir (srednje C)
        white[60]?.let { drawCircle(KeyEdge, 3.dp.toPx(), Offset(it.center.x, it.bottom - 10.dp.toPx())) }
    }
}
