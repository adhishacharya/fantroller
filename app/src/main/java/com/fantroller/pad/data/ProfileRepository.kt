package com.fantroller.pad.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fantroller_settings")

/**
 * Controller configuration and preferences repository powered by DataStore.
 */
class ProfileRepository(private val context: Context) {

    companion object {
        val KEY_DEADZONE = floatPreferencesKey("joystick_deadzone")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEY_CONTROLLER_THEME = stringPreferencesKey("controller_theme")
        val KEY_VIRTUAL_LAYOUT = stringPreferencesKey("virtual_layout")
    }

    val joystickDeadzone: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEADZONE] ?: 0.10f
    }

    val hapticsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_HAPTICS_ENABLED] ?: true
    }

    val controllerTheme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_CONTROLLER_THEME] ?: "Cyberpunk"
    }

    val virtualLayout: Flow<ControllerLayout> = context.dataStore.data.map { preferences ->
        ControllerLayout.fromId(preferences[KEY_VIRTUAL_LAYOUT] ?: ControllerLayout.XBOX.id)
    }

    suspend fun setJoystickDeadzone(deadzone: Float) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DEADZONE] = deadzone
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setControllerTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CONTROLLER_THEME] = theme
        }
    }

    suspend fun setVirtualLayout(layout: ControllerLayout) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VIRTUAL_LAYOUT] = layout.id
        }
    }
}
