package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.BodyCopy
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkInk
import tv.porkmas.app.ui.PorkPink
import tv.porkmas.app.ui.RequestInitialFocus
import tv.porkmas.core.update.ReleaseVersion

@Composable
fun UpdatePromptOverlay(
    remote: ReleaseVersion.Parsed,
    status: String?,
    updating: Boolean,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    RequestInitialFocus(focus, delayMs = 120L)
    Column(
        Modifier
            .fillMaxSize()
            .background(PorkInk.copy(alpha = 0.72f))
            .padding(48.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1B0F12).copy(alpha = 0.96f))
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("🐷 Fresh crackling available!", color = PorkGold, fontSize = 32.sp, fontWeight = FontWeight.Black)
            BodyCopy("Porkmas ${remote.name} is ready (build ${remote.code}).")
            Text(
                "Download from GitHub and install over your current app — same signing key, no reinstall drama.",
                color = PorkPink,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            BodyCopy("Fire TV: enable Install unknown apps for Porkmas before updating.")
            if (!status.isNullOrBlank()) {
                BodyCopy(status)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PorkButton(
                    label = if (updating) "Updating…" else "Update now",
                    modifier = Modifier.focusRequester(focus),
                    selected = true,
                    enabled = !updating,
                    onClick = { if (!updating) onUpdate() },
                )
                PorkButton("Not now", enabled = !updating) { onLater() }
            }
        }
    }
}