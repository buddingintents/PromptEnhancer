package com.buddingintents.promptgen.data.providers

import com.buddingintents.promptgen.data.ProviderCredential

object ProviderFactory {

    private val providerConfigs = mapOf(
        "openai" to ProviderConfig(
            id = "openai",
            displayName = "OpenAI",
            baseUrl = "https://api.openai.com/v1",
            defaultModel = "gpt-3.5-turbo",
            supportedModels = listOf("gpt-3.5-turbo", "gpt-4", "gpt-4-turbo-preview"),
            apiKeyRequired = true,
            description = "OpenAI GPT models for text generation"
        ),
        "anthropic" to ProviderConfig(
            id = "anthropic",
            displayName = "Anthropic",
            baseUrl = "https://api.anthropic.com/v1",
            defaultModel = "claude-3-haiku-20240307",
            supportedModels = listOf("claude-3-haiku-20240307", "claude-3-sonnet-20240229", "claude-3-opus-20240229"),
            apiKeyRequired = true,
            description = "Anthropic Claude models for text generation"
        ),
        "google" to ProviderConfig(
            id = "google",
            displayName = "Google AI",
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            defaultModel = "gemini-pro",
            supportedModels = listOf("gemini-pro", "gemini-pro-vision"),
            apiKeyRequired = true,
            description = "Google Gemini models for text generation"
        )
    )

    fun getProviderConfig(providerId: String): ProviderConfig? = providerConfigs[providerId]

    fun getAllProviderConfigs(): List<ProviderConfig> = providerConfigs.values.toList()

    fun createProvider(credential: ProviderCredential): AIProvider? {
        val config = getProviderConfig(credential.providerId) ?: return null

        return when (credential.providerId) {
            "openai" -> OpenAIProvider(config, credential.apiKey)
            "anthropic" -> AnthropicProvider(config, credential.apiKey)
            "google" -> GoogleProvider(config, credential.apiKey)
            else -> null
        }
    }

    fun isValidProviderId(providerId: String): Boolean = providerConfigs.containsKey(providerId)

    fun getDefaultProvider(): ProviderConfig = providerConfigs["openai"]!!
}