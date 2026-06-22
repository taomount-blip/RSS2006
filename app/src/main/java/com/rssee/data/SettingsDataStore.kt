package com.rssee.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rssee.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

data class TranslationSettings(
    val apiKey: String = "",
    val modelName: String = "hunyuan-lite"
)

data class AppSettings(
    val apiKey: String = "",
    val modelName: String = "hunyuan-lite",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSize: Float = 16f
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val API_KEY_KEY = stringPreferencesKey("api_key")
        private val MODEL_NAME_KEY = stringPreferencesKey("model_name")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val FONT_SIZE_KEY = floatPreferencesKey("font_size")
    }

    val appSettings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            apiKey = prefs[API_KEY_KEY] ?: "",
            modelName = prefs[MODEL_NAME_KEY] ?: "hunyuan-lite",
            themeMode = try {
                ThemeMode.valueOf(prefs[THEME_MODE_KEY] ?: "SYSTEM")
            } catch (_: Exception) {
                ThemeMode.SYSTEM
            },
            fontSize = prefs[FONT_SIZE_KEY] ?: 16f
        )
    }

    val translationSettings: Flow<TranslationSettings> = context.settingsDataStore.data.map { prefs ->
        TranslationSettings(
            apiKey = prefs[API_KEY_KEY] ?: "",
            modelName = prefs[MODEL_NAME_KEY] ?: "hunyuan-lite"
        )
    }

    suspend fun getTranslationSettings(): TranslationSettings {
        val prefs = context.settingsDataStore.data.first()
        return TranslationSettings(
            apiKey = prefs[API_KEY_KEY] ?: "",
            modelName = prefs[MODEL_NAME_KEY] ?: "hunyuan-lite"
        )
    }

    suspend fun getThemeMode(): ThemeMode {
        val prefs = context.settingsDataStore.data.first()
        return try {
            ThemeMode.valueOf(prefs[THEME_MODE_KEY] ?: "SYSTEM")
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }
    }

    suspend fun saveApiKey(apiKey: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[API_KEY_KEY] = apiKey
        }
    }

    suspend fun saveModelName(modelName: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[MODEL_NAME_KEY] = modelName
        }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = mode.name
        }
    }

    suspend fun saveFontSize(size: Float) {
        context.settingsDataStore.edit { prefs ->
            prefs[FONT_SIZE_KEY] = size
        }
    }
}
