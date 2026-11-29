package tv.porkmas.app.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import tv.porkmas.app.R

class OinkSfx(context: Context) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val oinkId: Int = pool.load(context, R.raw.oink, 1)

    fun playOink(volume: Float = 1f) {
        pool.play(oinkId, volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f), 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }
}