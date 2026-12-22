package ba.golkviz.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import ba.golkviz.R
import ba.golkviz.ui.theme.Chalk

/*
 * Zajedničko crtanje notnog zapisa (StaffView, RhythmView, SignView).
 * Sve se crta u zamišljenom prostoru širine w i visine 100; linije su na y = 30, 40, 50, 60, 70.
 */

internal val Ink = Color(0xFF1B1B1B)
internal val MusicFont = FontFamily(Font(R.font.noto_music))
internal const val NOTATION_H = 100f

/** Bijela kartica s pet linija. */
internal fun DrawScope.paper(w: Float) {
    drawRoundRect(Chalk, size = Size(w, NOTATION_H), cornerRadius = CornerRadius(10f))
    for (i in 0..4) drawLine(Ink, Offset(8f, 30f + i * 10f), Offset(w - 8f, 30f + i * 10f), 1.2f)
}

/** Glava note (pomalo nakošena elipsa); prazna za cijelu i polovinku. */
internal fun DrawScope.noteHead(x: Float, y: Float, hollow: Boolean = false, color: Color = Ink) {
    rotate(-20f, Offset(x, y)) {
        if (hollow) {
            drawOval(color, Offset(x - 6.5f, y - 4.5f), Size(13f, 9f), style = Stroke(2f))
        } else {
            drawOval(color, Offset(x - 6.5f, y - 4.5f), Size(13f, 9f))
        }
    }
}

/** Vrat note: gore (desno od glave) ili dolje (lijevo od glave), dug 3,5 razmaka. */
internal fun DrawScope.noteStem(x: Float, y: Float, up: Boolean = true, color: Color = Ink) {
    if (up) {
        drawLine(color, Offset(x + 5.8f, y - 1f), Offset(x + 5.8f, y - 35f), 1.4f)
    } else {
        drawLine(color, Offset(x - 5.8f, y + 1f), Offset(x - 5.8f, y + 35f), 1.4f)
    }
}

/** Zastavica osminke na vratu koji ide gore (vrh vrata na [stemTop]). */
internal fun DrawScope.noteFlag(x: Float, stemTop: Float, color: Color = Ink) {
    val s = x + 5.8f
    val path = Path().apply {
        moveTo(s, stemTop)
        cubicTo(s + 2f, stemTop + 7f, s + 10f, stemTop + 9f, s + 7f, stemTop + 19f)
        cubicTo(s + 8f, stemTop + 11f, s + 2f, stemTop + 10f, s, stemTop + 7f)
        close()
    }
    drawPath(path, color)
}

/** Četvrtinka na g1 (2. linija), vrat gore – "obična" nota uz znakove. */
internal fun DrawScope.quarterOnG(x: Float) {
    noteHead(x, 60f)
    noteStem(x, 60f)
}

/**
 * Znak iz fonta (izmjeren u px) nacrtan u zamišljenom prostoru:
 * visina reda teksta se preračuna na [lineHeight], a sredina reda dođe na (cx, cy).
 */
internal fun DrawScope.glyph(layout: TextLayoutResult, cx: Float, cy: Float, lineHeight: Float) {
    val k = lineHeight / layout.size.height
    scale(k, pivot = Offset(cx, cy)) {
        drawText(layout, topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f))
    }
}
