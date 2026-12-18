package ba.golkviz.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ba.golkviz.game.Question

/** Slika iznad pitanja: sat kod "telling the time", inače golman na golu. */
@Composable
fun QuestionPicture(question: Question, modifier: Modifier = Modifier, mode: SceneMode = SceneMode.IDLE) {
    val clock = question.clock
    if (clock != null) AnalogClock(clock, modifier) else GoalScene(mode, modifier)
}
