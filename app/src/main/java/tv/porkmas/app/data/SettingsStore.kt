package tv.porkmas.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore

private val Context.dataStore by preferencesDataStore("porkmas_settings")

class SettingsStore(private val context: Context) {
    // Reserved for future non-music settings.
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}