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

    /**
     * Unos roditeljskog PIN-a. [attempt] raste sa svakim pokušajem, da se polje
     * isprazni i kad se ista greška ponovi.
     */
    data class PinEntry(val stage: PinStage, val error: String? = null, val attempt: Int = 0) : GameState

    /** Roditeljski ekran (iza PIN-a). */
    data object Parent : GameState
}

enum class PinStage { CREATE, CONFIRM, UNLOCK }
