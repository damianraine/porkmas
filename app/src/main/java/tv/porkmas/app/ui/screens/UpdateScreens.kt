package tv.porkmas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.porkmas.app.ui.PorkButton
import tv.porkmas.app.ui.PorkGold
import tv.porkmas.app.ui.PorkPink
import tv.porkmas.core.update.ReleaseVersion

@Composable
fun UpdatePromptOverlay(
    remote: ReleaseVersion.Parsed,
    status: String?,
    updating: Boolean,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B0F12).copy(alpha = 0.92f))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("🐷 Fresh crackling available!", color = PorkGold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "Porkmas ${remote.name} is ready (build ${remote.code}).",
            color = Color.White,
            fontSize = 20.sp,
        )
        Text(
            "Download from GitHub and install over your current app — same signing key, no reinstall drama.",
            color = PorkPink,
            fontSize = 18.sp,
        )
        if (!status.isNullOrBlank()) {
            Text(status, color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PorkButton(if (updating) "Updating…" else "Update now", selected = true) { if (!updating) onUpdate() }
            PorkButton("Not now") { onLater() }
        }
    }
}