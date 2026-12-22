package ba.golkviz.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import ba.golkviz.data.Player
import ba.golkviz.ui.components.AnswerArea
import ba.golkviz.ui.components.QuestionPicture
import ba.golkviz.ui.questionStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.GameState
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.Confetti
import ba.golkviz.ui.components.GoalScene
import ba.golkviz.ui.components.PenaltyMarks
import ba.golkviz.ui.components.PopIn
import ba.golkviz.ui.components.SceneMode
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.components.Trophy
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Penal: pitanje s tajmerom. Kad traka istekne, golman brani. */
@Composable
fun ShootoutScreen(
    state: GameState.Shootout,
    onAnswer: (String) -> Unit,
    onTimeout: () -> Unit,
    onNote: (Int) -> Unit = {},
) {
    val timeLeft = remember(state.results.size) { Animatable(1f) }
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(state.results.size) {
        timeLeft.animateTo(0f, tween(state.seconds * 1000, easing = LinearEasing))
        currentOnTimeout()
    }

    ScreenColumn {
        Text("PENAL ${state.results.size + 1} od ${state.kicks}", style = MaterialTheme.typography.titleLarge, color = BihYellow)
        PenaltyMarks(state.results, state.kicks)
        QuestionPicture(state.question, Modifier.weight(1f, fill = false), onNote = onNote)
        Text(state.question.text, style = questionStyle(state.question.text), textAlign = TextAlign.Center)

        // Traka vremena: puna na početku, prazna kad istekne
        Box(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(Chalk.copy(alpha = 0.2f), RoundedCornerShape(7.dp))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(timeLeft.value.coerceAtLeast(0.001f))
                    .background(if (timeLeft.value > 0.3f) BihYellow else Chalk, RoundedCornerShape(7.dp))
            )
        }

        AnswerArea(state.question, onAnswer, onNote)
    }
}

/** Ishod jednog penala: gol, odbrana ili isteklo vrijeme. */
@Composable
fun ShootoutKickScreen(state: GameState.ShootoutKick, onNext: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            PenaltyMarks(state.results, state.kicks)
            GoalScene(if (state.goal) SceneMode.GOAL else SceneMode.SAVE, Modifier.weight(1f, fill = false))
            val title = when {
                state.goal -> "GOL!"
                state.timedOut -> "Isteklo vrijeme!"
                else -> "Odbranjeno!"
            }
            PopIn {
                Text(
                    title,
                    style = if (state.goal) MaterialTheme.typography.displayLarge else MaterialTheme.typography.headlineMedium,
                    color = if (state.goal) BihYellow else Chalk,
                )
            }
            Text(state.question.solution, style = questionStyle(state.question.solution), textAlign = TextAlign.Center)
            val last = state.results.size >= state.kicks
            BigButton(if (last) "REZULTAT" else "SLJEDEĆI PENAL", onClick = onNext)
        }
        if (state.goal) Confetti(Modifier.fillMaxSize(), count = 24)
    }
}

/** Kraj serije: koliko je penala zabila. */
@Composable
fun ShootoutEndScreen(state: GameState.ShootoutEnd, player: Player, onHome: () -> Unit) {
    val praise = when {
        state.scored == state.kicks -> "Savršeno! Svi penali u mrežu! 🏆"
        state.scored >= 3 -> "Bravo, ${player.say("dobila", "dobio")} si penal-seriju!"
        else -> "Dobar pokušaj – sljedeći put još bolje!"
    }
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            if (state.scored >= 3) PopIn { Trophy(Modifier.height(130.dp)) }
            Text("PENAL-SERIJA", style = MaterialTheme.typography.titleLarge, color = BihYellow)
            PenaltyMarks(state.results, state.kicks)
            Text(
                "${player.say("Zabila", "Zabio")} si ${state.scored} od ${state.kicks} penala!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(praise, style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
            BigButton("POČETNA", onClick = onHome)
        }
        if (state.scored >= 3) Confetti(Modifier.fillMaxSize())
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ShootoutPreview() = GolKvizTheme {
    ShootoutScreen(GameState.Shootout(sampleQuestion, listOf(true, false), 5, 10), onAnswer = {}, onTimeout = {})
}

@Preview(showSystemUi = true)
@Composable
private fun ShootoutEndPreview() = GolKvizTheme {
    ShootoutEndScreen(GameState.ShootoutEnd(listOf(true, true, false, true, true), 5), Player.BOY, onHome = {})
}
