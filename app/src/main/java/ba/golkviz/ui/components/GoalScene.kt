package ba.golkviz.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.CardBorder
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.Pitch
import kotlin.math.min

/** Šta golman i lopta trenutno rade. */
enum class SceneMode { IDLE, GOAL, SAVE }

// Scena se crta u zamišljenom prostoru 360 × 220 pa se skalira na ekran.
private const val W = 360f
private const val H = 220f
private val BallStart = Offset(180f, 196f)
private val BallInNet = Offset(96f, 68f)
private val BallInGloves = Offset(180f, 110f)
private val KeeperCenter = Offset(180f, 115f)

private val Stripe = Color(0xFF2A8237)
private val Shorts = Color(0xFF0B1A5C)
private val Skin = Color(0xFFF2C79B)
private val Hair = Color(0xFF5A3418)
private val GloveEdge = Color(0xFFB88F00)

/**
 * Gol, golman i lopta na penal tački.
 * IDLE: golman se njiše. GOAL: lopta u ugao, golman na pogrešnu stranu. SAVE: golman hvata loptu.
 */
@Composable
fun GoalScene(mode: SceneMode, modifier: Modifier = Modifier) {
    val sway = rememberInfiniteTransition(label = "sway").animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway",
    )
    val shot = remember(mode) { Animatable(0f) }
    LaunchedEffect(mode) {
        if (mode != SceneMode.IDLE) shot.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
    }

    // Samo aspectRatio (bez fillMaxWidth): puna širina kad ima mjesta, a manja scena kad nema.
    val frame = RoundedCornerShape(22.dp)
    Canvas(modifier.aspectRatio(W / H).clip(frame).border(1.dp, CardBorder, frame)) {
        val s = min(size.width / W, size.height / H)
        translate((size.width - W * s) / 2, (size.height - H * s) / 2) {
            scale(s, pivot = Offset.Zero) {
                val p = shot.value
                drawPitch()
                drawGoal()
                drawOval(Color.Black.copy(alpha = 0.2f), Offset(154f, 152f), Size(52f, 10f))

                when (mode) {
                    SceneMode.IDLE -> translate(left = sway.value) { drawKeeper() }
                    SceneMode.GOAL -> translate(64f * p, 30f * p) { rotate(64f * p, KeeperCenter) { drawKeeper() } }
                    SceneMode.SAVE -> drawKeeper()
                }

                when (mode) {
                    SceneMode.IDLE -> drawBall(BallStart, 1f)
                    SceneMode.GOAL -> drawBall(lerp(BallStart, BallInNet, p), 1f - 0.4f * p)
                    SceneMode.SAVE -> drawBall(lerp(BallStart, BallInGloves, p), 1f - 0.2f * p)
                }
            }
        }
    }
}

private fun DrawScope.drawPitch() {
    drawRect(Pitch, size = Size(W, H))
    for (i in 0..8) drawRect(Stripe, Offset(i * 40f, 0f), Size(20f, H))
    val line = Chalk.copy(alpha = 0.85f)
    drawLine(line, Offset(0f, 158f), Offset(W, 158f), strokeWidth = 3f)
    val box = Path().apply { moveTo(110f, 158f); lineTo(110f, 188f); lineTo(250f, 188f); lineTo(250f, 158f) }
    drawPath(box, line, style = Stroke(3f))
    drawCircle(Chalk, 3f, Offset(180f, 202f))
}

private fun DrawScope.drawGoal() {
    val net = Chalk.copy(alpha = 0.45f)
    for (i in 0..12) drawLine(net, Offset(62f + i * 19, 38f), Offset(62f + i * 19, 156f), 1.2f)
    for (i in 0..6) drawLine(net, Offset(58f, 44f + i * 17), Offset(302f, 44f + i * 17), 1.2f)
    val frame = Path().apply { moveTo(56f, 158f); lineTo(56f, 34f); lineTo(304f, 34f); lineTo(304f, 158f) }
    drawPath(frame, Chalk, style = Stroke(7f, join = StrokeJoin.Round))
}

private fun DrawScope.drawKeeper() {
    drawRoundRect(Shorts, Offset(166f, 128f), Size(11f, 28f), CornerRadius(4f))
    drawRoundRect(Shorts, Offset(183f, 128f), Size(11f, 28f), CornerRadius(4f))
    drawLine(BihBlue, Offset(167f, 104f), Offset(150f, 78f), 9f, StrokeCap.Round)
    drawLine(BihBlue, Offset(193f, 104f), Offset(210f, 78f), 9f, StrokeCap.Round)
    drawRoundRect(BihBlue, Offset(162f, 98f), Size(36f, 36f), CornerRadius(10f))
    drawLine(BihYellow, Offset(162f, 108f), Offset(198f, 108f), 5f)
    drawCircle(Skin, 12f, Offset(180f, 86f))
    drawArc(Hair, 180f, 180f, useCenter = true, topLeft = Offset(168f, 74f), size = Size(24f, 24f))
    for (x in listOf(148f, 212f)) {
        drawCircle(BihYellow, 8.5f, Offset(x, 74f))
        drawCircle(GloveEdge, 8.5f, Offset(x, 74f), style = Stroke(2f))
    }
}

private fun DrawScope.drawBall(center: Offset, scale: Float) {
    val r = 12f * scale
    drawCircle(Chalk, r, center)
    drawCircle(Color(0xFF1B1B1B), r, center, style = Stroke(1.5f))
    val k = scale
    val patch = Path().apply {
        moveTo(center.x, center.y - 6f * k)
        lineTo(center.x + 5.5f * k, center.y - 2f * k)
        lineTo(center.x + 3.4f * k, center.y + 4.4f * k)
        lineTo(center.x - 3.4f * k, center.y + 4.4f * k)
        lineTo(center.x - 5.5f * k, center.y - 2f * k)
        close()
    }
    drawPath(patch, Color(0xFF1B1B1B))
}
