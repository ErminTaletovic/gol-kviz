package ba.golkviz.ui.components

import androidx.compose.runtime.Composable
import ba.golkviz.game.AnswerMode
import ba.golkviz.game.Question

/**
 * Odgovori ispod pitanja: ponuđeni odgovori, slaganje riječi ili klavijatura
 * (upis broja ima svoj brojčanik). [onNote] svira ton tapnute tipke.
 */
@Composable
fun AnswerArea(question: Question, onAnswer: (String) -> Unit, onNote: (Int) -> Unit = {}) {
    when (question.mode) {
        AnswerMode.ORDER -> WordOrder(question.options, onSubmit = onAnswer)
        AnswerMode.KEYBOARD -> PianoKeyboard(onKey = { midi -> onNote(midi); onAnswer(midi.toString()) })
        else -> AnswerGrid(question.options, onPick = onAnswer)
    }
}
