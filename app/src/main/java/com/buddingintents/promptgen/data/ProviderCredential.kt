package com.buddingintents.promptgen.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProviderCredential(
    val providerId: String,
    val apiKey: String = "",
    val isActive: Boolean = false,
    val displayName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastUsed: Long = 0L
) : Parcelable {

    fun isConfigured(): Boolean = apiKey.isNotBlank()

    fun activate(): ProviderCredential = copy(isActive = true, lastUsed = System.currentTimeMillis())

    fun deactivate(): ProviderCredential = copy(isActive = false)

    fun updateApiKey(newApiKey: String): ProviderCredential =
        copy(apiKey = newApiKey, lastUsed = System.currentTimeMillis())
}