package ba.golkviz.ui.components

import androidx.compose.runtime.Composable
import ba.golkviz.game.AnswerMode
import ba.golkviz.game.Question

/** Odgovori ispod pitanja: ponuđeni odgovori ili slaganje riječi (upis broja ima svoj brojčanik). */
@Composable
fun AnswerArea(question: Question, onAnswer: (String) -> Unit) {
    if (question.mode == AnswerMode.ORDER) {
        WordOrder(question.options, onSubmit = onAnswer)
    } else {
        AnswerGrid(question.options, onPick = onAnswer)
    }
}
