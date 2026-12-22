package ba.golkviz.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ba.golkviz.data.Pin
import ba.golkviz.ui.GameState
import ba.golkviz.ui.PinStage
import ba.golkviz.ui.components.GoalDots
import ba.golkviz.ui.components.NumberPad
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Unos roditeljskog PIN-a: pravljenje, potvrda ili otključavanje. Šalje se sam nakon 4. cifre. */
@Composable
fun PinScreen(entry: GameState.PinEntry, onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    var pin by remember(entry) { mutableStateOf("") }
    val title = when (entry.stage) {
        PinStage.CREATE -> "Smisli PIN od ${Pin.LENGTH} cifre"
        PinStage.CONFIRM -> "Ponovi isti PIN"
        PinStage.UNLOCK -> "Upiši roditeljski PIN"
    }

    ScreenColumn {
        Text("👤 Roditelji", style = MaterialTheme.typography.headlineMedium)
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        GoalDots(scored = pin.length, total = Pin.LENGTH)
        entry.error?.let { Text(it, color = BihYellow, textAlign = TextAlign.Center) }

        NumberPad(
            onDigit = { digit ->
                if (pin.length < Pin.LENGTH) {
                    pin += digit
                    if (pin.length == Pin.LENGTH) onSubmit(pin)
                }
            },
            onDelete = { pin = pin.dropLast(1) },
            onSubmit = { onSubmit(pin) },
            canSubmit = pin.length == Pin.LENGTH,
        )

        TextButton(onClick = onCancel) { Text("← Nazad", color = Muted) }
        if (entry.stage == PinStage.UNLOCK) {
            Text(
                "Zaboravljen PIN? Postavke telefona → Aplikacije → Bosanski Zmaj → Pohrana → Obriši podatke (briše i napredak).",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PinPreview() = GolKvizTheme {
    PinScreen(GameState.PinEntry(PinStage.UNLOCK, "Pogrešan PIN."), onSubmit = {}, onCancel = {})
}
