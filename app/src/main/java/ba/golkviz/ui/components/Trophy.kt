package ba.golkviz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import ba.golkviz.ui.theme.BihYellow

private val GoldLight = Color(0xFFFFE680)
private val GoldDark = Color(0xFFD9A400)
private val Wood = Color(0xFF6B3F12)

/** Zlatni pehar (crta se u prostoru 120 × 140). */
@Composable
fun Trophy(modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(120f / 140f)) {
        scale(size.width / 120f, pivot = Offset.Zero) {
            val handles = Stroke(7f)
            drawPath(Path().apply { moveTo(32f, 22f); cubicTo(8f, 22f, 8f, 56f, 38f, 60f) }, GoldDark, style = handles)
            drawPath(Path().apply { moveTo(88f, 22f); cubicTo(112f, 22f, 112f, 56f, 82f, 60f) }, GoldDark, style = handles)

            val cup = Path().apply {
                moveTo(28f, 10f); lineTo(92f, 10f); lineTo(92f, 38f)
                cubicTo(92f, 68f, 76f, 84f, 60f, 86f)
                cubicTo(44f, 84f, 28f, 68f, 28f, 38f)
                close()
            }
            drawPath(cup, Brush.horizontalGradient(listOf(GoldLight, GoldDark), 28f, 92f))
            drawPath(
                Path().apply { moveTo(40f, 16f); lineTo(40f, 40f); cubicTo(40f, 56f, 46f, 66f, 52f, 72f) },
                Color(0xCCFFF6C4), style = Stroke(5f, cap = StrokeCap.Round),
            )

            drawRect(GoldDark, Offset(53f, 85f), Size(14f, 18f))
            drawRoundRect(Color(0xFFE8B600), Offset(38f, 102f), Size(44f, 12f), CornerRadius(3f))
            drawRoundRect(Wood, Offset(30f, 114f), Size(60f, 16f), CornerRadius(3f))
            drawRoundRect(BihYellow, Offset(44f, 118f), Size(32f, 7f), CornerRadius(2f))
        }
    }
}
