package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tv.porkmas.core.music.MusicSource

class MusicSourceTest {
    @Test
    fun defaultWhenMissingIsSpotify() {
        assertEquals(MusicSource.SPOTIFY, MusicSource.fromStorageKey(null))
    }
}