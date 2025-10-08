package com.buddingintents.promptgen.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buddingintents.promptgen.models.PromptRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "history")

class HistoryRepository(private val context: Context) {

    private val gson = Gson()
    private val historyKey = stringPreferencesKey("prompt_history")

    suspend fun addRecord(record: PromptRecord) {
        context.dataStore.edit { preferences ->
            val currentHistory = getHistoryList(preferences[historyKey])
            val updatedHistory = listOf(record) + currentHistory.take(99) // Keep last 100 records
            preferences[historyKey] = gson.toJson(updatedHistory)
        }
    }

    suspend fun getHistory(): List<PromptRecord> {
        return context.dataStore.data.first().let { preferences ->
            getHistoryList(preferences[historyKey])
        }
    }

    fun getHistoryFlow(): Flow<List<PromptRecord>> {
        return context.dataStore.data.map { preferences ->
            getHistoryList(preferences[historyKey])
        }
    }

    suspend fun deleteRecord(recordId: String) {
        context.dataStore.edit { preferences ->
            val currentHistory = getHistoryList(preferences[historyKey])
            val updatedHistory = currentHistory.filter { it.id != recordId }
            preferences[historyKey] = gson.toJson(updatedHistory)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences[historyKey] = gson.toJson(emptyList<PromptRecord>())
        }
    }

    private fun getHistoryList(jsonString: String?): List<PromptRecord> {
        return if (jsonString.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<PromptRecord>>() {}.type
                gson.fromJson(jsonString, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}