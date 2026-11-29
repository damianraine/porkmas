package tv.porkmas.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("porkmas_settings")

class SettingsStore(private val context: Context) {
    private val volumeKey = floatPreferencesKey("music_volume")
    private val muteKey = booleanPreferencesKey("music_muted")

    val musicVolume: Flow<Float> = context.dataStore.data.map { it[volumeKey] ?: 0.75f }
    val musicMuted: Flow<Boolean> = context.dataStore.data.map { it[muteKey] ?: false }

    suspend fun setVolume(value: Float) {
        context.dataStore.edit { it[volumeKey] = value.coerceIn(0f, 1f) }
    }

    suspend fun setMuted(muted: Boolean) {
        context.dataStore.edit { it[muteKey] = muted }
    }
}