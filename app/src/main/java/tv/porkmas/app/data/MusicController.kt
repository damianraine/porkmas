package tv.porkmas.app.data

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import tv.porkmas.core.music.LrcLine
import tv.porkmas.core.music.LrcParser
import tv.porkmas.core.music.MusicSource

class MusicController(context: Context) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }
    private val assets = appContext.assets
    private val spotifyKeys = SpotifyMediaKeys(appContext)

    val manifest: SongsManifest by lazy {
        val text = assets.open("songs.json").bufferedReader().readText()
        json.decodeFromString(SongsManifest.serializer(), text)
    }

    val songs: List<SongEntry> get() = manifest.songs

    private val player: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        repeatMode = Player.REPEAT_MODE_ALL
        shuffleModeEnabled = true
        volume = 0.75f
    }

    private var mediaSession: MediaSession? = null

    private val _musicSource = MutableStateFlow(MusicSource.SPOTIFY)
    val musicSource: StateFlow<MusicSource> = _musicSource

    private val _nowPlaying = MutableStateFlow("")
    val nowPlaying: StateFlow<String> = _nowPlaying

    private val _trackIndex = MutableStateFlow(0)
    val trackIndex: StateFlow<Int> = _trackIndex

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs

    private val _lyrics = MutableStateFlow<List<LrcLine>>(emptyList())
    val lyrics: StateFlow<List<LrcLine>> = _lyrics

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            if (_musicSource.value == MusicSource.PORKMAS) {
                _positionMs.value = player.currentPosition
            }
            handler.postDelayed(this, 120)
        }
    }

    private var playerPrepared = false

    init {
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncFromPlayer()
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                syncFromPlayer()
            }
        })
        ensurePlayerPlaylist()
        handler.post(tick)
        applyMusicSource(MusicSource.SPOTIFY)
    }

    private fun ensurePlayerPlaylist() {
        if (playerPrepared || songs.isEmpty()) return
        songs.forEach { song ->
            player.addMediaItem(
                MediaItem.Builder()
                    .setUri("asset:///music/${song.filename}")
                    .setMediaId(song.id)
                    .build(),
            )
        }
        player.prepare()
        player.shuffleModeEnabled = true
        playerPrepared = true
    }

    fun isPorkmasSource(): Boolean = _musicSource.value == MusicSource.PORKMAS

    fun applyMusicSource(source: MusicSource) {
        _musicSource.value = source
        when (source) {
            MusicSource.PORKMAS -> {
                ensurePlayerPlaylist()
                attachMediaSession()
                if (!exclusivePlayback) {
                    player.playWhenReady = true
                    player.play()
                }
                syncFromPlayer()
            }
            MusicSource.SPOTIFY -> {
                player.pause()
                player.playWhenReady = false
                detachMediaSession()
                _nowPlaying.value = "Spotify"
                _lyrics.value = emptyList()
                _positionMs.value = 0L
            }
        }
    }

    private fun attachMediaSession() {
        if (mediaSession == null) {
            mediaSession = MediaSession.Builder(appContext, player).build()
        }
    }

    private fun detachMediaSession() {
        mediaSession?.release()
        mediaSession = null
    }

    private fun syncFromPlayer() {
        if (_musicSource.value != MusicSource.PORKMAS) return
        val id = player.currentMediaItem?.mediaId
        val song = songs.find { it.id == id } ?: songs.getOrNull(player.currentMediaItemIndex)
        _trackIndex.value = songs.indexOfFirst { it.id == song?.id }.coerceAtLeast(0)
        _nowPlaying.value = song?.title.orEmpty()
        _lyrics.value = song?.let { loadLrc(it) }.orEmpty()
        if (!player.isPlaying && player.playbackState == Player.STATE_IDLE) {
            _positionMs.value = 0L
        }
    }

    private fun loadLrc(song: SongEntry): List<LrcLine> {
        val path = song.lrcAssetPath()
        if (path.isBlank()) return emptyList()
        return try {
            val text = assets.open("lyrics/$path").bufferedReader().readText()
            LrcParser.parse(text)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun setVolume(volume: Float, muted: Boolean) {
        if (_musicSource.value == MusicSource.PORKMAS) {
            player.volume = if (muted) 0f else volume.coerceIn(0f, 1f)
        }
    }

    fun skipNext() {
        if (_musicSource.value == MusicSource.PORKMAS && player.mediaItemCount > 0) {
            player.seekToNextMediaItem()
        }
    }

    private var exclusivePlayback = false
    private var savedBackgroundPlayWhenReady = false

    fun acquireExclusivePlayback(): MusicPlaybackLease {
        if (!exclusivePlayback) {
            exclusivePlayback = true
            savedBackgroundPlayWhenReady = player.playWhenReady
            player.playWhenReady = false
            player.pause()
        }
        return MusicPlaybackLease(this)
    }

    internal fun endExclusivePlayback() {
        if (!exclusivePlayback) return
        exclusivePlayback = false
        if (_musicSource.value == MusicSource.PORKMAS) {
            player.playWhenReady = savedBackgroundPlayWhenReady
            if (savedBackgroundPlayWhenReady) player.play()
        }
    }

    fun gamePlay() {
        when (_musicSource.value) {
            MusicSource.PORKMAS -> {
                player.playWhenReady = true
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekToDefaultPosition()
                }
                player.play()
            }
            MusicSource.SPOTIFY -> spotifyKeys.play()
        }
    }

    fun gamePause() {
        when (_musicSource.value) {
            MusicSource.PORKMAS -> player.pause()
            MusicSource.SPOTIFY -> spotifyKeys.pause()
        }
    }

    fun isExclusivePlayback(): Boolean = exclusivePlayback

    fun currentSong(): SongEntry? {
        val id = player.currentMediaItem?.mediaId
        return songs.find { it.id == id } ?: songs.getOrNull(_trackIndex.value)
    }

    fun release() {
        handler.removeCallbacks(tick)
        detachMediaSession()
        player.release()
    }
}