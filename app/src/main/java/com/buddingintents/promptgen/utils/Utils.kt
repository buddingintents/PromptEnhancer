package com.buddingintents.promptgen.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast

object Utils {

    fun ensurePromptOnly(text: String): String {
        // Remove common AI response prefixes and clean up the text
        var cleaned = text.trim()

        // Remove common prefixes
        val prefixesToRemove = listOf(
            "Here's an enhanced version:",
            "Here's the enhanced prompt:",
            "Enhanced prompt:",
            "Refined prompt:",
            "Here is the enhanced prompt:",
            "Here's a more detailed version:",
            "Here's an improved version:"
        )

        prefixesToRemove.forEach { prefix ->
            if (cleaned.startsWith(prefix, ignoreCase = true)) {
                cleaned = cleaned.substring(prefix.length).trim()
            }
        }

        // Remove quotes if the entire text is wrapped in them
        if (cleaned.startsWith("\"") && cleaned.endsWith("\"")) {
            cleaned = cleaned.substring(1, cleaned.length - 1).trim()
        }

        // Remove leading/trailing whitespace and ensure proper formatting
        return cleaned.trim()
    }

    fun isValidPrompt(text: String): Boolean {
        // Basic validation to check if the text looks like a prompt
        val invalidPatterns = listOf(
            "I cannot",
            "I can't",
            "I'm unable to",
            "I'm not able to",
            "I don't",
            "As an AI",
            "I apologize"
        )

        val lowerText = text.lowercase()
        return text.isNotBlank() &&
                text.length > 10 &&
                !invalidPatterns.any { lowerText.contains(it.lowercase()) }
    }

    fun copyToClipboard(context: Context, text: String, label: String = "Copied Text") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun formatTokenUsage(promptTokens: Int, completionTokens: Int, totalTokens: Int): String {
        return "Tokens: $totalTokens total ($promptTokens + $completionTokens)"
    }

    fun isNetworkError(error: String): Boolean {
        val networkKeywords = listOf("network", "connection", "timeout", "unreachable", "dns")
        val lowerError = error.lowercase()
        return networkKeywords.any { lowerError.contains(it) }
    }

    fun parseErrorMessage(httpCode: Int, message: String): String {
        return when (httpCode) {
            401 -> "Invalid API key. Please check your configuration."
            403 -> "Access forbidden. Check your API key permissions."
            429 -> "Rate limit exceeded. Please try again later."
            500 -> "Server error. Please try again later."
            else -> message
        }
    }
}