package tv.porkmas.app.data

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
class MusicController(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    val songs: List<PlaylistSong> by lazy {
        val text = context.assets.open("playlist.json").bufferedReader().readText()
        json.decodeFromString(ListSerializer(PlaylistSong.serializer()), text)
    }

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ALL
        shuffleModeEnabled = false
        volume = 0.75f
    }

    private val _nowPlaying = MutableStateFlow(songs.firstOrNull()?.title.orEmpty())
    val nowPlaying: StateFlow<String> = _nowPlaying

    private val _trackIndex = MutableStateFlow(0)
    val trackIndex: StateFlow<Int> = _trackIndex

    init {
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = player.currentMediaItemIndex.coerceAtLeast(0)
                _trackIndex.value = idx
                _nowPlaying.value = songs.getOrNull(idx)?.title.orEmpty()
            }
        })
        if (songs.isNotEmpty()) {
            songs.forEach { song ->
                player.addMediaItem(
                    MediaItem.fromUri("asset:///music/${song.filename}"),
                )
            }
            player.prepare()
            player.playWhenReady = true
        }
    }

    fun setVolume(volume: Float, muted: Boolean) {
        player.volume = if (muted) 0f else volume.coerceIn(0f, 1f)
    }

    fun skipNext() {
        if (player.mediaItemCount > 0) player.seekToNextMediaItem()
    }

    fun player(): ExoPlayer = player

    fun release() = player.release()
}