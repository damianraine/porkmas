package tv.porkmas.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import tv.porkmas.app.data.AppUpdate
import tv.porkmas.core.update.ReleaseVersion
import tv.porkmas.app.BuildConfig

class UpdateViewModel(app: Application) : AndroidViewModel(app) {
    private val client = OkHttpClient()
    private val updater = AppUpdate(app, client)

    var updatePrompt: ReleaseVersion.Parsed? by mutableStateOf(null)
        private set
    var updateStatus: String? by mutableStateOf(null)
        private set
    var updating by mutableStateOf(false)
        private set
    var dismissedPrompt by mutableStateOf(false)
        private set

    val installedLabel: String get() = updater.installedLabel()

    fun checkOnLaunch() {
        if (dismissedPrompt) return
        viewModelScope.launch {
            val remote = updater.remoteVersion() ?: return@launch
            if (ReleaseVersion.shouldDownload(BuildConfig.VERSION_CODE, remote)) {
                updatePrompt = remote
            }
        }
    }

    fun dismissPrompt() {
        dismissedPrompt = true
        updatePrompt = null
    }

    fun runUpdate() {
        if (updating) return
        updating = true
        updateStatus = "Checking the sty…"
        viewModelScope.launch {
            try {
                updater.installLatest { updateStatus = it }
            } finally {
                updating = false
            }
        }
    }
}