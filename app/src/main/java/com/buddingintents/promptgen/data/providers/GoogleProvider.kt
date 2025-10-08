package com.buddingintents.promptgen.data.providers

class GoogleProvider(
    override val config: ProviderConfig,
    override val apiKey: String
) : AIProvider {
    // Google Gemini-specific implementation
    override suspend fun generateText(prompt: String, model: String?, maxTokens: Int?): Result<String> {
        return Result.failure(NotImplementedError("Google provider not yet implemented"))
    }

    override suspend fun generateStream(prompt: String, model: String?, maxTokens: Int?, onToken: (String) -> Unit): Result<Unit> {
        return Result.failure(NotImplementedError("Google streaming not yet implemented"))
    }
}