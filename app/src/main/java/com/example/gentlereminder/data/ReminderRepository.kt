package com.example.gentlereminder.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gentlereminder.ui.Reminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore by preferencesDataStore(name = "settings")

class ReminderRepository(private val context: Context) {
    private val REMINDERS_KEY = stringPreferencesKey("reminders_json")
    private val TEMPLATES_KEY = stringPreferencesKey("templates_json")

    val reminders: Flow<List<Reminder>> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[REMINDERS_KEY] ?: "[]"
            try {
                Json.decodeFromString(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun saveReminders(reminders: List<Reminder>) {
        val jsonString = Json.encodeToString(reminders)
        context.dataStore.edit { preferences ->
            preferences[REMINDERS_KEY] = jsonString
        }
    }

    val templates: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[TEMPLATES_KEY] ?: "[]"
            try {
                Json.decodeFromString(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun saveTemplates(templates: List<String>) {
        val jsonString = Json.encodeToString(templates)
        context.dataStore.edit { preferences ->
            preferences[TEMPLATES_KEY] = jsonString
        }
    }
}
