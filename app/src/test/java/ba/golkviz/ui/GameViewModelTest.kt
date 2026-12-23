package ba.golkviz.ui

import ba.golkviz.game.FactStats
import ba.golkviz.data.SavedData
import ba.golkviz.game.Subject
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GameViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun GameViewModel.currentQuestion() = (state as GameState.Asking).question

    @Test
    fun `cijela runda s tacnim odgovorima vodi do pehara`() {
        val vm = GameViewModel(readyStore())
        vm.play()
        repeat(5) {
            vm.answer(vm.currentQuestion().answer)
            assertTrue(vm.state is GameState.Scored)
            vm.next()
        }
        assertTrue(vm.state is GameState.Won)
        assertEquals(5, vm.goalsToday)
    }

    @Test
    fun `netacan odgovor prikazuje promasaj i ne broji gol`() {
        val vm = GameViewModel(readyStore())
        vm.play()
        vm.answer("999")
        assertTrue(vm.state is GameState.Missed)
        assertEquals(0, vm.goalsToday)
        vm.next()
        assertTrue(vm.state is GameState.Asking)
    }

    @Test
    fun `dupli tap ne racuna dva odgovora`() {
        val vm = GameViewModel(readyStore())
        vm.play()
        val answer = vm.currentQuestion().answer
        vm.answer(answer)
        vm.answer(answer)
        assertEquals(1, vm.goalsToday)
    }

    @Test
    fun `tri savrsene runde otkljucavaju tablice 3 i 4`() {
        val vm = GameViewModel(readyStore())
        repeat(3) {
            vm.play()
            while (vm.state !is GameState.Won) {
                vm.answer(vm.currentQuestion().answer)
                vm.next()
            }
        }
        assertEquals(setOf(3, 4), (vm.state as GameState.Won).newTables)
        vm.goHome()
        assertEquals(GameState.Home, vm.state)
        assertEquals(setOf(2, 3, 4, 5, 10), vm.progress.unlockedTables)
    }

    @Test
    fun `napredak se sprema i ucitava u novoj aplikaciji`() {
        val store = readyStore()
        val first = GameViewModel(store, today = { MONDAY })
        first.playPerfectRounds(3)
        first.toggleSound()

        val second = GameViewModel(store, today = { MONDAY }) // kao da je aplikacija ponovo otvorena
        assertEquals(GameState.Home, second.state)
        assertEquals(1, second.progress.level)
        assertEquals(15, second.goalsToday)
        assertFalse(second.soundOn)
        assertEquals(15, second.stats.values.sumOf { it.attempts })
    }

    @Test
    fun `promasaj se biljezi u statistici racuna`() {
        val store = readyStore()
        val vm = GameViewModel(store, today = { MONDAY })
        vm.play()
        val key = vm.currentQuestion().factKey
        vm.answer("999")
        assertEquals(FactStats(attempts = 1, misses = 1), store.data.stats[key])
    }

    @Test
    fun `golovi danas krecu od nule sljedeci dan`() {
        val store = readyStore(SavedData(day = MONDAY, goalsToday = 7))
        assertEquals(7, GameViewModel(store, today = { MONDAY }).goalsToday)
        assertEquals(0, GameViewModel(store, today = { MONDAY.plusDays(1) }).goalsToday)
    }

    @Test
    fun `igra preko ponoci broji golove za novi dan`() {
        var now = MONDAY
        val vm = GameViewModel(readyStore(SavedData(day = MONDAY, goalsToday = 7)), today = { now })
        vm.play()
        now = MONDAY.plusDays(1)
        vm.answer(vm.currentQuestion().answer)
        assertEquals(1, vm.goalsToday)
    }

    private fun GameViewModel.playPerfectRounds(rounds: Int) = repeat(rounds) {
        play()
        while (state !is GameState.Won) {
            answer(currentQuestion().answer)
            next()
        }
        goHome()
    }

    private companion object {
        val MONDAY: LocalDate = LocalDate.of(2026, 12, 14)
    }

    @Test
    fun `runda dijeljenja ne otkljucava tablice ali broji golove i statistiku`() {
        val vm = GameViewModel(readyStore())
        repeat(3) {
            vm.play(Subject.DIVISION)
            assertTrue(vm.currentQuestion().text.contains(" : "))
            while (vm.state !is GameState.Won) {
                vm.answer(vm.currentQuestion().answer)
                vm.next()
            }
            assertEquals(emptySet<Int>(), (vm.state as GameState.Won).newTables)
        }
        assertEquals(0, vm.progress.level)
        assertEquals(15, vm.goalsToday)
        assertTrue(vm.stats.keys.all { ':' in it })
    }

    @Test
    fun `penal-serija nakon pehara`() {
        val vm = GameViewModel(readyStore())
        vm.play()
        while (vm.state !is GameState.Won) {
            vm.answer(vm.currentQuestion().answer)
            vm.next()
        }
        val goalsBefore = vm.goalsToday
        vm.startShootout()
        repeat(5) { kick ->
            val shot = vm.state as GameState.Shootout
            when (kick) {
                1 -> vm.shootoutAnswer("999")   // odbrana
                2 -> vm.shootoutTimeout()       // isteklo vrijeme
                else -> vm.shootoutAnswer(shot.question.answer)
            }
            assertTrue(vm.state is GameState.ShootoutKick)
            vm.shootoutNext()
        }
        val end = vm.state as GameState.ShootoutEnd
        assertEquals(listOf(true, false, false, true, true), end.results)
        assertEquals(3, end.scored)
        assertEquals(goalsBefore + 3, vm.goalsToday)
        // netačan odgovor ulazi u statistiku, isteklo vrijeme ne
        assertEquals(5 + 4, vm.stats.values.sumOf { it.attempts })
    }

    @Test
    fun `engleske runde ne otkljucavaju tablice`() {
        val vm = GameViewModel(readyStore())
        vm.openEnglish()
        assertEquals(GameState.EnglishMenu, vm.state)
        for (subject in listOf(Subject.ENGLISH_BE, Subject.ENGLISH_PLURAL, Subject.ENGLISH_TIME, Subject.ENGLISH_SENTENCES)) {
            vm.play(subject)
            while (vm.state !is GameState.Won) {
                vm.answer(vm.currentQuestion().answer)
                vm.next()
            }
        }
        assertEquals(0, vm.progress.level)
        assertTrue(vm.stats.keys.all { key -> listOf("be:", "pl:", "time:", "sent:").any { key.startsWith(it) } })
    }

    @Test
    fun `zmajevi - meni, sve teme, bez otkljucavanja tablica`() {
        val vm = GameViewModel(readyStore())
        vm.openZmajevi()
        assertEquals(GameState.ZmajeviMenu, vm.state)
        val subjects = ba.golkviz.game.zmajevi.ZmajeviTopic.entries.map(Subject::zmajevi) + Subject.ZMAJEVI_ALL
        for (subject in subjects) {
            vm.play(subject)
            while (vm.state !is GameState.Won) {
                vm.answer(vm.currentQuestion().answer)
                vm.next()
            }
        }
        assertEquals(0, vm.progress.level)
        assertTrue(vm.stats.keys.all { it.startsWith("bih:") })
        // penal-serija nakon pehara koristi ista pitanja
        vm.startShootout()
        assertTrue((vm.state as GameState.Shootout).question.factKey.startsWith("bih:"))
    }

    @Test
    fun `muzicke runde - tapkanje tipki i nazivi nota`() {
        val vm = GameViewModel(readyStore())
        vm.openMusic()
        assertEquals(GameState.MusicMenu, vm.state)
        vm.setNoteNaming(ba.golkviz.game.music.NoteNaming.SOLFEGE)
        for (subject in listOf(Subject.MUSIC_STAFF, Subject.MUSIC_KEYS, Subject.MUSIC_DURATIONS, Subject.MUSIC_MEASURES, Subject.MUSIC_SIGNS, Subject.MUSIC_EAR)) {
            vm.play(subject)
            while (vm.state !is GameState.Won) {
                vm.answer(vm.currentQuestion().answer)
                vm.next()
            }
        }
        assertEquals(0, vm.progress.level)
        assertTrue(vm.stats.keys.all { key -> listOf("note:", "key:", "dur:", "takt:", "sign:", "ear:").any { key.startsWith(it) } })
    }

    @Test
    fun `sviranje pjesme - bez greske je gol, s greskama nije`() {
        val vm = GameViewModel(readyStore())
        vm.openSongs()
        assertEquals(GameState.SongList, vm.state)
        val melody = ba.golkviz.game.music.Melodies.ALL[0]

        vm.startSong(0)
        melody.notes.forEach { vm.pressNote(it.midi) }
        assertEquals(GameState.SongDone(0, mistakes = 0, clean = true), vm.state)
        assertEquals(1, vm.goalsToday)

        vm.startSong(0)
        vm.pressNote(61) // crna tipka – greška
        assertEquals(1, (vm.state as GameState.Playing).mistakes)
        melody.notes.forEach { vm.pressNote(it.midi) }
        assertEquals(GameState.SongDone(0, mistakes = 1, clean = false), vm.state)
        assertEquals(1, vm.goalsToday)

        vm.startSong(0)
        vm.finishSongSelf(clean = true) // "sviraj sa mnom" bez kabla
        assertEquals(GameState.SongDone(0, mistakes = null, clean = true), vm.state)
        assertEquals(ba.golkviz.game.FactStats(attempts = 3, misses = 1), vm.stats["play:${melody.id}"])
        vm.pressNote(60) // van sviranja se ignoriše
        assertTrue(vm.state is GameState.SongDone)
    }

    @Test
    fun `nabrajanje tablica`() {
        assertEquals("2, 5 i 10", formatTables(setOf(10, 2, 5)))
        assertEquals("3 i 4", formatTables(setOf(4, 3)))
        assertEquals("7", formatTables(setOf(7)))
    }

    @Test
    fun `dupli DALJE (klik + tajmer) ne preskace pitanje`() {
        val vm = GameViewModel(readyStore())
        vm.play()
        vm.answer(vm.currentQuestion().answer)
        assertTrue(vm.state is GameState.Scored)
        vm.next()
        val asked = vm.currentQuestion()
        vm.next() // drugi "pritisak" stiže kad je pitanje već na ekranu
        assertEquals(asked, vm.currentQuestion())
    }

    @Test
    fun `dupli SLJEDECI PENAL ne preskace penal`() {
        val vm = GameViewModel(readyStore())
        vm.startShootout()
        vm.shootoutAnswer((vm.state as GameState.Shootout).question.answer)
        vm.shootoutNext()
        val shown = vm.state as GameState.Shootout
        vm.shootoutNext()
        assertEquals(shown, vm.state)
        assertEquals(1, shown.results.size)
    }
}
