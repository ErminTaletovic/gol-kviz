package ba.golkviz.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.golkviz.data.InMemoryProgressStore
import ba.golkviz.data.ParentSettings
import ba.golkviz.data.Pin
import ba.golkviz.data.Player
import ba.golkviz.data.ProgressStore
import ba.golkviz.data.SavedData
import ba.golkviz.game.AnswerResult
import ba.golkviz.game.FactStats
import ba.golkviz.game.PenaltyShootout
import ba.golkviz.game.Progress
import ba.golkviz.game.Repetition
import ba.golkviz.game.Round
import ba.golkviz.game.Subject
import ba.golkviz.game.music.Melodies
import ba.golkviz.game.music.MelodyPractice
import ba.golkviz.game.music.NoteNaming
import ba.golkviz.game.music.PressResult
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Most između logike igre (game/), spremanja (data/) i ekrana (ui/). Kao ViewModel u MVVM-u:
 * ekrani čitaju stanje, a akcije djeteta i roditelja pozivaju metode ispod.
 *
 * @param store gdje se napredak čuva (na telefonu: DataStoreProgressStore)
 * @param today današnji datum; u testovima se može "pomjeriti"
 * @param nowMillis trenutno vrijeme, za blokadu nakon pogrešnih PIN-ova
 */
class GameViewModel(
    private val store: ProgressStore = InMemoryProgressStore(),
    val today: () -> LocalDate = { LocalDate.now() },
    private val nowMillis: () -> Long = { System.currentTimeMillis() },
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

    /** Postavke roditelja: nagrada, jačina ponavljanja, PIN. */
    var settings: ParentSettings by mutableStateOf(ParentSettings())
        private set

    private var day: LocalDate = today()
    private var round: Round? = null
    private var subject: Subject = Subject.MULTIPLICATION
    private var shootout: PenaltyShootout? = null

    // Roditeljski PIN
    private var firstPin: String? = null
    private var wrongPins = 0
    private var lockedUntil = 0L

    init {
        viewModelScope.launch {
            val saved = store.load()
            progress = saved.progress
            goalsToday = if (saved.day == day) saved.goalsToday else 0 // novi dan, novi golovi
            soundOn = saved.soundOn
            stats = saved.stats
            settings = saved.settings
            state = if (saved.settings.player == null) GameState.Welcome else GameState.Home
        }
    }

    // ---------------- Igra ----------------

    fun toggleSound() {
        soundOn = !soundOn
        persist()
    }

    /** Nova runda množenja ili dijeljenja, iz otključanih tablica. */
    fun play(subject: Subject = Subject.MULTIPLICATION) {
        if (state == GameState.Loading || state == GameState.Welcome) return
        this.subject = subject
        val newRound = Round(subject.generator(progress, stats, settings.repetition, settings.noteNaming))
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
        if (state !is GameState.Scored && state !is GameState.Missed) return // klik i tajmer u istom trenutku
        if (r.isFinished) {
            finishRound(r)
        } else {
            r.next()
            state = GameState.Asking(r.current, r.goals, r.goalsToWin)
        }
    }

    /** Ekran s kratkom lekcijom i izborom teme engleskog. */
    fun openEnglish() {
        if (state == GameState.Loading) return
        state = GameState.EnglishMenu
    }

    /** Kviz o reprezentaciji: izbor teme. */
    fun openZmajevi() {
        if (state == GameState.Loading) return
        state = GameState.ZmajeviMenu
    }

    // ---------------- Sviranje uz klavijaturu ----------------

    private var practice: MelodyPractice? = null

    fun openSongs() {
        if (state == GameState.Loading) return
        practice = null
        state = GameState.SongList
    }

    fun startSong(index: Int) {
        practice = MelodyPractice(Melodies.ALL[index])
        state = GameState.Playing(index, position = 0, mistakes = 0)
    }

    /** Pritisnuta tipka: s ekrana ili s prave klavijature (MIDI). Van sviranja se ignoriše. */
    fun pressNote(midi: Int) {
        val playing = state as? GameState.Playing ?: return
        val p = practice ?: return
        when (p.press(midi)) {
            PressResult.CORRECT -> state = playing.copy(position = p.position)
            PressResult.WRONG -> state = playing.copy(mistakes = p.mistakes, wrongTick = playing.wrongTick + 1)
            PressResult.FINISHED -> finishSong(playing.melody, p.mistakes)
        }
    }

    /** Kraj "Sviraj sa mnom": dijete samo kaže je li išlo bez greške. */
    fun finishSongSelf(clean: Boolean) {
        val playing = state as? GameState.Playing ?: return
        finishSong(playing.melody, mistakes = null, selfClean = clean)
    }

    private fun finishSong(index: Int, mistakes: Int?, selfClean: Boolean = false) {
        val clean = mistakes == 0 || (mistakes == null && selfClean)
        val key = "play:${Melodies.ALL[index].id}"
        stats = stats + (key to (stats[key] ?: FactStats()).record(clean))
        if (clean) countGoal()
        practice = null
        state = GameState.SongDone(index, mistakes, clean)
        persist()
    }

    // ---------------- Penal-serija (bonus nakon pehara) ----------------

    fun startShootout() {
        val s = PenaltyShootout(subject.generator(progress, stats, settings.repetition, settings.noteNaming))
        shootout = s
        state = GameState.Shootout(s.current, s.results, s.kicks, PenaltyShootout.secondsFor(s.current))
    }

    fun shootoutAnswer(input: String) {
        val s = shootout ?: return
        if (state !is GameState.Shootout) return // zaštita od duplog tapa
        val question = s.current
        val goal = s.answer(input)
        stats = stats + (question.factKey to (stats[question.factKey] ?: FactStats()).record(goal))
        if (goal) countGoal()
        state = GameState.ShootoutKick(question, goal, timedOut = false, results = s.results, kicks = s.kicks)
        persist()
    }

    /** Tajmer je istekao. Ne ulazi u statistiku računa (možda je samo nepažnja). */
    fun shootoutTimeout() {
        val s = shootout ?: return
        if (state !is GameState.Shootout) return
        s.timeout()
        state = GameState.ShootoutKick(s.current, goal = false, timedOut = true, results = s.results, kicks = s.kicks)
    }

    fun shootoutNext() {
        val s = shootout ?: return
        if (state !is GameState.ShootoutKick) return // klik i tajmer u istom trenutku
        if (s.isFinished) {
            shootout = null
            state = GameState.ShootoutEnd(s.results, s.kicks)
        } else {
            s.next()
            state = GameState.Shootout(s.current, s.results, s.kicks, PenaltyShootout.secondsFor(s.current))
        }
    }

    fun goHome() {
        round = null
        shootout = null
        firstPin = null
        state = GameState.Home
    }

    // ---------------- Roditelji ----------------

    /** Dugme "Roditelji": prvi put se pravi PIN, kasnije se unosi. */
    fun openParent() {
        firstPin = null
        state = GameState.PinEntry(if (settings.pinHash == null) PinStage.CREATE else PinStage.UNLOCK)
    }

    /** Roditelj želi novi PIN (s roditeljskog ekrana, dakle već otključano). */
    fun changePin() {
        firstPin = null
        state = GameState.PinEntry(PinStage.CREATE)
    }

    fun submitPin(pin: String) {
        val current = state as? GameState.PinEntry ?: return
        val attempt = current.attempt + 1
        if (!Pin.isValid(pin)) {
            state = current.copy(error = "PIN ima ${Pin.LENGTH} cifre.", attempt = attempt)
            return
        }
        when (current.stage) {
            PinStage.CREATE -> {
                firstPin = pin
                state = GameState.PinEntry(PinStage.CONFIRM, attempt = attempt)
            }
            PinStage.CONFIRM -> {
                if (pin == firstPin) {
                    settings = settings.copy(pinHash = Pin.hash(pin))
                    firstPin = null
                    persist()
                    state = GameState.Parent
                } else {
                    firstPin = null
                    state = GameState.PinEntry(PinStage.CREATE, "PIN-ovi se ne poklapaju. Pokušaj ponovo.", attempt)
                }
            }
            PinStage.UNLOCK -> unlock(pin, current, attempt)
        }
    }

    private fun unlock(pin: String, current: GameState.PinEntry, attempt: Int) {
        val now = nowMillis()
        if (now < lockedUntil) {
            val seconds = (lockedUntil - now + 999) / 1000
            state = current.copy(error = "Previše pokušaja. Sačekaj još $seconds s.", attempt = attempt)
            return
        }
        if (Pin.matches(pin, settings.pinHash)) {
            wrongPins = 0
            state = GameState.Parent
        } else {
            wrongPins++
            val message = if (wrongPins >= MAX_WRONG_PINS) {
                wrongPins = 0
                lockedUntil = now + LOCK_MILLIS
                "Previše pokušaja. Sačekaj ${LOCK_MILLIS / 1000} s."
            } else {
                "Pogrešan PIN."
            }
            state = current.copy(error = message, attempt = attempt)
        }
    }

    /** Ko igra; s ekrana dobrodošlice ide dalje na početni ekran. */
    fun setPlayer(player: Player) {
        settings = settings.copy(player = player)
        persist()
        if (state == GameState.Welcome) state = GameState.Home
    }

    /** Ime i prezime djeteta (dobrodošlica ili roditeljski ekran). Bez trimovanja dok se kuca – trimuje se pri prikazu. */
    fun setChildName(first: String, last: String) {
        settings = settings.copy(
            childFirstName = first.take(ParentSettings.NAME_MAX),
            childLastName = last.take(ParentSettings.NAME_MAX),
        )
        persist()
    }

    fun setNoteNaming(naming: NoteNaming) {
        settings = settings.copy(noteNaming = naming)
        persist()
    }

    /** Ekran s kratkom lekcijom i izborom teme iz muzike. */
    fun openMusic() {
        if (state == GameState.Loading) return
        state = GameState.MusicMenu
    }

    fun setRewardText(text: String) {
        settings = settings.copy(rewardText = text.take(ParentSettings.REWARD_TEXT_MAX))
        persist()
    }

    fun setRewardMinutes(minutes: Int) {
        settings = settings.copy(rewardMinutes = minutes)
        persist()
    }

    fun setRepetition(repetition: Repetition) {
        settings = settings.copy(repetition = repetition)
        persist()
    }

    /** Briše napredak i statistiku; postavke, PIN i zvuk ostaju. */
    fun resetProgress() {
        progress = Progress()
        stats = emptyMap()
        goalsToday = 0
        persist()
    }

    // ---------------- Pomoćno ----------------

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
        // Nove tablice otključava samo množenje; dijeljenje vježba već otključane.
        if (subject.unlocksTables) progress = progress.afterRound(r.accuracy)
        val unlocked = if (progress.level > before.level) progress.newestTables else emptySet()
        round = null
        state = GameState.Won(unlocked)
        persist()
    }

    /** Sprema trenutno stanje u pozadini. Podaci se uzmu odmah, pa kasnije promjene ne smetaju. */
    private fun persist() {
        val data = SavedData(progress, day, goalsToday, soundOn, stats, settings)
        viewModelScope.launch { store.save(data) }
    }

    private companion object {
        const val MAX_WRONG_PINS = 3
        const val LOCK_MILLIS = 30_000L
    }
}
