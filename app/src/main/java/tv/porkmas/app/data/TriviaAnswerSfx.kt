package tv.porkmas.app.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import tv.porkmas.app.R

/** Short trivia feedback SFX that do not request audio focus (Spotify keeps playing). */
class TriviaAnswerSfx(context: Context) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val oinkId: Int = pool.load(context, R.raw.oink, 1)
    private val squealId: Int = pool.load(context, R.raw.squeal, 1)

    fun playCorrect(volume: Float = 1f) {
        val v = volume.coerceIn(0f, 1f)
        pool.play(oinkId, v, v, 1, 0, 1f)
    }

    fun playIncorrect(volume: Float = 1f) {
        val v = volume.coerceIn(0f, 1f)
        pool.play(squealId, v, v, 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }
}