package ba.golkviz.ui

import ba.golkviz.data.InMemoryProgressStore
import ba.golkviz.data.ParentSettings
import ba.golkviz.data.Player
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClassVersionTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @Test
    fun `prvo pokretanje pita ko igra, pa ide na pocetni ekran`() {
        val store = InMemoryProgressStore()
        val vm = GameViewModel(store)
        assertEquals(GameState.Welcome, vm.state)
        vm.play() // igra ne kreće prije izbora
        assertEquals(GameState.Welcome, vm.state)
        vm.setPlayer(Player.BOY)
        assertEquals(GameState.Home, vm.state)
        assertEquals(GameState.Home, GameViewModel(store).state) // drugi put bez pitanja
        assertEquals(Player.BOY, store.data.settings.player)
    }

    @Test
    fun `ime i prezime s dobrodoslice se pamte i mijenjaju kod roditelja`() {
        val store = InMemoryProgressStore()
        val vm = GameViewModel(store)
        vm.setChildName("Ana", "Anić")
        vm.setPlayer(Player.GIRL)
        assertEquals(GameState.Home, vm.state)
        val again = GameViewModel(store)
        assertEquals("Ana", again.settings.greetingName)
        assertEquals("Ana Anić", again.settings.fullName)
        again.setChildName("Ana Marija", "Anić")
        assertEquals("Ana Marija", GameViewModel(store).settings.greetingName)
        again.setChildName("x".repeat(80), "")
        assertEquals(ParentSettings.NAME_MAX, again.settings.childFirstName.length)
    }

    @Test
    fun `preskoceno ime - nema pozdrava`() {
        val store = InMemoryProgressStore()
        val vm = GameViewModel(store)
        vm.setChildName("", "")
        vm.setPlayer(Player.BOY)
        assertEquals(null, GameViewModel(store).settings.greetingName)
    }

    @Test
    fun `tekst nagrade se sprema i skracuje`() {
        val store = readyStore()
        val vm = GameViewModel(store)
        assertEquals(ParentSettings.DEFAULT_REWARD_TEXT, vm.settings.rewardText)
        vm.setRewardText("za vijesti o reprezentaciji")
        assertEquals("za vijesti o reprezentaciji", GameViewModel(store).settings.rewardText)
        vm.setRewardText("x".repeat(100))
        assertEquals(ParentSettings.REWARD_TEXT_MAX, vm.settings.rewardText.length)
    }

    @Test
    fun `rijeci po rodu`() {
        assertEquals("Pobijedila", Player.GIRL.say("Pobijedila", "Pobijedio"))
        assertEquals("Pobijedio", Player.BOY.say("Pobijedila", "Pobijedio"))
    }
}
