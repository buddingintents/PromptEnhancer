package com.buddingintents.promptgen.utils

object Utils {

    fun ensurePromptOnly(text: String): String {
        var cleaned = text.trim()

        val prefixesToRemove = listOf(
            "Here's a refined version:",
            "Here's the refined prompt:",
            "Refined prompt:",
            "Here is a refined version:",
            "Here is the refined prompt:",
            "Improved prompt:",
            "Enhanced prompt:"
        )

        for (prefix in prefixesToRemove) {
            if (cleaned.startsWith(prefix, ignoreCase = true)) {
                cleaned = cleaned.substring(prefix.length).trim()
                break
            }
        }

        if ((cleaned.startsWith("\"") && cleaned.endsWith("\"")) ||
            (cleaned.startsWith("'") && cleaned.endsWith("'"))) {
            cleaned = cleaned.substring(1, cleaned.length - 1)
        }

        return cleaned.trim()
    }

    fun isValidPrompt(text: String): Boolean {
        if (text.isBlank() || text.length < 10) return false

        val inappropriateMarkers = listOf(
            "I cannot", "I can't", "I'm not able to", "I'm unable to",
            "I don't think", "I cannot provide", "I can't provide",
            "Sorry, I cannot", "Sorry, I can't", "I'm not comfortable",
            "This request", "I should not", "I shouldn't"
        )

        return !inappropriateMarkers.any { text.contains(it, ignoreCase = true) }
    }

    fun getSystemPromptForTheme(theme: String): String {
        return when (theme.lowercase()) {
            "code" -> """
                You are an expert coding prompt engineer. Refine the user's prompt to be more specific for code generation.
                Focus on:
                - Specific programming language
                - Clear requirements and constraints
                - Expected input/output format
                - Error handling requirements
                Return only the refined prompt, no explanations.
            """.trimIndent()

            "story" -> """
                You are a creative writing prompt engineer. Refine the user's prompt for story generation.
                Focus on:
                - Character details and motivations
                - Setting and atmosphere
                - Plot structure and conflict
                - Tone and style preferences
                Return only the refined prompt, no explanations.
            """.trimIndent()

            "marketing" -> """
                You are a marketing prompt engineer. Refine the user's prompt for marketing content.
                Focus on:
                - Target audience demographics
                - Brand voice and tone
                - Key benefits and features
                - Call-to-action requirements
                Return only the refined prompt, no explanations.
            """.trimIndent()

            else -> """
                You are a prompt engineering expert. Refine and enhance the user's prompt to be clearer, more specific, and more likely to produce high-quality results.
                Focus on:
                - Clarity and specificity
                - Context and background information
                - Expected format and structure
                - Specific requirements and constraints
                Return only the refined prompt, no explanations.
            """.trimIndent()
        }
    }
}