package com.buddingintents.promptgen.data.providers

class AnthropicProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {
    // Similar implementation adapted for Anthropic API
    override suspend fun generateText(prompt: String, model: String?, maxTokens: Int?): Result<String> {
        // Anthropic-specific implementation
        return Result.failure(NotImplementedError("Anthropic provider not yet implemented"))
    }

    override suspend fun generateStream(prompt: String, model: String?, maxTokens: Int?, onToken: (String) -> Unit): Result<Unit> {
        return Result.failure(NotImplementedError("Anthropic streaming not yet implemented"))
    }
}