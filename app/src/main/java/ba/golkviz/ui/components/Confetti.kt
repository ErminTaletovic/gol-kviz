package ba.golkviz.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import kotlin.random.Random

private class Piece(val x: Float, val delay: Float, val speed: Float, val spin: Float, val color: Color)

/** Konfeti u bojama zastave koji jednom padnu preko ekrana. */
@Composable
fun Confetti(modifier: Modifier = Modifier, count: Int = 40) {
    val pieces = remember {
        val colors = listOf(BihYellow, BihBlue, Chalk)
        List(count) {
            Piece(
                x = Random.nextFloat(),
                delay = Random.nextFloat() * 0.3f,
                speed = 0.8f + Random.nextFloat() * 0.6f,
                spin = Random.nextFloat() * 720f - 360f,
                color = colors[it % colors.size],
            )
        }
    }
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(2000, easing = LinearEasing)) }

    Canvas(modifier) {
        val w = 6.dp.toPx()
        val h = 10.dp.toPx()
        pieces.forEach { piece ->
            val t = ((time.value - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (t == 0f || t == 1f) return@forEach
            val center = Offset(piece.x * size.width, -h + t * piece.speed * size.height)
            rotate(piece.spin * t, center) {
                drawRect(piece.color.copy(alpha = 1f - 0.5f * t), center - Offset(w / 2, h / 2), Size(w, h))
            }
        }
    }
}
