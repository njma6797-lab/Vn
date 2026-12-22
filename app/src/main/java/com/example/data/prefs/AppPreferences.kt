package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vnDataStore by preferencesDataStore(name = "vn_digital_prefs")

class AppPreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("language")
    private val keyReducedMotion = booleanPreferencesKey("reduced_motion")
    private val keySavedPosts = stringSetPreferencesKey("saved_post_ids")

    val languageFlow: Flow<String> = context.vnDataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "en"
    }

    val reducedMotionFlow: Flow<Boolean> = context.vnDataStore.data.map { prefs ->
        prefs[keyReducedMotion] ?: false
    }

    val savedPostsFlow: Flow<Set<String>> = context.vnDataStore.data.map { prefs ->
        prefs[keySavedPosts] ?: emptySet()
    }

    suspend fun setLanguage(language: String) {
        context.vnDataStore.edit { prefs -> prefs[keyLanguage] = language }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.vnDataStore.edit { prefs -> prefs[keyReducedMotion] = enabled }
    }

    suspend fun toggleSavedPost(postId: String) {
        context.vnDataStore.edit { prefs ->
            val current = prefs[keySavedPosts]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(postId)) current.remove(postId)
            prefs[keySavedPosts] = current
        }
    }
}
