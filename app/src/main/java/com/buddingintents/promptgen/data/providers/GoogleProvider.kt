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

class GoogleProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {

    private val client = OkHttpClient()

    override suspend fun generateText(
        prompt: String,
        model: String?,
        maxTokens: Int?,
        temperature: Float
    ): LLMResponse = withContext(Dispatchers.IO) {
        try {
            val requestBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxTokens ?: config.maxTokens)
                })
            }

            val modelName = model ?: config.defaultModel
            val request = Request.Builder()
                .url("${config.baseUrl}/models/$modelName:generateContent?key=$apiKey")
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
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            // Google AI doesn't provide detailed usage stats in the same format
            LLMResponse(
                text = content.trim(),
                isSuccessful = true,
                usage = null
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
        val systemPrompt = "Act as an expert prompt engineer. Make this prompt more detailed and effective:"
        val enhancedPrompt = "$systemPrompt\n\n$originalPrompt"

        return generateText(enhancedPrompt, temperature = 0.3f)
    }

    override fun validateApiKey(): Boolean {
        return apiKey.length > 10 // Basic validation for Google AI keys
    }
}