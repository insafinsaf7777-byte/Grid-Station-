package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LanguageMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "grid_settings")

data class UserSettings(
    val darkMode: Boolean = true,
    val languageMode: LanguageMode = LanguageMode.BILINGUAL,
    val fontScale: Float = 1.0f,
    val lightweight3D: Boolean = false
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LIGHTWEIGHT_3D = booleanPreferencesKey("lightweight_3d")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val langName = prefs[Keys.LANGUAGE] ?: LanguageMode.BILINGUAL.name
        val lang = runCatching { LanguageMode.valueOf(langName) }.getOrDefault(LanguageMode.BILINGUAL)
        UserSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            languageMode = lang,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.9f, 1.3f),
            lightweight3D = prefs[Keys.LIGHTWEIGHT_3D] ?: false
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.dataStore.edit { it[Keys.LANGUAGE] = mode.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.9f, 1.3f) }
    }

    suspend fun setLightweight3D(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIGHTWEIGHT_3D] = enabled }
    }
}
