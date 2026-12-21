package com.codelabs.platform.ai.litertlm

import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.MessageCallback
import com.google.ai.edge.litertlm.ResponseFormat
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow

/** LiteRT-LM 0.16.1's Flow overload references a coroutines 1.11 ABI symbol. */
internal fun Conversation.streamFromCallbacks(prompt: String, responseFormat: ResponseFormat?): Flow<Message> = callbackFlow {
    val completed = AtomicBoolean()

    sendMessageAsync(prompt, object : MessageCallback {
        override fun onMessage(message: Message) {
            trySend(message)
        }

        override fun onDone() {
            completed.set(true)
            channel.close(null)
        }

        override fun onError(throwable: Throwable) {
            completed.set(true)
            channel.close(throwable)
        }
    }, responseFormat = responseFormat)

    awaitClose {
        if (!completed.get()) runCatching { cancelProcess() }
    }
}.buffer(Channel.UNLIMITED)
