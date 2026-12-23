package ba.golkviz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import ba.golkviz.ui.screens.WelcomeScreen
import ba.golkviz.data.Player
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ba.golkviz.game.Question
import ba.golkviz.game.Subject
import ba.golkviz.game.music.noteMidi
import kotlinx.coroutines.delay
import ba.golkviz.game.english.TimeGenerator
import ba.golkviz.sound.Sound
import ba.golkviz.sound.SoundPlayer
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.screens.EnglishMenuScreen
import ba.golkviz.ui.screens.GoalScreen
import ba.golkviz.ui.screens.HomeScreen
import ba.golkviz.midi.MidiKeyboard
import ba.golkviz.ui.components.playTones
import ba.golkviz.ui.screens.PlayScreen
import ba.golkviz.ui.screens.SongDoneScreen
import ba.golkviz.ui.screens.SongListScreen
import ba.golkviz.ui.screens.MissScreen
import ba.golkviz.ui.screens.MusicMenuScreen
import ba.golkviz.ui.screens.ParentScreen
import ba.golkviz.ui.screens.PinScreen
import ba.golkviz.ui.screens.QuestionScreen
import ba.golkviz.ui.screens.ShootoutEndScreen
import ba.golkviz.ui.screens.ShootoutKickScreen
import ba.golkviz.ui.screens.ShootoutScreen
import ba.golkviz.ui.screens.TrophyScreen
import ba.golkviz.ui.screens.ZmajeviMenuScreen

/** Bira ekran prema stanju igre. Ekrani ne znaju za ViewModel, samo dobiju podatke i akcije. */
@Composable
fun GolKvizApp(vm: GameViewModel) {
    val state = vm.state

    // Zvuk je stvar prikaza: pusti se kad se pojavi ekran gola, odbrane ili pehara.
    val context = LocalContext.current
    val sounds = remember { SoundPlayer(context.applicationContext) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    sounds.enabled = vm.soundOn
    LaunchedEffect(state) {
        when (state) {
            is GameState.Scored -> sounds.play(Sound.GOAL)
            is GameState.Missed -> {
                sounds.play(Sound.SAVE)
                // nakon odbrane odsviraj tačnu notu (ili ponovi tonove kod sluha): uho uči zajedno s okom
                state.question.noteMidi()?.let { delay(900); sounds.playNote(it) }
                state.question.listen?.let { delay(900); playTones(it) { m -> sounds.playNote(m, force = true) } }
            }
            is GameState.Won -> sounds.play(Sound.WIN)
            is GameState.ShootoutKick -> sounds.play(if (state.goal) Sound.GOAL else Sound.SAVE)
            is GameState.ShootoutEnd -> if (state.scored >= 3) sounds.play(Sound.WIN)
            else -> Unit
        }
    }

    // Dugme "nazad" vodi na početni ekran umjesto da zatvori aplikaciju usred runde.
    BackHandler(enabled = state != GameState.Home && state != GameState.Loading && state != GameState.Welcome) {
        vm.goHome()
    }
    val player = vm.settings.player ?: Player.GIRL

    // Prava klavijatura (MIDI): spaja se sama kad se uključi; tipke idu u sviranje pjesme
    val midi = remember { MidiKeyboard(context.applicationContext) }
    DisposableEffect(Unit) {
        midi.onNote = vm::pressNote
        midi.start()
        onDispose { midi.stop() }
    }
    // Pitanja za sluh sviraju i kad je zvuk isključen – bez zvuka se na njih ne može odgovoriti
    val noteFor: (Question) -> (Int) -> Unit = { q -> { midi -> sounds.playNote(midi, force = q.listen != null) } }

    when (state) {
        GameState.Loading -> ScreenColumn {} // samo zeleni teren, traje djelić sekunde
        GameState.Welcome -> WelcomeScreen { player, first, last ->
            vm.setChildName(first, last)
            vm.setPlayer(player)
        }
        GameState.Home -> HomeScreen(
            goalsToday = vm.goalsToday,
            tables = vm.progress.unlockedTables,
            soundOn = vm.soundOn,
            onPlay = { vm.play(Subject.MULTIPLICATION) },
            onDivision = { vm.play(Subject.DIVISION) },
            onEnglish = vm::openEnglish,
            onMusic = vm::openMusic,
            onZmajevi = vm::openZmajevi,
            onToggleSound = vm::toggleSound,
            onParent = vm::openParent,
            today = vm.today(),
            childName = vm.settings.greetingName,
        )
        GameState.EnglishMenu -> EnglishMenuScreen(
            timeAdvanced = TimeGenerator.basicsMastered(vm.stats),
            onToBe = { vm.play(Subject.ENGLISH_BE) },
            onPlural = { vm.play(Subject.ENGLISH_PLURAL) },
            onTime = { vm.play(Subject.ENGLISH_TIME) },
            onSentences = { vm.play(Subject.ENGLISH_SENTENCES) },
            onBack = vm::goHome,
        )
        GameState.ZmajeviMenu -> ZmajeviMenuScreen(
            onTopic = { topic -> vm.play(Subject.zmajevi(topic)) },
            onAll = { vm.play(Subject.ZMAJEVI_ALL) },
            onBack = vm::goHome,
        )
        GameState.MusicMenu -> MusicMenuScreen(
            naming = vm.settings.noteNaming,
            onStaff = { vm.play(Subject.MUSIC_STAFF) },
            onKeys = { vm.play(Subject.MUSIC_KEYS) },
            onDurations = { vm.play(Subject.MUSIC_DURATIONS) },
            onMeasures = { vm.play(Subject.MUSIC_MEASURES) },
            onSigns = { vm.play(Subject.MUSIC_SIGNS) },
            onEar = { vm.play(Subject.MUSIC_EAR) },
            onSongs = vm::openSongs,
            onBack = vm::goHome,
        )
        GameState.SongList -> SongListScreen(vm.stats, midi.connectedName, onPick = vm::startSong, onBack = vm::openMusic)
        is GameState.Playing -> PlayScreen(
            state,
            naming = vm.settings.noteNaming,
            midiName = midi.connectedName,
            onKey = vm::pressNote,
            onNote = { sounds.playNote(it) },
            onFinishSelf = vm::finishSongSelf,
            onBack = vm::openSongs,
        )
        is GameState.SongDone -> SongDoneScreen(
            state, player, onAgain = { vm.startSong(state.melody) }, onSongs = vm::openSongs,
        )
        is GameState.Asking -> QuestionScreen(
            state.question, state.goals, state.goalsToWin, onNote = noteFor(state.question), onAnswer = vm::answer,
        )
        is GameState.Scored -> GoalScreen(state.question, state.goals, state.goalsToWin, onNext = vm::next)
        is GameState.Missed -> MissScreen(state.question, state.goals, state.goalsToWin, onNote = noteFor(state.question), onNext = vm::next)
        is GameState.Won -> TrophyScreen(
            state.newTables,
            vm.settings.rewardMinutes,
            vm.settings.rewardText,
            player,
            childName = vm.settings.greetingName,
            onHome = vm::goHome,
            onShootout = vm::startShootout,
        )
        is GameState.Shootout -> ShootoutScreen(
            state, onAnswer = vm::shootoutAnswer, onTimeout = vm::shootoutTimeout, onNote = noteFor(state.question),
        )
        is GameState.ShootoutKick -> ShootoutKickScreen(state, onNext = vm::shootoutNext)
        is GameState.ShootoutEnd -> ShootoutEndScreen(state, player, onHome = vm::goHome)
        is GameState.PinEntry -> PinScreen(state, onSubmit = vm::submitPin, onCancel = vm::goHome)
        GameState.Parent -> ParentScreen(
            progress = vm.progress,
            goalsToday = vm.goalsToday,
            stats = vm.stats,
            settings = vm.settings,
            onRewardMinutes = vm::setRewardMinutes,
            onRewardText = vm::setRewardText,
            onPlayer = vm::setPlayer,
            onChildName = vm::setChildName,
            onNoteNaming = vm::setNoteNaming,
            onRepetition = vm::setRepetition,
            onChangePin = vm::changePin,
            onReset = vm::resetProgress,
            onClose = vm::goHome,
        )
    }
}

