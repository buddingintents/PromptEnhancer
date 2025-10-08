package com.buddingintents.promptgen.data.providers

data class ProviderConfig(
    val providerId: String,
    val displayName: String,
    val baseUrl: String,
    val requiresApiKey: Boolean,
    val supportedModels: List<String>,
    val description: String? = null,
    val websiteUrl: String? = null,
    val maxTokens: Int = 4096,
    val supportsStreaming: Boolean = true
) {
    val isConfigured: Boolean
        get() = providerId.isNotBlank() && displayName.isNotBlank()
}
