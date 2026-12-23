package ba.golkviz.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import kotlin.math.ceil

/** Koliko sekundi se čeka prije automatskog prelaska na sljedeće pitanje / penal. */
const val AUTO_NEXT_SECONDS = 5

/** Traka vremena: puna na početku, prazna kad istekne (penali i automatski "DALJE"). */
@Composable
fun TimerBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 14.dp) {
    val shape = RoundedCornerShape(height / 2)
    Box(modifier.fillMaxWidth().height(height).background(Chalk.copy(alpha = 0.2f), shape)) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0.001f, 1f))
                .background(if (fraction > 0.3f) BihYellow else Chalk, shape)
        )
    }
}

/**
 * Dugme koje se samo "pritisne" nakon [seconds] sekundi, a može se tapnuti i ranije.
 * Iznad je traka koja se prazni (kao kod penala), na dugmetu odbrojavanje: "DALJE · 4".
 * [key] = novo odbrojavanje kad se promijeni (npr. novo pitanje).
 */
@Composable
fun AutoNextButton(text: String, onClick: () -> Unit, key: Any?, seconds: Int = AUTO_NEXT_SECONDS) {
    val left = remember(key) { Animatable(1f) }
    val currentOnClick by rememberUpdatedState(onClick)
    LaunchedEffect(key) {
        left.animateTo(0f, tween(seconds * 1000, easing = LinearEasing))
        currentOnClick()
    }
    val secondsLeft = ceil(left.value * seconds).toInt().coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TimerBar(left.value, height = 8.dp)
        BigButton("$text · $secondsLeft", onClick = onClick)
    }
}
