package com.buddingintents.promptgen.repository

import android.content.Context
import android.content.SharedPreferences
import com.buddingintents.promptgen.models.PromptRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("prompt_history", Context.MODE_PRIVATE)
    private val historyKey = "history_records"

    suspend fun addRecord(record: PromptRecord) = withContext(Dispatchers.IO) {
        val records = getAllRecords().toMutableList()
        records.add(0, record) // Add to beginning

        // Keep only last 100 records
        if (records.size > 100) {
            records.subList(100, records.size).clear()
        }

        saveRecords(records)
    }

    suspend fun getAllRecords(): List<PromptRecord> = withContext(Dispatchers.IO) {
        try {
            val jsonString = prefs.getString(historyKey, "[]") ?: "[]"
            val jsonArray = JSONArray(jsonString)
            val records = mutableListOf<PromptRecord>()

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                records.add(
                    PromptRecord(
                        input = jsonObject.getString("input"),
                        output = jsonObject.getString("output"),
                        timestamp = jsonObject.getLong("timestamp"),
                        theme = jsonObject.optString("theme", "general"),
                        provider = jsonObject.optString("provider", "unknown"),
                        id = jsonObject.optString("id", java.util.UUID.randomUUID().toString())
                    )
                )
            }

            records.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun deleteRecord(record: PromptRecord) = withContext(Dispatchers.IO) {
        val records = getAllRecords().toMutableList()
        records.removeAll { it.id == record.id }
        saveRecords(records)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        prefs.edit().remove(historyKey).apply()
    }

    private fun saveRecords(records: List<PromptRecord>) {
        val jsonArray = JSONArray()
        records.forEach { record ->
            val jsonObject = JSONObject().apply {
                put("input", record.input)
                put("output", record.output)
                put("timestamp", record.timestamp)
                put("theme", record.theme)
                put("provider", record.provider)
                put("id", record.id)
            }
            jsonArray.put(jsonObject)
        }

        prefs.edit().putString(historyKey, jsonArray.toString()).apply()
    }
}
