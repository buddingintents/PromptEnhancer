package com.buddingintents.promptgen.data.providers

import com.buddingintents.promptgen.data.ProviderCredential

object ProviderFactory {

    private val providerConfigs = mapOf(
        "openai" to ProviderConfig(
            providerId = "openai",
            displayName = "OpenAI GPT",
            baseUrl = "https://api.openai.com/v1",
            requiresApiKey = true,
            supportedModels = listOf("gpt-3.5-turbo", "gpt-4", "gpt-4-turbo")
        ),
        "anthropic" to ProviderConfig(
            providerId = "anthropic",
            displayName = "Anthropic Claude",
            baseUrl = "https://api.anthropic.com/v1",
            requiresApiKey = true,
            supportedModels = listOf("claude-3-haiku", "claude-3-sonnet", "claude-3-opus")
        ),
        "google" to ProviderConfig(
            providerId = "google",
            displayName = "Google Gemini",
            baseUrl = "https://generativelanguage.googleapis.com/v1",
            requiresApiKey = true,
            supportedModels = listOf("gemini-pro", "gemini-pro-vision")
        ),
        "cohere" to ProviderConfig(
            providerId = "cohere",
            displayName = "Cohere",
            baseUrl = "https://api.cohere.ai/v1",
            requiresApiKey = true,
            supportedModels = listOf("command", "command-light", "command-nightly")
        ),
        "huggingface" to ProviderConfig(
            providerId = "huggingface",
            displayName = "Hugging Face",
            baseUrl = "https://api-inference.huggingface.co/models",
            requiresApiKey = true,
            supportedModels = listOf("microsoft/DialoGPT-medium", "facebook/blenderbot-400M-distill")
        )
    )

    fun getProviderConfig(providerId: String): ProviderConfig? {
        return providerConfigs[providerId]
    }

    fun getAllProviderConfigs(): List<ProviderConfig> {
        return providerConfigs.values.toList()
    }

    fun getSupportedProviderIds(): List<String> {
        return providerConfigs.keys.toList()
    }

    fun createProvider(credential: ProviderCredential): AIProvider? {
        val config = getProviderConfig(credential.providerId) ?: return null

        return when (credential.providerId) {
            "openai" -> OpenAIProvider(config, credential.apiKey)
            "anthropic" -> AnthropicProvider(config, credential.apiKey)
            "google" -> GoogleProvider(config, credential.apiKey)
            "cohere" -> CohereProvider(config, credential.apiKey)
            "huggingface" -> HuggingFaceProvider(config, credential.apiKey)
            else -> null
        }
    }

    fun isValidProviderId(providerId: String): Boolean {
        return providerConfigs.containsKey(providerId)
    }
}
