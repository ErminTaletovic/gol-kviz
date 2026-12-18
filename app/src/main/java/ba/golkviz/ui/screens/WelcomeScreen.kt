package ba.golkviz.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ba.golkviz.data.Player
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.GoalScene
import ba.golkviz.ui.components.SceneMode
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Prvo pokretanje: ko igra? (za tekstove "Pobijedila/Pobijedio si!"). */
@Composable
fun WelcomeScreen(onChoose: (Player) -> Unit) {
    ScreenColumn {
        GoalScene(SceneMode.IDLE, Modifier.weight(1f, fill = false))
        Text("Dobro došli u GOL!", style = MaterialTheme.typography.headlineMedium, color = BihYellow, textAlign = TextAlign.Center)
        Text("Ko igra?", style = MaterialTheme.typography.titleLarge)
        BigButton("⚽ Djevojčica", onClick = { onChoose(Player.GIRL) })
        BigButton("⚽ Dječak", onClick = { onChoose(Player.BOY) }, color = BihBlue, textColor = Chalk)
        Text(
            "Može se promijeniti kasnije kod roditelja (👤 Roditelji).",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun WelcomePreview() = GolKvizTheme { WelcomeScreen {} }
