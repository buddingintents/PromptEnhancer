package com.buddingintents.promptgen.data.providers

import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.models.LLMResponse

abstract class AIProvider(
    protected val credential: ProviderCredential
) {
    abstract val config: ProviderConfig
    abstract val apiKey: String

    abstract suspend fun generateText(
        prompt: String,
        model: String = config.defaultModel,
        maxTokens: Int = 1000
    ): LLMResponse

    abstract suspend fun generateRefinedPrompt(
        originalPrompt: String,
        theme: String = "general"
    ): LLMResponse

    abstract suspend fun validateApiKey(): Boolean

    open fun isConfigured(): Boolean {
        return apiKey.isNotBlank()
    }

    open fun getDisplayName(): String {
        return config.displayName
    }

    open fun requiresApiKey(): Boolean {
        return config.requiresApiKey
    }
}
