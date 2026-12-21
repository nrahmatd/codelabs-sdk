package com.codelabs.platform.tools

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

enum class ToolTrigger { USER, AUTOMATED }

data class ToolRequest<out Input>(val input: Input, val trigger: ToolTrigger)

sealed interface ToolState<out Output> {
    data object Running : ToolState<Nothing>
    sealed interface Terminal<out Output> : ToolState<Output>
    data class Succeeded<Output>(val output: Output) : Terminal<Output>
    data class Failed(val cause: Exception) : Terminal<Nothing>
    data object Denied : Terminal<Nothing>
    data object TimedOut : Terminal<Nothing>
    data object Cancelled : Terminal<Nothing>
}

class ToolRun<out Output> internal constructor(
    val state: StateFlow<ToolState<Output>>,
    private val cancelAction: () -> Unit
) {
    fun cancel() = cancelAction()
}

/**
 * One user-triggered, bounded operation per run. Sharing its state never starts another operation.
 * Timed-out blocking platform calls retain their permit until they actually return.
 */
class ToolExecutor(parallelism: Int = 2) {
    private val permits = Semaphore(parallelism)

    fun <Input, Output> start(
        scope: CoroutineScope,
        request: ToolRequest<Input>,
        timeoutMillis: Long,
        permit: (Input) -> Boolean,
        execute: suspend (Input) -> Output
    ): ToolRun<Output> {
        require(timeoutMillis > 0)
        if (request.trigger != ToolTrigger.USER || !permit(request.input)) {
            return ToolRun(MutableStateFlow<ToolState<Output>>(ToolState.Denied).asStateFlow()) {}
        }

        val state = MutableStateFlow<ToolState<Output>>(ToolState.Running)
        val work = scope.async {
            permits.withPermit { capture { execute(request.input) } }
        }
        val observer = scope.launch {
            val result = withTimeoutOrNull(timeoutMillis) { work.await() }
            state.compareAndSet(ToolState.Running, result ?: ToolState.TimedOut)
            if (result == null) work.cancel()
        }
        observer.invokeOnCompletion {
            if (state.compareAndSet(ToolState.Running, ToolState.Cancelled)) work.cancel()
        }
        return ToolRun(state.asStateFlow()) {
            if (state.compareAndSet(ToolState.Running, ToolState.Cancelled)) {
                work.cancel()
                observer.cancel()
            }
        }
    }

    fun <Input, Output> evaluateLocal(
        request: ToolRequest<Input>,
        execute: (Input) -> Output
    ): ToolState.Terminal<Output> {
        if (request.trigger != ToolTrigger.USER) return ToolState.Denied
        return capture { execute(request.input) }
    }

    private inline fun <Output> capture(operation: () -> Output): ToolState.Terminal<Output> =
        try {
            ToolState.Succeeded(operation())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            ToolState.Denied
        } catch (failure: Exception) {
            ToolState.Failed(failure)
        }
}
