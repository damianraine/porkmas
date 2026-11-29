package tv.porkmas.app.data

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent

/**
 * Forwards standard media keys to the system (typically the foreground Spotify media session on Fire TV).
 * No Spotify developer account required.
 */
class SpotifyMediaKeys(private val context: Context) {
    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun play() = dispatch(KeyEvent.KEYCODE_MEDIA_PLAY)

    fun pause() = dispatch(KeyEvent.KEYCODE_MEDIA_PAUSE)

    private fun dispatch(keyCode: Int) {
        val eventTime = SystemClock.uptimeMillis()
        audioManager.dispatchMediaKeyEvent(
            KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0),
        )
        audioManager.dispatchMediaKeyEvent(
            KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0),
        )
    }
}