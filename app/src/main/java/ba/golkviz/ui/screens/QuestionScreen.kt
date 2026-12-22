package ba.golkviz.ui.screens

import androidx.compose.ui.Alignment
import ba.golkviz.ui.components.HintBox
import ba.golkviz.ui.components.GlassCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import ba.golkviz.ui.components.playRhythm
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import ba.golkviz.ui.components.AnswerArea
import ba.golkviz.ui.components.QuestionPicture
import ba.golkviz.ui.questionStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ba.golkviz.game.AnswerMode
import ba.golkviz.game.Question
import ba.golkviz.ui.components.GoalDots
import ba.golkviz.ui.components.NumberPad
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

private const val MAX_DIGITS = 3

/** Pitanje: golman, račun, odgovori (ponuđeni ili upis) i pomoć na dodir. */
@Composable
fun QuestionScreen(
    question: Question,
    goals: Int,
    goalsToWin: Int,
    onNote: (Int) -> Unit = {},
    onAnswer: (String) -> Unit,
) {
    var typed by remember(question) { mutableStateOf("") }
    var showHint by remember(question) { mutableStateOf(false) }
    val typing = question.mode == AnswerMode.TYPING

    ScreenColumn {
        GoalDots(scored = goals, total = goalsToWin)
        QuestionPicture(question, Modifier.weight(1f, fill = false), onNote = onNote)

        // Kod upisa se broj pojavljuje umjesto upitnika: 7 × 8 = 5_
        val shown = if (typing && typed.isNotEmpty()) question.text.replace("?", typed) else question.text
        GlassCard(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(shown, style = questionStyle(question.text), color = Chalk, textAlign = TextAlign.Center)
        }

        if (typing) {
            NumberPad(
                onDigit = { if (typed.length < MAX_DIGITS) typed += it },
                onDelete = { typed = typed.dropLast(1) },
                onSubmit = { onAnswer(typed) },
                canSubmit = typed.isNotEmpty(),
            )
        } else {
            AnswerArea(question, onAnswer, onNote)
        }

        val rhythm = question.rhythm
        if (rhythm != null && rhythm.symbols.size > 1) {
            val scope = rememberCoroutineScope()
            TextButton(onClick = { scope.launch { playRhythm(rhythm, onNote) } }) {
                Text("🔊 Poslušaj ritam", style = MaterialTheme.typography.bodyLarge, color = BihYellow)
            }
        }

        if (showHint) {
            HintBox(question.hint)
        } else {
            TextButton(onClick = { showHint = true }) {
                Text("💡 Treba ti pomoć?", style = MaterialTheme.typography.bodyLarge, color = Muted)
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ChoicesPreview() = GolKvizTheme { QuestionScreen(sampleQuestion, 2, 5, onAnswer = {}) }

@Preview(showSystemUi = true)
@Composable
private fun TypingPreview() = GolKvizTheme {
    QuestionScreen(sampleQuestion.copy(mode = AnswerMode.TYPING), 3, 5, onAnswer = {})
}
