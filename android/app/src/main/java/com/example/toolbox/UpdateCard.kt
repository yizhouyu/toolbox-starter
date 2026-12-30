package com.example.toolbox

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.toolbox.core.Type

/** "Version x is out" with an Update button. Shows nothing when there is no newer version. */
@Composable
fun UpdateCard(updater: Updater) {
    val u = updater.available ?: return
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().border(1.dp, colors.outlineVariant, RoundedCornerShape(20.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.update_available, u.versionName), fontSize = Type.body, fontWeight = FontWeight.SemiBold)
                if (u.notes.isNotBlank()) Text(u.notes, fontSize = Type.cap, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
            }
            if (updater.progress == null) {
                // Android asks once whether this app may install apps; until then the button opens that switch
                val allowed = updater.mayInstall
                Button(onClick = { if (allowed) updater.install() else updater.openInstallPermission(context) }) {
                    Text(stringResource(if (allowed) R.string.update_now else R.string.update_allow))
                }
            }
        }
        updater.progress?.let {
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth())
        }
        if (!updater.mayInstall) Text(stringResource(R.string.update_allow_why), fontSize = Type.cap, color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp))
        if (updater.message.isNotBlank()) Text(updater.message, fontSize = Type.cap, color = if (updater.failed) colors.error else colors.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
}
