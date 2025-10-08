package com.buddingintents.promptgen.data.providers

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProviderConfig(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val supportedModels: List<String>,
    val apiKeyRequired: Boolean = true,
    val description: String = "",
    val maxTokens: Int = 4096,
    val supportsStreaming: Boolean = true
) : Parcelable {

    fun isModelSupported(model: String): Boolean = supportedModels.contains(model)

    fun getDefaultHeaders(apiKey: String): Map<String, String> = when (id) {
        "openai" -> mapOf(
            "Authorization" to "Bearer $apiKey",
            "Content-Type" to "application/json"
        )
        "anthropic" -> mapOf(
            "x-api-key" to apiKey,
            "Content-Type" to "application/json",
            "anthropic-version" to "2023-06-01"
        )
        "google" -> mapOf(
            "Content-Type" to "application/json"
        )
        else -> mapOf("Content-Type" to "application/json")
    }
}