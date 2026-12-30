package com.s95tr.controller.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.model.SpeakerChannel
import com.s95tr.controller.ui.components.SpeakerMapCard
import com.s95tr.controller.ui.theme.AccentIndigo
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.BgDark
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundSettingsTab(
    state: SoundbarState,
    onSpeakerLevelChange: (key: String, db: Int, minDb: Int) -> Unit,
    onResetSpeakers: () -> Unit,
    onToneChange: (key: String, db: Int) -> Unit,
    onResetTone: () -> Unit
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
                        "Configurações de tom",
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
            ToneSettingsSection(
                state = state,
                onToneChange = onToneChange,
                onResetTone = onResetTone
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
    var activeChannel by remember { mutableStateOf<SpeakerChannel?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SpeakerMapCard(
                activeChannel = activeChannel,
                activeDb = activeChannel?.let { lv.valueFor(it) },
                supportedChannels = channels,
                onChannelSelected = { ch ->
                    activeChannel = ch
                    val idx = channels.indexOf(ch)
                    if (idx >= 0) {
                        scope.launch {
                            listState.animateScrollToItem(idx + 2)
                        }
                    }
                }
            )
        }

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
                maxDb = channel.maxDb,
                highlighted = channel == activeChannel,
                onInteract = { activeChannel = channel }
            ) { db ->
                activeChannel = channel
                onSpeakerLevelChange(channel.key, db, channel.minDb)
            }
        }
    }
}

@Composable
private fun ToneSettingsSection(
    state: SoundbarState,
    onToneChange: (key: String, db: Int) -> Unit,
    onResetTone: () -> Unit
) {
    val tone = state.tone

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
                        text = "Configurações de tom",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "O valor da configuração é aplicado ao efeito sonoro geral.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                FilledTonalButton(
                    onClick = onResetTone,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Zerar EQ", maxLines = 1, softWrap = false)
                }
            }
        }

        item {
            DbSliderCard("Agudos (Treble)", tone.treble, -6, 6) {
                onToneChange("i_treble", it)
            }
        }
        item {
            DbSliderCard("Médio (Mid)", tone.mid, -6, 6) {
                onToneChange("i_middle", it)
            }
        }
        item {
            DbSliderCard("Grave (Bass)", tone.bass, -6, 6) {
                onToneChange("i_bass", it)
            }
        }
    }
}

@Composable
fun DbSliderCard(
    label: String,
    valueDb: Int,
    minDb: Int,
    maxDb: Int,
    highlighted: Boolean = false,
    onInteract: () -> Unit = {},
    onValueChange: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) AccentIndigo.copy(alpha = 0.22f) else SurfaceCard
        ),
        border = if (highlighted) BorderStroke(1.5.dp, AccentPeriwinkle) else null,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { onInteract() }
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
