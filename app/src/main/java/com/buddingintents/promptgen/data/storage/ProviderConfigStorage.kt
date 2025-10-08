package com.buddingintents.promptgen.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buddingintents.promptgen.data.ProviderCredential
import com.buddingintents.promptgen.data.providers.ProviderFactory
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first

private val Context.providerConfigDataStore: DataStore<Preferences> by preferencesDataStore(name = "provider_config")

class ProviderConfigStorage(private val context: Context) {

    private val gson = Gson()
    private val credentialsKey = stringPreferencesKey("provider_credentials")
    private val activeProviderKey = stringPreferencesKey("active_provider")

    suspend fun saveProviderCredential(credential: ProviderCredential) {
        context.providerConfigDataStore.edit { preferences ->
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.filter { it.providerId != credential.providerId } + credential
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
        }
    }

    suspend fun getAllConfiguredProviders(): List<ProviderCredential> {
        return context.providerConfigDataStore.data.first().let { preferences ->
            getCredentialsList(preferences[credentialsKey])
        }
    }

    suspend fun getProviderCredential(providerId: String): ProviderCredential? {
        val credentials = getAllConfiguredProviders()
        return credentials.find { it.providerId == providerId }
    }

    suspend fun setActiveProvider(providerId: String) {
        context.providerConfigDataStore.edit { preferences ->
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.map {
                it.copy(isActive = it.providerId == providerId)
            }
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
            preferences[activeProviderKey] = providerId
        }
    }

    suspend fun getActiveProviderId(): String {
        return context.providerConfigDataStore.data.first()[activeProviderKey] ?: "openai"
    }

    suspend fun getActiveProvider(): ProviderCredential? {
        val activeProviderId = getActiveProviderId()
        val credentials = getAllConfiguredProviders()
        return credentials.find { it.isActive && it.providerId == activeProviderId }
            ?: credentials.find { it.providerId == activeProviderId }
    }

    suspend fun isProviderConfigured(providerId: String): Boolean {
        val credential = getProviderCredential(providerId)
        return credential?.isConfigured() == true
    }

    suspend fun removeProviderConfig(providerId: String) {
        context.providerConfigDataStore.edit { preferences ->
            val currentCredentials = getCredentialsList(preferences[credentialsKey])
            val updatedCredentials = currentCredentials.filter { it.providerId != providerId }
            preferences[credentialsKey] = gson.toJson(updatedCredentials)
        }
    }

    fun getProviderNames(): List<String> {
        return ProviderFactory.getProviderNames()
    }

    fun findProviderIdByName(displayName: String): String? {
        return ProviderFactory.findProviderIdByName(displayName)
    }

    fun requiresApiKey(providerId: String): Boolean {
        return ProviderFactory.getProviderConfig(providerId)?.requiresApiKey ?: true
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