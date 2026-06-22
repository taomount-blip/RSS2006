package com.rssee.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rssee.data.SettingsDataStore
import com.rssee.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val apiKey: String = "",
    val modelName: String = "hunyuan-lite",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSize: Float = 16f,
    val cacheArticleCount: Int = 0
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsDataStore.appSettings.collect { settings ->
                _uiState.value = _uiState.value.copy(
                    apiKey = settings.apiKey,
                    modelName = settings.modelName,
                    themeMode = settings.themeMode,
                    fontSize = settings.fontSize
                )
            }
        }
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            settingsDataStore.saveApiKey(apiKey)
        }
    }

    fun saveModelName(modelName: String) {
        viewModelScope.launch {
            settingsDataStore.saveModelName(modelName)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsDataStore.saveThemeMode(mode)
            _uiState.value = _uiState.value.copy(themeMode = mode)
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch {
            settingsDataStore.saveFontSize(size)
            _uiState.value = _uiState.value.copy(fontSize = size)
        }
    }
}
