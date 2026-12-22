package ba.golkviz.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.components.PianoKeyboard
import ba.golkviz.game.AnswerMode
import ba.golkviz.ui.components.QuestionPicture
import ba.golkviz.ui.questionStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ba.golkviz.game.Question
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.GoalDots
import ba.golkviz.ui.components.SceneMode
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Netačan odgovor: golman uhvati loptu. Bez kazne i bez crvene boje; pokaže tačan račun. */
@Composable
fun MissScreen(question: Question, goals: Int, goalsToWin: Int, onNote: (Int) -> Unit = {}, onNext: () -> Unit) {
    ScreenColumn {
        GoalDots(scored = goals, total = goalsToWin)
        // kod sluha tonove ponovo pušta aplikacija; dugme "Ponovo" ostaje
        QuestionPicture(question, Modifier.weight(1f, fill = false), mode = SceneMode.SAVE, onNote = onNote, autoPlay = false)
        Text("Golman je odbranio!", style = MaterialTheme.typography.headlineMedium, color = Chalk)
        Text("Zapamti:", style = MaterialTheme.typography.bodyLarge, color = Muted)
        Text(question.solution, style = questionStyle(question.solution), color = Chalk, textAlign = TextAlign.Center)
        if (question.mode == AnswerMode.KEYBOARD) {
            // tačna tipka obilježena žuto, da vidi gdje je
            PianoKeyboard(onKey = {}, highlight = question.answer.toIntOrNull(), enabled = false, height = 110.dp)
        }
        Text(
            "Ovo pitanje ti se vraća malo kasnije – tad ga zabij! ⚽",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted,
            textAlign = TextAlign.Center,
        )
        BigButton("DALJE", onClick = onNext)
    }
}

@Preview(showSystemUi = true)
@Composable
private fun MissPreview() = GolKvizTheme { MissScreen(sampleQuestion, 2, 5, onNext = {}) }
