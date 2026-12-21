package com.codelabs.platform.tools

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolExecutorTest {
    private val user = ToolRequest("local fixture", ToolTrigger.USER)
    private val executor = ToolExecutor(parallelism = 1)

    @Test fun observersShareOneExecutionAndTypedResult() = runTest {
        var executions = 0
        val run = executor.start(this, user, 100, { true }) { executionInput ->
            executions++
            executionInput.length
        }
        val one = async { run.state.first { it is ToolState.Terminal } }
        val two = async { run.state.first { it is ToolState.Terminal } }
        assertEquals(ToolState.Succeeded(user.input.length), one.await())
        assertEquals(one.await(), two.await())
        assertEquals(1, executions)
    }

    @Test fun unauthorizedAndAutomatedActionsNeverStart() = runTest {
        val denied = executor.start(this, user, 100, { false }) { error("must not execute") }
        assertEquals(ToolState.Denied, denied.state.value)
        val automated = executor.start(this, user.copy(trigger = ToolTrigger.AUTOMATED), 100, { true }) {
            error("must not execute")
        }
        assertEquals(ToolState.Denied, automated.state.value)
    }

    @Test fun presentsTimeoutAndReleasesPermitForNextRun() = runTest {
        val first = executor.start(this, user, 20, { true }) { awaitCancellation() }
        assertEquals(ToolState.TimedOut, first.state.first { it is ToolState.Terminal })
        val second = executor.start(this, user, 100, { true }) { 42 }
        assertEquals(ToolState.Succeeded(42), second.state.first { it is ToolState.Terminal })
    }

    @Test fun cancellationMakesLateResultsIrrelevant() = runTest {
        val run = executor.start(this, user, 100, { true }) { awaitCancellation() }
        run.cancel()
        assertEquals(ToolState.Cancelled, run.state.value)
    }

    @Test fun localConsumerNeedsNeitherNetworkNorAndroid() {
        assertEquals(ToolState.Succeeded("text"), executor.evaluateLocal(user.copy(input = "TEXT"), String::lowercase))
        assertEquals(ToolState.Denied, executor.evaluateLocal(user) { throw SecurityException("denied") })
    }
}
