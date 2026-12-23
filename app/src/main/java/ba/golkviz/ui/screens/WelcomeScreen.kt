package ba.golkviz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.data.ParentSettings
import ba.golkviz.data.Player
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.Brand
import ba.golkviz.ui.components.DragonBanner
import ba.golkviz.ui.components.GolTextField
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/**
 * Prvo pokretanje: ime i prezime (nije obavezno) i ko igra (za tekstove "Pobijedila/Pobijedio si!").
 * Ime ostaje samo na telefonu.
 */
@Composable
fun WelcomeScreen(onChoose: (player: Player, firstName: String, lastName: String) -> Unit) {
    var first by rememberSaveable { mutableStateOf("") }
    var last by rememberSaveable { mutableStateOf("") }

    ScreenColumn(scrollable = true) {
        DragonBanner(height = 150.dp)
        Text("Dobro došli u ${Brand.NAME}!", style = MaterialTheme.typography.headlineMedium, color = BihYellow, textAlign = TextAlign.Center)
        Text(Brand.MOTTO, style = MaterialTheme.typography.bodyLarge, color = Muted)

        Text("Kako se zoveš?", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GolTextField(
                first, { first = it.take(ParentSettings.NAME_MAX) }, "Ime",
                Modifier.weight(1f), words = true, imeAction = ImeAction.Next,
            )
            GolTextField(
                last, { last = it.take(ParentSettings.NAME_MAX) }, "Prezime",
                Modifier.weight(1f), words = true, imeAction = ImeAction.Done,
            )
        }

        Text("Ko igra?", style = MaterialTheme.typography.titleLarge)
        BigButton("⚽ Djevojčica", onClick = { onChoose(Player.GIRL, first, last) })
        BigButton("⚽ Dječak", onClick = { onChoose(Player.BOY, first, last) }, color = BihBlue, textColor = Chalk)
        Text(
            "Ime nije obavezno i ostaje samo na ovom telefonu. Sve se može promijeniti kod roditelja (👤 Roditelji).",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun WelcomePreview() = GolKvizTheme { WelcomeScreen { _, _, _ -> } }
