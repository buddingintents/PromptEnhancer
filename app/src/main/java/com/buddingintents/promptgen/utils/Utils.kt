package com.buddingintents.promptgen.utils

object Utils {

    /**
     * Clean up the generated text to ensure it's a proper prompt
     */
    fun ensurePromptOnly(text: String): String {
        var cleaned = text.trim()

        // Remove common AI response prefixes
        val prefixesToRemove = listOf(
            "Here's a refined prompt:",
            "Here's the refined prompt:",
            "Refined prompt:",
            "Prompt:",
            "Here's a better version:",
            "Here's an improved prompt:",
            "Here is the prompt:",
            "Here is a refined prompt:"
        )

        prefixesToRemove.forEach { prefix ->
            if (cleaned.startsWith(prefix, ignoreCase = true)) {
                cleaned = cleaned.substring(prefix.length).trim()
            }
        }

        // Remove quotes if the entire text is wrapped in them
        if (cleaned.startsWith("\"") && cleaned.endsWith("\"")) {
            cleaned = cleaned.substring(1, cleaned.length - 1)
        }

        // Remove markdown formatting if present
        cleaned = cleaned.replace("```

            return cleaned.trim()
    }

    /**
     * Check if the generated text looks like a valid prompt
     */
    fun isValidPrompt(text: String): Boolean {
        val cleaned = text.trim().lowercase()

        // Check for minimum length
        if (cleaned.length < 10) return false

        // Check for AI response indicators (signs it's answering rather than creating a prompt)
        val responseIndicators = listOf(
            "i cannot",
            "i can't",
            "as an ai",
            "i'm sorry",
            "i apologize",
            "i don't have",
            "i cannot provide",
            "i'm not able to"
        )

        if (responseIndicators.any { cleaned.contains(it) }) {
            return false
        }

        // Check for prompt-like characteristics
        val promptIndicators = listOf(
            "write",
            "create",
            "generate",
            "develop",
            "design",
            "explain",
            "analyze",
            "describe",
            "provide",
            "help me",
            "please",
            "act as"
        )

        return promptIndicators.any { cleaned.contains(it) }
    }

    /**
     * Format timestamp for display
     */
    fun formatTimestamp(timestamp: Long): String {
        val date = java.util.Date(timestamp)
        val formatter = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return formatter.format(date)
    }

    /**
     * Truncate text for display
     */
    fun truncateText(text: String, maxLength: Int = 100): String {
        return if (text.length <= maxLength) {
            text
        } else {
            text.substring(0, maxLength) + "..."
        }
    }
}
