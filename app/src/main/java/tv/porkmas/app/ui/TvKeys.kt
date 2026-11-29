package tv.porkmas.app.ui

import android.view.KeyEvent

/** Native key codes that Fire TV / Android TV remotes use for OK / Select. */
object TvKeys {
    val activateKeyCodes: Set<Int> = setOf(
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A,
        KeyEvent.KEYCODE_BUTTON_SELECT,
        KeyEvent.KEYCODE_SPACE,
    )

    fun isActivateNativeKey(keyCode: Int, action: Int): Boolean {
        if (action != KeyEvent.ACTION_UP) return false
        return keyCode in activateKeyCodes
    }
}