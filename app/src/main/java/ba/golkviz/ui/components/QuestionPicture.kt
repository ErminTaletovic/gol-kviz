package ba.golkviz.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ba.golkviz.game.Question

/**
 * Slika iznad pitanja: sat (engleski), nota, ritam ili znak (muzika), kartica za slušanje (sluh),
 * inače golman na golu. [onNote] svira tonove kod pitanja za sluh.
 */
@Composable
fun QuestionPicture(
    question: Question,
    modifier: Modifier = Modifier,
    mode: SceneMode = SceneMode.IDLE,
    onNote: (Int) -> Unit = {},
    autoPlay: Boolean = true,
) {
    val clock = question.clock
    val note = question.staffNote
    val rhythm = question.rhythm
    val sign = question.sign
    val listen = question.listen
    when {
        listen != null -> ListenCard(listen, onNote, modifier, autoPlay)
        sign != null -> SignView(sign, modifier)
        clock != null -> AnalogClock(clock, modifier)
        note != null -> StaffView(note, modifier)
        rhythm != null -> RhythmView(rhythm, modifier)
        else -> GoalScene(mode, modifier)
    }
}
