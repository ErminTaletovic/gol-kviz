package ba.golkviz.ui.components

import ba.golkviz.ui.theme.Muted
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.Chalk

private const val DELETE = "⌫"
private const val SUBMIT = "✔"

/**
 * Veliki brojčanik za upis odgovora. Lakši za dijete od sistemske tastature
 * i ne prekriva pitanje. Sam ne pamti unos – to radi ekran koji ga koristi.
 */
@Composable
fun NumberPad(
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
    canSubmit: Boolean,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(DELETE, "0", SUBMIT),
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val weight = Modifier.weight(1f)
                    when (key) {
                        DELETE -> BigButton(key, onDelete, weight, color = Color.Transparent, textColor = Muted)
                        SUBMIT -> BigButton(key, onSubmit, weight, enabled = canSubmit)
                        else -> GlassButton(key, { onDigit(key[0]) }, weight)
                    }
                }
            }
        }
    }
}

