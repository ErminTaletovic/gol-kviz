package ba.golkviz.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ba.golkviz.game.Question

/** Slika iznad pitanja: sat (engleski), nota ili ritam (muzika), inače golman na golu. */
@Composable
fun QuestionPicture(question: Question, modifier: Modifier = Modifier, mode: SceneMode = SceneMode.IDLE) {
    val clock = question.clock
    val note = question.staffNote
    val rhythm = question.rhythm
    when {
        clock != null -> AnalogClock(clock, modifier)
        note != null -> StaffView(note, modifier)
        rhythm != null -> RhythmView(rhythm, modifier)
        else -> GoalScene(mode, modifier)
    }
}
