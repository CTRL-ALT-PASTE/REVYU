package com.revyu.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

interface OpenRouterApi {
    @POST("chat/completions")
    suspend fun createChatCompletion(@Body request: ChatCompletionRequest): ChatCompletionResponse

    /** Same endpoint with stream = true; the body is read line by line as it arrives. */
    @Streaming
    @POST("chat/completions")
    suspend fun createChatCompletionStream(@Body request: ChatCompletionRequest): ResponseBody

    companion object {
        const val BASE_URL = "https://openrouter.ai/api/v1/"
        const val MODEL_ID = "nvidia/nemotron-3-ultra-550b-a55b:free"
    }
}