@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.tiltiq.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.enums.InputMode

@Composable
fun SettingsScreen(
    onStartGame: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Game Setup", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
            Text(
                "Configure your match before starting the tilt.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(" Round Duration", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp))
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    listOf(30, 60, 90).forEachIndexed { index, seconds ->
                        SegmentedButton(
                            selected = settings.roundDurationSeconds == seconds,
                            onClick = { viewModel.setRoundDuration(seconds) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                        ) { Text("${seconds}s") }
                    }
                }
            }
        }

        item {
            SettingsCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Target Score", style = MaterialTheme.typography.titleMedium)
                    Text(settings.targetScore.toString(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.targetScore.toFloat(),
                    onValueChange = { viewModel.setTargetScore(it.toInt()) },
                    valueRange = 5f..30f,
                    steps = 24
                )
            }
        }

        item {
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SwipeRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(" Input Mode", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp))
                }
                Text(
                    if (settings.inputMode == InputMode.TILT) {
                        "Tilt the phone to answer."
                    } else {
                        "Swipe on screen to answer — no tilting needed."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    InputMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = settings.inputMode == mode,
                            onClick = { viewModel.setInputMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = InputMode.entries.size)
                        ) { Text(if (mode == InputMode.TILT) "Tilt" else "Swipe") }
                    }
                }
            }
        }

        if (settings.inputMode == InputMode.TILT) {
            item {
                SettingsCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tilt Sensitivity", style = MaterialTheme.typography.titleMedium)
                        Text(settings.tiltSensitivityLabel, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Lower sensitivity reacts to a smaller tilt — useful if answers feel slow to register.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = settings.tiltSensitivityDegrees,
                        onValueChange = { viewModel.setTiltSensitivity(it) },
                        valueRange = 10f..35f
                    )
                }
            }
        }

        item {
            SettingsCard {
                ToggleRow(
                    icon = Icons.Filled.RemoveCircle,
                    iconTint = MaterialTheme.colorScheme.error,
                    title = "Wrong Penalty",
                    subtitle = "-1 point for a wrong answer (tilt down)",
                    checked = settings.wrongPenaltyEnabled,
                    onCheckedChange = viewModel::setWrongPenaltyEnabled
                )
                androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 8.dp))
                ToggleRow(
                    icon = Icons.Filled.VolumeUp,
                    title = "Game Sounds",
                    checked = settings.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled
                )
                androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 8.dp))
                ToggleRow(
                    icon = Icons.Filled.Vibration,
                    title = "Haptic Feedback",
                    checked = settings.hapticEnabled,
                    onCheckedChange = viewModel::setHapticEnabled
                )
            }
        }

        item {
            Button(
                onClick = onStartGame,
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Text(" Start Game", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun ToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconTint)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
