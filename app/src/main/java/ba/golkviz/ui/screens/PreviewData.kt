package ba.golkviz.ui.screens

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.Question

/** Primjer pitanja samo za @Preview u Android Studiju. */
internal val sampleQuestion = Question(
    factKey = "7x8",
    text = "7 × 8 = ?",
    answer = "56",
    options = listOf("54", "56", "48", "63"),
    hint = "7 × 5 + 7 × 3 = 35 + 21",
    solution = "7 × 8 = 56",
    mode = AnswerMode.CHOICES,
)
