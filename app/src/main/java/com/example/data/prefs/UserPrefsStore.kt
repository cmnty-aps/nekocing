package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nekostream_prefs")

class UserPrefsStore(private val context: Context) {
  companion object {
    private val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    private val PREFERRED_SERVER = intPreferencesKey("preferred_server")
    private const val MAX_SEARCHES = 8
    private const val DELIM = "\u001F"
  }

  val recentSearches: Flow<List<String>> =
    context.dataStore.data.map { prefs ->
      prefs[RECENT_SEARCHES]
        ?.split(DELIM)
        ?.map { it.trim() }
        ?.filter { it.isNotBlank() }
        ?: emptyList()
    }

  val preferredServer: Flow<Int> =
    context.dataStore.data.map { prefs -> prefs[PREFERRED_SERVER] ?: 1 }

  suspend fun addRecentSearch(query: String) {
    val clean = query.trim()
    if (clean.isBlank()) return
    context.dataStore.edit { prefs ->
      val current =
        prefs[RECENT_SEARCHES]
          ?.split(DELIM)
          ?.map { it.trim() }
          ?.filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
          ?: emptyList()
      val updated = (listOf(clean) + current).take(MAX_SEARCHES)
      prefs[RECENT_SEARCHES] = updated.joinToString(DELIM)
    }
  }

  suspend fun clearRecentSearches() {
    context.dataStore.edit { prefs -> prefs.remove(RECENT_SEARCHES) }
  }

  suspend fun setPreferredServer(serverIndex: Int) {
    context.dataStore.edit { prefs -> prefs[PREFERRED_SERVER] = serverIndex.coerceAtLeast(1) }
  }
}
