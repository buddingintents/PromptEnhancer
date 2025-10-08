package com.buddingintents.promptgen.data.providers

interface AIProvider {
    val config: ProviderConfig
    val apiKey: String

    suspend fun generateText(
        prompt: String,
        model: String? = null,
        maxTokens: Int? = null
    ): Result<String>

    suspend fun generateStream(
        prompt: String,
        model: String? = null,
        maxTokens: Int? = null,
        onToken: (String) -> Unit
    ): Result<Unit>

    fun isConfigured(): Boolean = apiKey.isNotBlank()

    fun getDefaultModel(): String = config.supportedModels.firstOrNull() ?: ""
}
