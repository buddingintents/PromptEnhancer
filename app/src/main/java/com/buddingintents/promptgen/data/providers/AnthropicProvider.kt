package com.buddingintents.promptgen.data.providers

import com.buddingintents.promptgen.models.LLMResponse
import com.buddingintents.promptgen.models.TokenUsage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class AnthropicProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("x-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("anthropic-version", "2023-06-01")
                .build()
            chain.proceed(request)
        }
        .build()

    override suspend fun generateText(
        prompt: String,
        model: String?,
        maxTokens: Int?,
        temperature: Float
    ): LLMResponse = withContext(Dispatchers.IO) {
        try {
            val requestBody = JSONObject().apply {
                put("model", model ?: config.defaultModel)
                put("max_tokens", maxTokens ?: config.maxTokens)
                put("temperature", temperature)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
            }

            val request = Request.Builder()
                .url("${config.baseUrl}/messages")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext LLMResponse(
                    text = "",
                    isSuccessful = false,
                    errorMessage = "HTTP ${response.code}: ${response.message}"
                )
            }

            val responseBody = response.body?.string() ?: ""
            val jsonResponse = JSONObject(responseBody)

            val content = jsonResponse
                .getJSONArray("content")
                .getJSONObject(0)
                .getString("text")

            val usage = if (jsonResponse.has("usage")) {
                val usageObj = jsonResponse.getJSONObject("usage")
                TokenUsage(
                    promptTokens = usageObj.getInt("input_tokens"),
                    completionTokens = usageObj.getInt("output_tokens"),
                    totalTokens = usageObj.getInt("input_tokens") + usageObj.getInt("output_tokens")
                )
            } else null

            LLMResponse(
                text = content.trim(),
                isSuccessful = true,
                usage = usage
            )

        } catch (e: Exception) {
            LLMResponse(
                text = "",
                isSuccessful = false,
                errorMessage = e.message ?: "Unknown error"
            )
        }
    }

    override suspend fun generateRefinedPrompt(
        originalPrompt: String,
        theme: String
    ): LLMResponse {
        val systemPrompt = "You are an expert prompt engineer. Enhance the following prompt to be more clear, specific, and effective."
        val enhancedPrompt = "$systemPrompt\n\nOriginal: $originalPrompt\n\nEnhanced:"

        return generateText(enhancedPrompt, temperature = 0.3f)
    }

    override fun validateApiKey(): Boolean {
        return apiKey.startsWith("sk-ant-") && apiKey.length > 20
    }
}