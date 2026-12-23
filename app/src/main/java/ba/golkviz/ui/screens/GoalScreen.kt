package ba.golkviz.ui.screens

import ba.golkviz.ui.components.AutoNextButton
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import ba.golkviz.ui.questionStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ba.golkviz.game.Question
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.Confetti
import ba.golkviz.ui.components.GoalDots
import ba.golkviz.ui.components.GoalScene
import ba.golkviz.ui.components.PopIn
import ba.golkviz.ui.components.SceneMode
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme

/** Tačan odgovor: lopta u mreži, golman na pogrešnoj strani, konfeti i "GOL!". */
@Composable
fun GoalScreen(question: Question, goals: Int, goalsToWin: Int, onNext: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            GoalDots(scored = goals, total = goalsToWin)
            GoalScene(SceneMode.GOAL, Modifier.weight(1f, fill = false))
            PopIn { Text("GOL!", style = MaterialTheme.typography.displayLarge, color = BihYellow) }
            Text(question.solution, style = questionStyle(question.solution), textAlign = TextAlign.Center)
            // zadnji gol vodi na pehar: tu dijete samo klikne; inače samo dalje za 5 s (ili klik)
            if (goals >= goalsToWin) {
                BigButton("PEHAR 🏆", onClick = onNext)
            } else {
                AutoNextButton("DALJE", onClick = onNext, key = question to goals)
            }
        }
        Confetti(Modifier.fillMaxSize())
    }
}

@Preview(showSystemUi = true)
@Composable
private fun GoalPreview() = GolKvizTheme { GoalScreen(sampleQuestion, 3, 5, onNext = {}) }
