package al.bruno.weather.core.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** In [RunningViewModel], every command runs until it is cancelled. */
@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    data class CounterState(val count: Int = 0) : UIState

    sealed interface CounterEvent : UIEvent {
        data object Increment : CounterEvent
        data object Notify : CounterEvent
        data object Work : CounterEvent
        data object Boom : CounterEvent
    }

    data class Toast(val text: String) : UIEffect

    data class Cmd(val label: String)

    private val counterReducer = Reducer<CounterState, CounterEvent, Toast, Cmd> { state, event ->
        when (event) {
            CounterEvent.Increment -> Next(state.copy(count = state.count + 1))
            CounterEvent.Notify -> Next(state, effects = listOf(Toast("a"), Toast("b")))
            CounterEvent.Work -> Next(state.copy(count = 10), commands = listOf(Cmd("first"), Cmd("second")))
            CounterEvent.Boom -> error("bug in reducer")
        }
    }

    private class TestViewModel(
        reducer: Reducer<CounterState, CounterEvent, Toast, Cmd>,
        debugChecks: Boolean = false,
    ) : MviViewModel<CounterState, CounterEvent, Toast, Cmd>(CounterState(), reducer, debugChecks) {
        val executed = mutableListOf<Pair<Cmd, Int>>()

        override suspend fun execute(command: Cmd) {
            executed += command to state.value.count
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `events go through the reducer`() {
        val vm = TestViewModel(counterReducer)
        vm.sendEvent(CounterEvent.Increment)
        vm.sendEvent(CounterEvent.Increment)
        assertEquals(CounterState(count = 2), vm.state.value)
    }

    @Test
    fun `commands run in order after the new state is set`() {
        val vm = TestViewModel(counterReducer)
        vm.sendEvent(CounterEvent.Work)
        assertEquals(listOf(Cmd("first") to 10, Cmd("second") to 10), vm.executed)
    }

    @Test
    fun `effects are queued in order with unique ids until handled`() {
        val vm = TestViewModel(counterReducer)
        vm.sendEvent(CounterEvent.Notify)
        vm.sendEvent(CounterEvent.Notify)

        val queued = vm.effects.value
        assertEquals(listOf(Toast("a"), Toast("b"), Toast("a"), Toast("b")), queued.map { it.effect })
        assertEquals(queued.size, queued.map { it.id }.toSet().size)

        vm.effectHandled(queued[0].id)
        assertEquals(queued.drop(1), vm.effects.value)
    }

    @Test
    fun `handling an unknown id changes nothing`() {
        val vm = TestViewModel(counterReducer)
        vm.sendEvent(CounterEvent.Notify)
        val before = vm.effects.value
        vm.effectHandled(id = 999)
        assertEquals(before, vm.effects.value)
    }

    @Test
    fun `a throwing reducer is rethrown by default and state is unchanged`() {
        val vm = TestViewModel(counterReducer)
        vm.sendEvent(CounterEvent.Increment)
        assertThrows(IllegalStateException::class.java) { vm.sendEvent(CounterEvent.Boom) }
        assertEquals(CounterState(count = 1), vm.state.value)
    }

    @Test
    fun `debug checks catch an impure reducer`() {
        var calls = 0
        val impure = Reducer<CounterState, CounterEvent, Toast, Cmd> { state, _ -> Next(state.copy(count = ++calls)) }
        val vm = TestViewModel(impure, debugChecks = true)

        val error = assertThrows(IllegalStateException::class.java) { vm.sendEvent(CounterEvent.Increment) }
        assertTrue(error.message!!.contains("not pure"))
        assertEquals(CounterState(), vm.state.value)
    }

    @Test
    fun `debug checks accept a pure reducer`() {
        val vm = TestViewModel(counterReducer, debugChecks = true)
        vm.sendEvent(CounterEvent.Work)
        assertEquals(CounterState(count = 10), vm.state.value)
    }

    @Test
    fun `a Latest command cancels the previous run of the same type only`() {
        val vm = RunningViewModel()
        vm.sendEvent(RunEvent.Run(RunCmd.Fetch(1)))
        vm.sendEvent(RunEvent.Run(RunCmd.Observe))
        vm.sendEvent(RunEvent.Run(RunCmd.Fetch(2)))

        assertEquals(listOf<RunCmd>(RunCmd.Fetch(1)), vm.cancelled)
        assertEquals(listOf(RunCmd.Observe, RunCmd.Fetch(2)), vm.running)
    }

    @Test
    fun `commands that are not Latest all keep running`() {
        val vm = RunningViewModel()
        vm.sendEvent(RunEvent.Run(RunCmd.Save(1)))
        vm.sendEvent(RunEvent.Run(RunCmd.Save(2)))

        assertEquals(emptyList<RunCmd>(), vm.cancelled)
        assertEquals(listOf<RunCmd>(RunCmd.Save(1), RunCmd.Save(2)), vm.running)
    }

    @Test
    fun `a Latest command that leads to itself keeps track of the newest run`() {
        val vm = RunningViewModel()
        vm.sendEvent(RunEvent.Run(RunCmd.Fetch(1, then = RunCmd.Fetch(2))))
        assertEquals(listOf<RunCmd>(RunCmd.Fetch(2)), vm.running)

        vm.sendEvent(RunEvent.Run(RunCmd.Fetch(3)))
        assertEquals(listOf<RunCmd>(RunCmd.Fetch(3)), vm.running)
    }

    private data object RunState : UIState

    private sealed interface RunEvent : UIEvent {
        data class Run(val command: RunCmd) : RunEvent
    }

    private sealed interface RunCmd {
        data class Fetch(val id: Int, val then: RunCmd? = null) : RunCmd, Latest
        data object Observe : RunCmd, Latest
        data class Save(val id: Int) : RunCmd
    }

    private class RunningViewModel : MviViewModel<RunState, RunEvent, Toast, RunCmd>(
        initialState = RunState,
        reducer = { state, event -> Next(state, commands = listOf((event as RunEvent.Run).command)) },
    ) {
        val running = mutableListOf<RunCmd>()
        val cancelled = mutableListOf<RunCmd>()

        override suspend fun execute(command: RunCmd) {
            running += command
            try {
                (command as? RunCmd.Fetch)?.then?.let { sendEvent(RunEvent.Run(it)) }
                awaitCancellation()
            } finally {
                running -= command
                cancelled += command
            }
        }
    }
}
