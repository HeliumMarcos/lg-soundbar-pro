package com.s95tr.controller.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.BgDark
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundSettingsTab(
    state: SoundbarState,
    onSpeakerLevelChange: (key: String, db: Int, minDb: Int) -> Unit,
    onResetSpeakers: () -> Unit,
    onDrcChange: (Boolean) -> Unit,
    onNeuralXChange: (Boolean) -> Unit,
    onDialogControlChange: (Int) -> Unit,
    onAutoVolumeChange: (Boolean) -> Unit,
    onAvSyncChange: (Int) -> Unit,
    onSurroundChange: (Boolean) -> Unit,
    onAutoPowerChange: (Boolean) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = BgDark,
            contentColor = AccentPeriwinkle
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = {
                    Text(
                        "Nível do alto-falante",
                        fontWeight = if (selectedSubTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedSubTab == 0) TextPrimary else TextSecondary
                    )
                }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = {
                    Text(
                        "Saída de som",
                        fontWeight = if (selectedSubTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedSubTab == 1) TextPrimary else TextSecondary
                    )
                }
            )
        }

        if (selectedSubTab == 0) {
            SpeakerLevelsSection(
                state = state,
                onSpeakerLevelChange = onSpeakerLevelChange,
                onResetSpeakers = onResetSpeakers
            )
        } else {
            SoundOutputSection(
                state = state,
                onDrcChange = onDrcChange,
                onNeuralXChange = onNeuralXChange,
                onDialogControlChange = onDialogControlChange,
                onAutoVolumeChange = onAutoVolumeChange,
                onAvSyncChange = onAvSyncChange,
                onSurroundChange = onSurroundChange,
                onAutoPowerChange = onAutoPowerChange
            )
        }
    }
}

@Composable
private fun SpeakerLevelsSection(
    state: SoundbarState,
    onSpeakerLevelChange: (key: String, db: Int, minDb: Int) -> Unit,
    onResetSpeakers: () -> Unit
) {
    val lv = state.speakerLevels
    val channels = state.supportedChannels

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = "Nível do alto-falante",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Ajuste individual dos grupos de alto-falantes",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                FilledTonalButton(
                    onClick = onResetSpeakers,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Zerar 0 dB", maxLines = 1, softWrap = false)
                }
            }
        }

        items(channels, key = { it.key }) { channel ->
            DbSliderCard(
                label = channel.label,
                valueDb = lv.valueFor(channel),
                minDb = channel.minDb,
                maxDb = channel.maxDb
            ) { db ->
                onSpeakerLevelChange(channel.key, db, channel.minDb)
            }
        }
    }
}

@Composable
private fun SoundOutputSection(
    state: SoundbarState,
    onDrcChange: (Boolean) -> Unit,
    onNeuralXChange: (Boolean) -> Unit,
    onDialogControlChange: (Int) -> Unit,
    onAutoVolumeChange: (Boolean) -> Unit,
    onAvSyncChange: (Int) -> Unit,
    onSurroundChange: (Boolean) -> Unit,
    onAutoPowerChange: (Boolean) -> Unit
) {
    val out = state.soundOutput

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SoundToggleCard(
                title = "Dynamic Range Control (DRC)",
                subtitle = "Funciona com áudio Dolby Digital, reduzindo sons altos e amplificando os baixos.",
                checked = out.drc,
                onCheckedChange = onDrcChange
            )
        }

        item {
            SoundToggleCard(
                title = "Neural:X",
                subtitle = "Funciona com áudio DTS, definindo automaticamente o canal ideal.",
                checked = out.neuralX,
                onCheckedChange = onNeuralXChange
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Dialog Control",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (out.dialogControlAvailable) TextPrimary else TextSecondary
                        )
                        Text(
                            "${out.dialogControl}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (out.dialogControlAvailable) AccentPeriwinkle else TextSecondary
                        )
                    }
                    Slider(
                        value = out.dialogControl.toFloat(),
                        onValueChange = { onDialogControlChange(it.roundToInt()) },
                        valueRange = 0f..6f,
                        steps = 5,
                        enabled = out.dialogControlAvailable,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentPeriwinkle,
                            activeTrackColor = AccentPeriwinkle,
                            inactiveTrackColor = SurfaceCardElevated
                        )
                    )
                    Text(
                        text = if (out.dialogControlAvailable) {
                            "Torna as vozes mais nítidas em áudio DTS:X."
                        } else {
                            "Disponível apenas quando o sinal de entrada for DTS:X."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            SoundToggleCard(
                title = "Ativação/Desativação automática do volume",
                subtitle = "Auto Volume — evita sons altos repentinos entre conteúdos.",
                checked = out.autoVolume,
                onCheckedChange = onAutoVolumeChange
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("AV Sync", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Text(
                            "${out.avSyncMs} ms",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AccentPeriwinkle
                        )
                    }
                    Slider(
                        value = out.avSyncMs.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 10f).roundToInt() * 10).coerceIn(0, 300)
                            onAvSyncChange(snapped)
                        },
                        valueRange = 0f..300f,
                        steps = 29,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentPeriwinkle,
                            activeTrackColor = AccentPeriwinkle,
                            inactiveTrackColor = SurfaceCardElevated
                        )
                    )
                    Text(
                        "Atrasa ligeiramente o áudio para sincronizar com o vídeo (0 a 300 ms).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            SoundToggleCard(
                title = "Configuração do som surround",
                subtitle = "Emite o som por todos os alto-falantes conectados.",
                checked = out.surroundSound,
                onCheckedChange = onSurroundChange
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            SoundToggleCard(
                title = "Auto Power",
                subtitle = "Liga/desliga a soundbar automaticamente com a TV ou fonte de áudio.",
                checked = out.autoPower,
                onCheckedChange = onAutoPowerChange
            )
        }
    }
}

@Composable
fun DbSliderCard(
    label: String,
    valueDb: Int,
    minDb: Int,
    maxDb: Int,
    onValueChange: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text(
                    text = if (valueDb > 0) "+$valueDb dB" else "$valueDb dB",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AccentPeriwinkle
                )
            }
            Slider(
                value = valueDb.toFloat(),
                onValueChange = { onValueChange(it.roundToInt()) },
                valueRange = minDb.toFloat()..maxDb.toFloat(),
                steps = (maxDb - minDb) - 1,
                colors = SliderDefaults.colors(
                    thumbColor = AccentPeriwinkle,
                    activeTrackColor = AccentPeriwinkle,
                    inactiveTrackColor = SurfaceCardElevated
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("$minDb", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("0 dB", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("+$maxDb", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun SoundToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
