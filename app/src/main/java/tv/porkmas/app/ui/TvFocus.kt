package tv.porkmas.app.ui

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

/** Fire TV / Android TV remotes: OK is often DPAD_CENTER, ENTER, BUTTON_A, or BUTTON_SELECT. */
private fun isTvActivateKey(event: androidx.compose.ui.input.key.KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyUp) return false
    when (event.key) {
        Key.DirectionCenter,
        Key.Enter,
        Key.NumPadEnter,
        Key.Spacebar,
        -> return true
        else -> Unit
    }
    return when (event.nativeKeyEvent.keyCode) {
        AndroidKeyEvent.KEYCODE_DPAD_CENTER,
        AndroidKeyEvent.KEYCODE_ENTER,
        AndroidKeyEvent.KEYCODE_NUMPAD_ENTER,
        AndroidKeyEvent.KEYCODE_BUTTON_A,
        AndroidKeyEvent.KEYCODE_BUTTON_SELECT,
        AndroidKeyEvent.KEYCODE_SPACE,
        -> true
        else -> false
    }
}

fun Modifier.tvRemoteActivate(onClick: () -> Unit): Modifier = onKeyEvent { event ->
    if (isTvActivateKey(event)) {
        onClick()
        true
    } else {
        false
    }
}

/**
 * TV-friendly click target: [clickable] (which owns focus) plus explicit select-key handling.
 * Stacking bare [androidx.compose.foundation.focusable] before [clickable] breaks many TVs.
 */
fun Modifier.tvClickable(
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource = MutableInteractionSource(),
): Modifier = this
    .tvRemoteActivate(onClick)
    .clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
    )

@Composable
fun RequestInitialFocus(requester: FocusRequester, enabled: Boolean = true, delayMs: Long = 80L) {
    LaunchedEffect(requester, enabled) {
        if (enabled) {
            kotlinx.coroutines.delay(delayMs)
            runCatching { requester.requestFocus() }
        }
    }
}

fun Modifier.restorableFocus(requester: FocusRequester) = focusRequester(requester)

fun Modifier.skipIfDisabled(enabled: Boolean) = focusProperties { canFocus = enabled }