package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tv.porkmas.core.music.LrcParser

class LrcParserTest {
    @Test
    fun parsesTimestamps() {
        val lines = LrcParser.parse(
            """
            [00:01.00]First oink
            [00:03.50]Second snort
            """.trimIndent(),
        )
        assertEquals(2, lines.size)
        assertEquals(1000, lines[0].timeMs)
        assertEquals(3500, lines[1].timeMs)
        assertEquals(0, LrcParser.activeLineIndex(lines, 2000))
        assertEquals(1, LrcParser.activeLineIndex(lines, 4000))
    }
}