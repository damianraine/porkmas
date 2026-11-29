package tv.porkmas.core.music

enum class MusicSource(val label: String, val storageKey: String) {
    SPOTIFY("Spotify", "spotify"),
    PORKMAS("Porkmas songs", "porkmas"),
    ;

    companion object {
        fun fromStorageKey(key: String?): MusicSource =
            entries.find { it.storageKey == key } ?: SPOTIFY
    }
}