package ba.golkviz.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import ba.golkviz.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zmaj preko cijele širine početnog ekrana, s animacijom: povremeno izbaci plamen,
 * oko mu zasvijetli, a iz doline se dižu žar-iskre.
 *
 * Slika se crta NEIZMIJENJENA i cijela (omjer 2:1, bez obrezivanja), a animacija je poseban
 * sloj preko nje. Sve koordinate ispod su u pikselima originalne slike (1774 × 887).
 */
@Composable
fun DragonHero(modifier: Modifier = Modifier, timeMillis: Long? = null) {
    val image = ImageBitmap.imageResource(R.drawable.zmaj_banner)
    val transition = rememberInfiniteTransition(label = "zmaj")
    val fireT by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(FIRE_PERIOD_MS, easing = LinearEasing), RepeatMode.Restart), label = "vatra",
    )
    val emberT by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(EMBER_PERIOD_MS, easing = LinearEasing), RepeatMode.Restart), label = "iskre",
    )
    // timeMillis služi testovima/snimcima: fiksan trenutak animacije
    val fire = timeMillis?.let { (it % FIRE_PERIOD_MS) / FIRE_PERIOD_MS.toFloat() } ?: fireT
    val ember = timeMillis?.let { (it % EMBER_PERIOD_MS) / EMBER_PERIOD_MS.toFloat() } ?: emberT

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(IMG_W / IMG_H)
            .semantics { contentDescription = "Plavo-žuti zmaj s ljiljanima bljuje vatru iznad planina" },
    ) {
        drawImage(
            image,
            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
            filterQuality = FilterQuality.High,
        )
        scale(size.width / IMG_W, size.height / IMG_H, pivot = Offset.Zero) {
            drawEmbers(ember)
            drawEyeGlow(fire * FIRE_PERIOD_MS / 1000f)
            drawFire(fire * FIRE_PERIOD_MS / 1000f)
        }
    }
}

private const val IMG_W = 1774f
private const val IMG_H = 887f
private const val FIRE_PERIOD_MS = 4200
private const val EMBER_PERIOD_MS = 9000

private val Mouth = Offset(1082f, 380f)   // otvorena usta (izmjereno na slici)
private val Eye = Offset(1040f, 312f)     // žuto oko

private const val FIRE_PARTICLES = 90
private const val FIRE_EMIT_S = 1.3f      // koliko dugo bljuje u jednom ciklusu
private const val FIRE_LIFE_S = 0.75f     // koliko traje jedan plamičak
private const val FIRE_ANGLE = 0.22f      // smjer: udesno, malo prema dolje (radijani)

/** Pseudoslučajan broj 0..1 za čestice: isti svaki put, pa animacija ne treba stanje. */
private fun rnd(i: Int, salt: Int): Float {
    var x = i * 374761393 + salt * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    return ((x xor (x ushr 16)) and 0xFFFF) / 65535f
}

/** Plamen iz usta: čestice lete udesno, rastu i hlade se (bijelo-žuto → narandžasto → crveno). */
private fun DrawScope.drawFire(t: Float) {
    for (i in 0 until FIRE_PARTICLES) {
        val born = i / FIRE_PARTICLES.toFloat() * FIRE_EMIT_S
        val age = (t - born) / FIRE_LIFE_S
        if (age < 0f || age > 1f) continue
        val angle = FIRE_ANGLE + (rnd(i, 1) - 0.5f) * 0.5f
        val speed = 480f + rnd(i, 2) * 260f
        val dist = speed * FIRE_LIFE_S * age
        val wobble = sin((age * 6f + rnd(i, 3) * 6f).toDouble()).toFloat() * 10f * age
        val center = Offset(
            Mouth.x + cos(angle) * dist,
            Mouth.y + sin(angle) * dist + wobble - 25f * age * age, // vrh plamena se malo diže
        )
        val radius = 14f + 70f * age * (0.7f + 0.6f * rnd(i, 4))
        val alpha = (1f - age) * (if (age < 0.08f) age / 0.08f else 1f)
        val core = lerpColor(Color(0xFFFFF6C0), Color(0xFFFF8A00), age)
        val edge = lerpColor(Color(0xFFFFB000), Color(0xFFB81800), age)
        drawCircle(
            Brush.radialGradient(
                listOf(core.copy(alpha = alpha), edge.copy(alpha = alpha * 0.7f), Color.Transparent),
                center = center, radius = radius,
            ),
            radius = radius, center = center, blendMode = BlendMode.Plus,
        )
    }
    // sjaj u ustima dok bljuje
    val glow = when {
        t < 0.1f -> t / 0.1f
        t < FIRE_EMIT_S -> 1f
        t < FIRE_EMIT_S + 0.4f -> 1f - (t - FIRE_EMIT_S) / 0.4f
        else -> 0f
    }
    if (glow > 0f) {
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFD27A).copy(alpha = 0.55f * glow), Color.Transparent), Mouth, 70f),
            radius = 70f, center = Mouth, blendMode = BlendMode.Plus,
        )
    }
}

/** Oko zasvijetli malo prije nego što bljune vatru. */
private fun DrawScope.drawEyeGlow(t: Float) {
    val cycle = FIRE_PERIOD_MS / 1000f
    val before = (t - (cycle - 0.8f)).coerceAtLeast(0f) / 0.8f   // zadnjih 0,8 s ciklusa: pali se
    val during = if (t < FIRE_EMIT_S) 1f - t / FIRE_EMIT_S else 0f // gasi se dok bljuje
    val a = maxOf(before, during).coerceIn(0f, 1f)
    if (a <= 0f) return
    drawCircle(
        Brush.radialGradient(listOf(Color(0xFFFFF0A0).copy(alpha = 0.8f * a), Color.Transparent), Eye, 26f),
        radius = 26f, center = Eye, blendMode = BlendMode.Plus,
    )
}

/** Žar-iskre se polako dižu iz doline i trepere. */
private fun DrawScope.drawEmbers(t: Float) {
    for (i in 0 until 26) {
        val phase = (t + rnd(i, 10)) % 1f
        val x = 80f + rnd(i, 11) * (IMG_W - 160f) + sin((phase * 2 * PI * 1.5 + i).toDouble()).toFloat() * 18f
        val y = IMG_H + 20f - phase * (IMG_H * 0.55f)
        val twinkle = 0.55f + 0.45f * sin((phase * 2 * PI * 4 + i * 1.7).toDouble()).toFloat()
        val a = twinkle * (1f - phase)
        val r = 4f + rnd(i, 12) * 5f
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFFC040).copy(alpha = a), Color.Transparent), Offset(x, y), r * 3f),
            radius = r * 3f, center = Offset(x, y), blendMode = BlendMode.Plus,
        )
    }
}

private fun lerpColor(a: Color, b: Color, f: Float) = Color(
    red = a.red + (b.red - a.red) * f,
    green = a.green + (b.green - a.green) * f,
    blue = a.blue + (b.blue - a.blue) * f,
    alpha = 1f,
)
