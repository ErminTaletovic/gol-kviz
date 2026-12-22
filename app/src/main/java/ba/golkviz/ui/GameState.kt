package ba.golkviz.ui

import ba.golkviz.game.Question

/** Šta je trenutno na ekranu. Svaki ekran dobija samo podatke koji mu trebaju. */
sealed interface GameState {

    /** Kratko, dok se učitava spremljeni napredak. */
    data object Loading : GameState

    data object Home : GameState

    /** Prvo pokretanje: "Ko igra?" (djevojčica / dječak). */
    data object Welcome : GameState

    data class Asking(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    data class Scored(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    data class Missed(val question: Question, val goals: Int, val goalsToWin: Int) : GameState

    /** Kraj runde. [newTables] nije prazan ako je ova runda otključala nove tablice. */
    data class Won(val newTables: Set<Int>) : GameState

    /** Engleski: kratka lekcija i izbor teme (to be, množina). */
    data object EnglishMenu : GameState

    /** Muzika: kratka lekcija i izbor teme (note na linijama, klavijatura). */
    data object MusicMenu : GameState

    /** Zmajevi: kviz o reprezentaciji BiH, izbor teme. */
    data object ZmajeviMenu : GameState

    /** Sviranje: izbor pjesme. */
    data object SongList : GameState

    /**
     * Sviranje pjesme notu po notu. [position] je nota koju treba odsvirati;
     * [wrongTick] raste sa svakom greškom (da ekran pokaže "Ups!").
     */
    data class Playing(val melody: Int, val position: Int, val mistakes: Int, val wrongTick: Int = 0) : GameState

    /** Pjesma odsvirana do kraja. [mistakes] = null kad je dijete sviralo "sa mnom" i samo procijenilo. */
    data class SongDone(val melody: Int, val mistakes: Int?, val clean: Boolean) : GameState

    /** Penal-serija: pitanje s tajmerom. [results] su dosadašnji penali (true = gol). */
    data class Shootout(val question: Question, val results: List<Boolean>, val kicks: Int, val seconds: Int) : GameState

    /** Ishod jednog penala. [timedOut] = isteklo vrijeme. */
    data class ShootoutKick(
        val question: Question,
        val goal: Boolean,
        val timedOut: Boolean,
        val results: List<Boolean>,
        val kicks: Int,
    ) : GameState

    /** Kraj penal-serije. */
    data class ShootoutEnd(val results: List<Boolean>, val kicks: Int) : GameState {
        val scored: Int get() = results.count { it }
    }

    /**
     * Unos roditeljskog PIN-a. [attempt] raste sa svakim pokušajem, da se polje
     * isprazni i kad se ista greška ponovi.
     */
    data class PinEntry(val stage: PinStage, val error: String? = null, val attempt: Int = 0) : GameState

    /** Roditeljski ekran (iza PIN-a). */
    data object Parent : GameState
}

enum class PinStage { CREATE, CONFIRM, UNLOCK }
