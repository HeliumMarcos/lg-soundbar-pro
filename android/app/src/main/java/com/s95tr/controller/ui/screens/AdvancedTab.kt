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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun AdvancedTab(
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
            Text(
                "Saída de Som",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        item {
            ToggleCard(
                title = "Dynamic Range Control (DRC)",
                subtitle = "Funciona com áudio Dolby Digital, reduzindo sons altos e amplificando os baixos.",
                checked = out.drc,
                onCheckedChange = onDrcChange
            )
        }

        item {
            ToggleCard(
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
            ToggleCard(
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
            ToggleCard(
                title = "Configuração do som surround",
                subtitle = "Emite o som por todos os alto-falantes conectados.",
                checked = out.surroundSound,
                onCheckedChange = onSurroundChange
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                "Outros Ajustes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        item {
            ToggleCard(
                title = "Auto Power",
                subtitle = "Liga/desliga a soundbar automaticamente com a TV ou fonte de áudio.",
                checked = out.autoPower,
                onCheckedChange = onAutoPowerChange
            )
        }
    }
}

@Composable
private fun ToggleCard(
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
