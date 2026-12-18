package ba.golkviz.ui

import ba.golkviz.game.Question

/** Šta je trenutno na ekranu. Svaki ekran dobija samo podatke koji mu trebaju. */
sealed interface GameState {

    /** Kratko, dok se učitava spremljeni napredak. */
    data object Loading : GameState

    data object Home : GameState

    data class Asking(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    data class Scored(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    data class Missed(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    /** Kraj runde. [newTables] nije prazan ako je ova runda otključala nove tablice. */
    data class Won(val newTables: Set<Int>) : GameState
}
