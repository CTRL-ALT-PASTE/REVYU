package com.revyu.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ChatMessage(
    val role: String,
    val content: String
)

/** Reply message. content can be null when a reasoning model runs out of tokens while thinking. */
@Serializable
data class ChatResponseMessage(
    val role: String? = null,
    val content: String? = null
)

@Serializable
data class ReasoningConfig(
    val enabled: Boolean = true,
    val effort: String = "low",
    /** We don't surface reasoning text in the UI, so ask OpenRouter to omit it from the payload. */
    val exclude: Boolean = true
)

@Serializable
data class ResponseFormat(
    val type: String = "json_object"
)

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.4,
    @SerialName("max_tokens") val maxTokens: Int = 12000,
    @SerialName("top_p") val topP: Double = 0.95,
    val reasoning: ReasoningConfig = ReasoningConfig(),
    @SerialName("response_format") val responseFormat: ResponseFormat? = ResponseFormat(),
    /** true asks OpenRouter for a server-sent-event stream; false is omitted from the JSON entirely. */
    val stream: Boolean = false
)

@Serializable
data class ChatChoice(
    val message: ChatResponseMessage,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class ChatCompletionResponse(
    val id: String? = null,
    val choices: List<ChatChoice> = emptyList(),
    val error: ApiError? = null
)

@Serializable
data class ApiError(
    val message: String,
    val code: Int? = null
)

/** One server-sent-event chunk of a streamed completion. */
@Serializable
data class ChatStreamChunk(
    val choices: List<ChatStreamChoice> = emptyList(),
    val error: ChatStreamError? = null
)

/** Mid-stream errors carry a string or numeric code depending on the provider, so keep it loose. */
@Serializable
data class ChatStreamError(
    val message: String = "",
    val code: JsonElement? = null
)

@Serializable
data class ChatStreamChoice(
    val delta: ChatStreamDelta? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class ChatStreamDelta(
    val content: String? = null
)