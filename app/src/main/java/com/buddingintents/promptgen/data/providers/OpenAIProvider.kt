package com.buddingintents.promptgen.data.providers

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class OpenAIProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {

    override suspend fun generateText(
        prompt: String,
        model: String?,
        maxTokens: Int?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("${config.baseUrl}/chat/completions")
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val requestBody = JSONObject().apply {
                put("model", model ?: getDefaultModel())
                put("messages", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", maxTokens ?: config.maxTokens)
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            if (connection.responseCode == 200) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                    reader.readText()
                }

                val jsonResponse = JSONObject(response)
                val content = jsonResponse
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")

                Result.success(content)
            } else {
                val error = BufferedReader(InputStreamReader(connection.errorStream)).use { reader ->
                    reader.readText()
                }
                Result.failure(Exception("API Error: ${connection.responseCode} - $error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateStream(
        prompt: String,
        model: String?,
        maxTokens: Int?,
        onToken: (String) -> Unit
    ): Result<Unit> {
        // Implementation for streaming would go here
        // For now, we'll use the non-streaming version
        return try {
            val result = generateText(prompt, model, maxTokens)
            result.fold(
                onSuccess = { text ->
                    onToken(text)
                    Result.success(Unit)
                },
                onFailure = { exception ->
                    Result.failure(exception)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
