package com.buddingintents.promptgen.data.providers

data class ProviderConfig(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val requiresApiKey: Boolean = true,
    val supportedModels: List<String> = emptyList(),
    val maxTokens: Int = 4000,
    val supportsCustomEndpoint: Boolean = false,
    val supportsCustomModel: Boolean = false
) {
    companion object {
        val OPENAI = ProviderConfig(
            id = "openai",
            displayName = "OpenAI",
            baseUrl = "https://api.openai.com/v1",
            defaultModel = "gpt-3.5-turbo",
            requiresApiKey = true,
            supportedModels = listOf("gpt-3.5-turbo", "gpt-4", "gpt-4-turbo", "gpt-4o"),
            maxTokens = 4000,
            supportsCustomEndpoint = true,
            supportsCustomModel = true
        )

        val ANTHROPIC = ProviderConfig(
            id = "anthropic",
            displayName = "Anthropic",
            baseUrl = "https://api.anthropic.com/v1",
            defaultModel = "claude-3-sonnet-20240229",
            requiresApiKey = true,
            supportedModels = listOf("claude-3-opus-20240229", "claude-3-sonnet-20240229", "claude-3-haiku-20240307"),
            maxTokens = 4000,
            supportsCustomEndpoint = false,
            supportsCustomModel = false
        )

        val GOOGLE = ProviderConfig(
            id = "google",
            displayName = "Google Gemini",
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            defaultModel = "gemini-1.5-flash",
            requiresApiKey = true,
            supportedModels = listOf("gemini-1.5-flash", "gemini-1.5-pro", "gemini-pro"),
            maxTokens = 4000,
            supportsCustomEndpoint = false,
            supportsCustomModel = false
        )

        fun getAllConfigs(): List<ProviderConfig> {
            return listOf(OPENAI, ANTHROPIC, GOOGLE)
        }

        fun getConfigById(id: String): ProviderConfig? {
            return getAllConfigs().find { it.id == id }
        }
    }
}
