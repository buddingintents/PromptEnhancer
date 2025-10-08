package com.buddingintents.promptgen.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LLMResponse(
    val text: String,
    val isSuccessful: Boolean,
    val errorMessage: String? = null,
    val usage: TokenUsage? = null,
    val model: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class TokenUsage(
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int
) : Parcelable