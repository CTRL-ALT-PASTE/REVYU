package com.revyu.app.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

/** What a finished streamed chat completion adds up to. */
data class StreamedChat(
    val content: String,
    val finishReason: String?,
    val error: ApiError? = null
)

/**
 * Turns the server-sent-event lines of an OpenRouter streamed completion into text.
 * Call [acceptLine] once per raw line; [onContent] receives each new piece of reply text.
 * Keep-alive comments (": OPENROUTER PROCESSING"), blank lines and reasoning-only chunks are skipped.
 */
class ChatStreamParser(
    private val json: Json,
    private val onContent: (String) -> Unit = {}
) {
    private val content = StringBuilder()
    private var finishReason: String? = null
    private var error: ApiError? = null

    /** Returns true once the stream is over (the [DONE] marker or a mid-stream error). */
    fun acceptLine(line: String): Boolean {
        if (line.isBlank() || line.startsWith(":") || !line.startsWith("data:")) return false
        val payload = line.removePrefix("data:").trim()
        if (payload == "[DONE]") return true
        val chunk = runCatching { json.decodeFromString<ChatStreamChunk>(payload) }.getOrNull() ?: return false
        chunk.error?.let {
            error = ApiError(
                message = it.message.ifBlank { "The AI stopped partway through its reply." },
                code = (it.code as? JsonPrimitive)?.content?.toIntOrNull()
            )
            return true
        }
        val choice = chunk.choices.firstOrNull() ?: return false
        choice.delta?.content?.takeIf { it.isNotEmpty() }?.let {
            content.append(it)
            onContent(it)
        }
        choice.finishReason?.let { finishReason = it }
        return false
    }

    fun result(): StreamedChat = StreamedChat(content.toString(), finishReason, error)
}