package tv.porkmas.app.data

import android.content.Context
import android.content.Intent

object SpotifyLauncher {
    private val PACKAGES = listOf(
        "com.spotify.tv.android",
        "com.spotify.music",
    )

    fun openSpotify(context: Context): Boolean {
        val pm = context.packageManager
        for (pkg in PACKAGES) {
            val launch = pm.getLaunchIntentForPackage(pkg) ?: continue
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            return true
        }
        return false
    }
}