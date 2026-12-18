package ba.golkviz.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.golkviz.data.InMemoryProgressStore
import ba.golkviz.data.ProgressStore
import ba.golkviz.data.SavedData
import ba.golkviz.game.AnswerResult
import ba.golkviz.game.FactStats
import ba.golkviz.game.MultiplicationGenerator
import ba.golkviz.game.Progress
import ba.golkviz.game.Round
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Most između logike igre (game/), spremanja (data/) i ekrana (ui/). Kao ViewModel u MVVM-u:
 * ekrani čitaju stanje, a akcije djeteta pozivaju metode ispod.
 *
 * @param store gdje se napredak čuva (na telefonu: DataStoreProgressStore)
 * @param today današnji datum; u testovima se može "pomjeriti"
 */
class GameViewModel(
    private val store: ProgressStore = InMemoryProgressStore(),
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    var state: GameState by mutableStateOf(GameState.Loading)
        private set

    var progress: Progress by mutableStateOf(Progress())
        private set

    var goalsToday: Int by mutableIntStateOf(0)
        private set

    /** Zvuk uključen/isključen (bira se na početnom ekranu). */
    var soundOn: Boolean by mutableStateOf(true)
        private set

    /** Pokušaji i promašaji po računu: teži računi dolaze češće (pametno ponavljanje). */
    var stats: Map<String, FactStats> by mutableStateOf(emptyMap())
        private set

    private var day: LocalDate = today()
    private var round: Round? = null

    init {
        viewModelScope.launch {
            val saved = store.load()
            progress = saved.progress
            goalsToday = if (saved.day == day) saved.goalsToday else 0 // novi dan, novi golovi
            soundOn = saved.soundOn
            stats = saved.stats
            state = GameState.Home
        }
    }

    fun toggleSound() {
        soundOn = !soundOn
        persist()
    }

    fun play() {
        if (state == GameState.Loading) return
        val newRound = Round(MultiplicationGenerator.forProgress(progress, stats))
        round = newRound
        state = GameState.Asking(newRound.current, newRound.goals, newRound.goalsToWin)
    }

    fun answer(input: String) {
        val r = round ?: return
        if (state !is GameState.Asking) return // zaštita od duplog tapa

        val result = r.answer(input)
        val key = result.question.factKey
        stats = stats + (key to (stats[key] ?: FactStats()).record(result is AnswerResult.Goal))

        state = when (result) {
            is AnswerResult.Goal -> {
                countGoal()
                GameState.Scored(result.question, r.goals, r.goalsToWin)
            }
            is AnswerResult.Miss -> GameState.Missed(result.question, r.goals, r.goalsToWin)
        }
        persist()
    }

    /** Dugme DALJE na ekranu gola ili promašaja. */
    fun next() {
        val r = round ?: return
        if (r.isFinished) {
            finishRound(r)
        } else {
            r.next()
            state = GameState.Asking(r.current, r.goals, r.goalsToWin)
        }
    }

    fun goHome() {
        round = null
        state = GameState.Home
    }

    private fun countGoal() {
        val now = today()
        if (now != day) { // igra preko ponoći
            day = now
            goalsToday = 0
        }
        goalsToday++
    }

    private fun finishRound(r: Round) {
        val before = progress
        progress = progress.afterRound(r.accuracy)
        val unlocked = if (progress.level > before.level) progress.newestTables else emptySet()
        round = null
        state = GameState.Won(unlocked)
        persist()
    }

    /** Sprema trenutno stanje u pozadini. Podaci se uzmu odmah, pa kasnije promjene ne smetaju. */
    private fun persist() {
        val data = SavedData(progress, day, goalsToday, soundOn, stats)
        viewModelScope.launch { store.save(data) }
    }
}
