package com.example.commanderachievements.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import okhttp3.internal.http2.flowcontrol.WindowCounter

@Composable
internal fun SettingsDialog(
    showPoisonCounters: Boolean,
    onShowPoisonCountersChange: (Boolean) -> Unit,
    showExperienceCounters: Boolean,
    onShowExperienceCountersChange: (Boolean) -> Unit,
    showManaTracker: Boolean,
    onShowManaTrackerChange: (Boolean) -> Unit,
    onShowLifeCounter: (Boolean) -> Unit,
    showLifeCounter: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFB3E5FC),
        title = { Text("Settings", fontWeight = FontWeight.Bold, color = Color.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsToggle("Show poison counters", showPoisonCounters, onShowPoisonCountersChange)
                SettingsToggle(
                    "Show experience counters",
                    showExperienceCounters,
                    onShowExperienceCountersChange
                )
                SettingsToggle("Show mana tracker", showManaTracker, onShowManaTrackerChange)
                SettingsToggle(
                    "Show life counter",
                    showLifeCounter,
                    onShowLifeCounter
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.Black)
            }
        }
    )
}

@Composable
private fun SettingsToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), color = Color.Black)
        Switch(checked = checked, onCheckedChange = null)
    }
}
