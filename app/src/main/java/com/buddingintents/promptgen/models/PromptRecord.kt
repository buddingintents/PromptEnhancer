package com.buddingintents.promptgen.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PromptRecord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val input: String,
    val output: String,
    val timestamp: Long = System.currentTimeMillis(),
    val theme: String = "general",
    val provider: String = "openai",
    val model: String = "gpt-3.5-turbo",
    val tokensUsed: Int = 0
) : Parcelable {

    fun getFormattedDate(): String {
        val dateFormat = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return dateFormat.format(java.util.Date(timestamp))
    }
}