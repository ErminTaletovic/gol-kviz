package ba.golkviz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import ba.golkviz.ui.screens.WelcomeScreen
import ba.golkviz.data.Player
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ba.golkviz.game.Subject
import ba.golkviz.game.english.TimeGenerator
import ba.golkviz.sound.Sound
import ba.golkviz.sound.SoundPlayer
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.screens.EnglishMenuScreen
import ba.golkviz.ui.screens.GoalScreen
import ba.golkviz.ui.screens.HomeScreen
import ba.golkviz.ui.screens.MissScreen
import ba.golkviz.ui.screens.ParentScreen
import ba.golkviz.ui.screens.PinScreen
import ba.golkviz.ui.screens.QuestionScreen
import ba.golkviz.ui.screens.ShootoutEndScreen
import ba.golkviz.ui.screens.ShootoutKickScreen
import ba.golkviz.ui.screens.ShootoutScreen
import ba.golkviz.ui.screens.TrophyScreen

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
            is GameState.Missed -> sounds.play(Sound.SAVE)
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

    when (state) {
        GameState.Loading -> ScreenColumn {} // samo zeleni teren, traje djelić sekunde
        GameState.Welcome -> WelcomeScreen(onChoose = vm::setPlayer)
        GameState.Home -> HomeScreen(
            goalsToday = vm.goalsToday,
            tables = vm.progress.unlockedTables,
            soundOn = vm.soundOn,
            onPlay = { vm.play(Subject.MULTIPLICATION) },
            onDivision = { vm.play(Subject.DIVISION) },
            onEnglish = vm::openEnglish,
            onToggleSound = vm::toggleSound,
            onParent = vm::openParent,
        )
        GameState.EnglishMenu -> EnglishMenuScreen(
            timeAdvanced = TimeGenerator.basicsMastered(vm.stats),
            onToBe = { vm.play(Subject.ENGLISH_BE) },
            onPlural = { vm.play(Subject.ENGLISH_PLURAL) },
            onTime = { vm.play(Subject.ENGLISH_TIME) },
            onSentences = { vm.play(Subject.ENGLISH_SENTENCES) },
            onBack = vm::goHome,
        )
        is GameState.Asking -> QuestionScreen(state.question, state.goals, state.goalsToWin, onAnswer = vm::answer)
        is GameState.Scored -> GoalScreen(state.question, state.goals, state.goalsToWin, onNext = vm::next)
        is GameState.Missed -> MissScreen(state.question, state.goals, state.goalsToWin, onNext = vm::next)
        is GameState.Won -> TrophyScreen(
            state.newTables,
            vm.settings.rewardMinutes,
            vm.settings.rewardText,
            player,
            onHome = vm::goHome,
            onShootout = vm::startShootout,
        )
        is GameState.Shootout -> ShootoutScreen(state, onAnswer = vm::shootoutAnswer, onTimeout = vm::shootoutTimeout)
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
            onRepetition = vm::setRepetition,
            onChangePin = vm::changePin,
            onReset = vm::resetProgress,
            onClose = vm::goHome,
        )
    }
}
