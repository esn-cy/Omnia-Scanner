package org.esncy.esnscanner.models

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.esncy.esnscanner.dataStore

@Serializable
data class Settings(
    var localSectionName: String?,
    var localSectionCode: String?,
    var localSectionDomain: String?,
    var spreadsheetID: String?
)

sealed interface SettingsUIState {
    data object Loading : SettingsUIState
    data object Unconfigured : SettingsUIState
    data class Success(val result: Settings) : SettingsUIState
    data class Error(val error: Exception? = null) : SettingsUIState
}

class SettingsViewModel : ViewModel() {
    private val KEY_LOCAL_SECTION_NAME = stringPreferencesKey("localSectionName")
    private val KEY_LOCAL_SECTION_CODE = stringPreferencesKey("localSectionCode")
    private val KEY_LOCAL_SECTION_DOMAIN = stringPreferencesKey("localSectionDomain")
    private val KEY_SPREADSHEET_ID = stringPreferencesKey("spreadsheetID")

    val state: StateFlow<SettingsUIState> = dataStore.data
        .map { prefs ->
            val localSectionName = prefs[KEY_LOCAL_SECTION_NAME]
            val localSectionCode = prefs[KEY_LOCAL_SECTION_CODE]
            val localSectionDomain = prefs[KEY_LOCAL_SECTION_DOMAIN]
            val spreadsheetID = prefs[KEY_SPREADSHEET_ID]

            if (localSectionName.isNullOrEmpty() && localSectionCode.isNullOrEmpty() && localSectionDomain.isNullOrEmpty() && spreadsheetID.isNullOrEmpty()) {
                SettingsUIState.Unconfigured
            } else {
                SettingsUIState.Success(
                    Settings(
                        localSectionName = prefs[KEY_LOCAL_SECTION_NAME],
                        localSectionCode = prefs[KEY_LOCAL_SECTION_CODE],
                        localSectionDomain = prefs[KEY_LOCAL_SECTION_DOMAIN],
                        spreadsheetID = prefs[KEY_SPREADSHEET_ID],
                    )
                )
            }
        }
        .catch { emit(SettingsUIState.Error(it as Exception?)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUIState.Loading
        )

    val dataFlow: StateFlow<Settings?> = state
        .map { (it as? SettingsUIState.Success)?.result }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun updateSettings(
        localSectionName: String? = null,
        localSectionCode: String? = null,
        localSectionDomain: String? = null,
        spreadsheetID: String? = null
    ) {
        try {
            viewModelScope.launch {
                dataStore.edit { preferences ->
                    localSectionName?.let { preferences[KEY_LOCAL_SECTION_NAME] = it }
                    localSectionCode?.let { preferences[KEY_LOCAL_SECTION_CODE] = it }
                    localSectionDomain?.let { preferences[KEY_LOCAL_SECTION_DOMAIN] = it }
                    spreadsheetID?.let { preferences[KEY_SPREADSHEET_ID] = it }
                }
            }
        } catch (_: Exception) {
        }
    }
}