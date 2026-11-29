package tv.porkmas.app.ui

import android.view.KeyEvent
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TvKeysTest {
    @Test
    fun fireTvSelectKeyCodesActivateOnKeyUp() {
        val codes = listOf(
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_BUTTON_A,
            KeyEvent.KEYCODE_BUTTON_SELECT,
        )
        for (code in codes) {
            assertTrue(TvKeys.isActivateNativeKey(code, KeyEvent.ACTION_UP), "code $code")
            assertFalse(TvKeys.isActivateNativeKey(code, KeyEvent.ACTION_DOWN))
        }
    }
}