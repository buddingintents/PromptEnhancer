package com.buddingintents.promptgen.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.data.providers.AIProvider
import com.buddingintents.promptgen.data.providers.ProviderFactory
import com.buddingintents.promptgen.models.LLMResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first

private val Context.providerDataStore: DataStore<Preferences> by preferencesDataStore(name = "providers")

class LLMRepository(private val context: Context) {

    private val gson = Gson()
    private val credentialsKey = stringPreferencesKey("provider_credentials")
    private val activeProviderKey = stringPreferencesKey("active_provider")

    suspend fun addProviderCredential(credential: ProviderCredential) {
        context.providerDataStore.edit { preferences ->
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.filter { it.providerId != credential.providerId } + credential
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
        }
    }

    suspend fun getProviderCredentials(): List<ProviderCredential> {
        return context.providerDataStore.data.first().let { preferences ->
            getCredentialsList(preferences[credentialsKey])
        }
    }

    suspend fun setActiveProvider(providerId: String) {
        context.providerDataStore.edit { preferences ->
            // Deactivate all providers
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.map {
                it.copy(isActive = it.providerId == providerId)
            }
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
            preferences[activeProviderKey] = providerId
        }
    }

    suspend fun getActiveProvider(): AIProvider {
        val preferences = context.providerDataStore.data.first()
        val credentials = getCredentialsList(preferences[credentialsKey])
        val activeProviderId = preferences[activeProviderKey] ?: "openai"

        val activeCredential = credentials.find { it.isActive && it.providerId == activeProviderId }
            ?: credentials.find { it.providerId == activeProviderId }
            ?: ProviderCredential(providerId = "openai")

        return ProviderFactory.createProvider(activeCredential)
            ?: throw IllegalStateException("Failed to create provider for ${activeCredential.providerId}")
    }

    suspend fun isProviderConfigured(): Boolean {
        val credentials = getProviderCredentials()
        return credentials.any { it.isActive && it.apiKey.isNotBlank() }
    }

    suspend fun generateRefinedPrompt(originalPrompt: String, theme: String): LLMResponse {
        return try {
            val provider = getActiveProvider()
            provider.generateRefinedPrompt(originalPrompt, theme)
        } catch (e: Exception) {
            LLMResponse(
                text = "",
                isSuccessful = false,
                errorMessage = "Failed to generate prompt: ${e.message}"
            )
        }
    }

    suspend fun deleteProvider(providerId: String) {
        context.providerDataStore.edit { preferences ->
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.filter { it.providerId != providerId }
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
        }
    }

    private fun getCredentialsList(jsonString: String?): List<ProviderCredential> {
        return if (jsonString.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<ProviderCredential>>() {}.type
                gson.fromJson(jsonString, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}