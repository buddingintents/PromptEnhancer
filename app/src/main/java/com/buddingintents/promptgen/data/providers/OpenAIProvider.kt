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
import java.io.IOException

class OpenAIProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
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
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", maxTokens ?: config.maxTokens)
                put("temperature", temperature)
            }

            val request = Request.Builder()
                .url("${config.baseUrl}/chat/completions")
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
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")

            val usage = if (jsonResponse.has("usage")) {
                val usageObj = jsonResponse.getJSONObject("usage")
                TokenUsage(
                    promptTokens = usageObj.getInt("prompt_tokens"),
                    completionTokens = usageObj.getInt("completion_tokens"),
                    totalTokens = usageObj.getInt("total_tokens")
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
        val systemPrompt = when (theme) {
            "code" -> "You are an expert at writing clear, detailed coding prompts. Enhance the user's prompt to be more specific about programming requirements, technologies, and expected outcomes."
            "story" -> "You are an expert at writing creative story prompts. Enhance the user's prompt with vivid details, character development, and narrative structure."
            "marketing" -> "You are an expert at writing effective marketing prompts. Enhance the user's prompt with persuasive language, target audience details, and clear call-to-action."
            else -> "You are an expert at writing clear, detailed prompts. Enhance the user's prompt to be more specific, actionable, and likely to produce better results."
        }

        val enhancedPrompt = "$systemPrompt\n\nOriginal prompt: $originalPrompt\n\nEnhanced prompt:"

        return generateText(enhancedPrompt, temperature = 0.3f)
    }

    override fun validateApiKey(): Boolean {
        // Simple validation - could be enhanced with actual API call
        return apiKey.startsWith("sk-") && apiKey.length > 20
    }
}