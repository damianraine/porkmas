package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.update.InstallMessages
import tv.porkmas.core.update.ReleaseVersion

class ReleaseVersionTest {
    @Test
    fun releaseNotesDriveContinuousUpdater() {
        val body = """
            versionName: 1.0.42
            versionCode: 42

            Built from abc.
        """.trimIndent()
        val parsed = ReleaseVersion.parseReleaseNotes(body)
        assertNotNull(parsed)
        assertEquals(42, parsed!!.code)
        assertEquals("1.0.42", parsed.name)
        assertFalse(ReleaseVersion.shouldDownload(42, parsed))
        assertTrue(ReleaseVersion.shouldDownload(7, parsed))
        assertFalse(ReleaseVersion.shouldDownload(43, parsed))
    }

    @Test
    fun installMessagesCoverSignatureMismatch() {
        val msg = InstallMessages.installResult(
            status = 1,
            statusFailureConflict = 5,
            detail = "signatures do not match",
        )
        assertTrue(msg.contains("Uninstall"))
    }
}