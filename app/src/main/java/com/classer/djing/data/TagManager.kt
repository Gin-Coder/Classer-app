package com.classer.djing.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tags_preferences")

class TagManager(private val context: Context) {
    private val tagsKey = stringSetPreferencesKey("tags")
    
    companion object {
        val DEFAULT_TAGS = setOf("dril_", "reggae_", "mashup_", "afro_", "trap_")
    }
    
    val tags: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[tagsKey] ?: DEFAULT_TAGS
    }
    
    suspend fun getTags(): Set<String> {
        val preferences = context.dataStore.data.first()
        return preferences[tagsKey] ?: DEFAULT_TAGS
    }
    
    suspend fun addTag(tag: String) {
        context.dataStore.edit { preferences ->
            val currentTags = preferences[tagsKey]?.toMutableSet() ?: DEFAULT_TAGS.toMutableSet()
            currentTags.add(tag)
            preferences[tagsKey] = currentTags
        }
    }
    
    suspend fun removeTag(tag: String) {
        context.dataStore.edit { preferences ->
            val currentTags = preferences[tagsKey]?.toMutableSet() ?: DEFAULT_TAGS.toMutableSet()
            currentTags.remove(tag)
            if (currentTags.isEmpty()) {
                preferences.remove(tagsKey)
            } else {
                preferences[tagsKey] = currentTags
            }
        }
    }
    
    suspend fun initializeDefaultTags() {
        context.dataStore.edit { preferences ->
            if (preferences[tagsKey] == null) {
                preferences[tagsKey] = DEFAULT_TAGS
            }
        }
    }
}

