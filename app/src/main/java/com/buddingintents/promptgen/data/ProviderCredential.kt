package com.buddingintents.promptgen.data

@Parcelize
data class ProviderCredential(
    val providerId: String,
    val apiKey: String = "",
    val customEndpoint: String? = null,  // ADD THIS
    val customModel: String? = null,     // ADD THIS
    val isActive: Boolean = false        // ADD THIS
) : Parcelable {

    // ADD THESE METHODS
    fun getDisplayName(): String {
        return when (providerId) {
            "openai" -> "OpenAI"
            "anthropic" -> "Anthropic"
            "google" -> "Google Gemini"
            else -> providerId.replaceFirstChar { it.uppercase() }
        }
    }

    fun isConfigured(): Boolean {
        return apiKey.isNotBlank()
    }
}