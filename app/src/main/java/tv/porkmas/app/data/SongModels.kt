package tv.porkmas.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SongsManifest(
    val album: String = "Porkmas",
    val artist: String = "",
    val format: String = "",
    val version: Int = 1,
    val songs: List<SongEntry> = emptyList(),
)

@Serializable
data class SongEntry(
    val id: String,
    val title: String,
    val filename: String,
    val duration_sec: Double = 0.0,
    val parody_of: String = "",
    val bpm: Int = 120,
    val lead_voice: String = "",
    val harmony_voice: String = "",
    val lyrics_txt: String = "",
    val lyrics_lrc: String = "",
    val stems: JsonElement? = null,
) {
    val durationMs: Long get() = (duration_sec * 1000).toLong()

    /** Asset path under `assets/lyrics/`. */
    fun lrcAssetPath(): String = lyrics_lrc.removePrefix("lyrics/").trimStart('/')
}