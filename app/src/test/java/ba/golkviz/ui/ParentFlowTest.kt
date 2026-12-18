package ba.golkviz.ui

import ba.golkviz.data.InMemoryProgressStore
import ba.golkviz.data.Pin
import ba.golkviz.game.Repetition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ParentFlowTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private var now = 1_000_000L
    private val store = InMemoryProgressStore()
    private fun newVm() = GameViewModel(store, nowMillis = { now })
    private val GameViewModel.pinState get() = state as GameState.PinEntry

    private fun GameViewModel.createPin(pin: String) {
        openParent()
        submitPin(pin)
        submitPin(pin)
    }

    @Test
    fun `prvi put se pravi PIN, dvaput isti`() {
        val vm = newVm()
        vm.openParent()
        assertEquals(PinStage.CREATE, vm.pinState.stage)
        vm.submitPin("1234")
        assertEquals(PinStage.CONFIRM, vm.pinState.stage)
        vm.submitPin("1234")
        assertEquals(GameState.Parent, vm.state)
        assertTrue(Pin.matches("1234", store.data.settings.pinHash))
        assertNotEquals("1234", store.data.settings.pinHash) // čuva se hash, ne PIN
    }

    @Test
    fun `razliciti PIN-ovi vracaju na pocetak`() {
        val vm = newVm()
        vm.openParent()
        vm.submitPin("1234")
        vm.submitPin("4321")
        assertEquals(PinStage.CREATE, vm.pinState.stage)
        assertNotNull(vm.pinState.error)
    }

    @Test
    fun `sljedeci put trazi PIN i pusta samo tacan`() {
        newVm().createPin("2468")
        val vm = newVm() // ponovo otvorena aplikacija
        vm.openParent()
        assertEquals(PinStage.UNLOCK, vm.pinState.stage)
        vm.submitPin("1111")
        assertEquals("Pogrešan PIN.", vm.pinState.error)
        vm.submitPin("2468")
        assertEquals(GameState.Parent, vm.state)
    }

    @Test
    fun `tri pogresna PIN-a blokiraju 30 sekundi`() {
        newVm().createPin("2468")
        val vm = newVm()
        vm.openParent()
        repeat(3) { vm.submitPin("0000") }
        vm.submitPin("2468") // tačan, ali blokirano
        assertTrue(vm.pinState.error!!.startsWith("Previše pokušaja"))
        now += 30_000
        vm.submitPin("2468")
        assertEquals(GameState.Parent, vm.state)
    }

    @Test
    fun `postavke se spremaju`() {
        val vm = newVm()
        vm.setRewardMinutes(20)
        vm.setRepetition(Repetition.STRONG)
        val again = newVm()
        assertEquals(20, again.settings.rewardMinutes)
        assertEquals(Repetition.STRONG, again.settings.repetition)
    }

    @Test
    fun `brisanje napretka cuva postavke i PIN`() {
        val vm = newVm()
        vm.createPin("1357")
        vm.setRewardMinutes(30)
        repeat(3) {
            vm.play()
            while (vm.state !is GameState.Won) {
                vm.answer((vm.state as GameState.Asking).question.answer)
                vm.next()
            }
        }
        assertEquals(1, vm.progress.level)
        vm.resetProgress()
        assertEquals(0, vm.progress.level)
        assertEquals(0, vm.goalsToday)
        assertTrue(vm.stats.isEmpty())
        assertEquals(30, store.data.settings.rewardMinutes)
        assertTrue(Pin.matches("1357", store.data.settings.pinHash))
    }

    @Test
    fun `PIN mora imati 4 cifre`() {
        val vm = newVm()
        vm.openParent()
        vm.submitPin("12")
        assertEquals(PinStage.CREATE, vm.pinState.stage)
        assertNotNull(vm.pinState.error)
    }
}
