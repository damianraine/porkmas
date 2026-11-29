package tv.porkmas.app.data

import android.content.Context

/** Spotify-only music control via system media keys (no in-app playback). */
class SpotifyBridge(context: Context) {
    private val keys = SpotifyMediaKeys(context)

    fun play() = keys.play()

    fun pause() = keys.pause()
}