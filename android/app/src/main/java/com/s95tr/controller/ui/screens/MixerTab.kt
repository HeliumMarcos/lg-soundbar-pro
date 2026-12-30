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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
fun MixerTab(
    state: SoundbarState,
    onSpeakerLevelChange: (key: String, db: Int, minDb: Int) -> Unit,
    onToneChange: (key: String, db: Int) -> Unit,
    onResetAll: () -> Unit
) {
    val lv = state.speakerLevels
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
                Column {
                    Text(
                        "Mixer 9.1.5 Canais",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        "Ajuste direto em tempo real (~40 ms)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                FilledTonalButton(onClick = onResetAll) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Text(" Zerar 0 dB")
                }
            }
        }

        // 7 Canais de Alto-falante da S95TR
        item {
            DbSliderCard("Subwoofer", lv.subwoofer, -15, 6) {
                onSpeakerLevelChange("i_woofer_level", it, -15)
            }
        }
        item {
            DbSliderCard("Alto-falante central", lv.center, -6, 6) {
                onSpeakerLevelChange("i_center_level", it, -6)
            }
        }
        item {
            DbSliderCard("Alto-falante superior (Atmos)", lv.frontTop, -6, 6) {
                onSpeakerLevelChange("i_top_level", it, -6)
            }
        }
        item {
            DbSliderCard("Alto-falante lateral", lv.frontSide, -6, 6) {
                onSpeakerLevelChange("i_side_level", it, -6)
            }
        }
        item {
            DbSliderCard("Alto-falante traseiro", lv.rear, -6, 6) {
                onSpeakerLevelChange("i_rear_level", it, -6)
            }
        }
        item {
            DbSliderCard("Superior traseiro (Atmos)", lv.rearTop, -6, 6) {
                onSpeakerLevelChange("i_rear_top_level", it, -6)
            }
        }
        item {
            DbSliderCard("Lateral traseiro", lv.rearSide, -6, 6) {
                onSpeakerLevelChange("i_rear_side_level", it, -6)
            }
        }

        // EQ de 3 Bandas (Configurações de Tom)
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                "Configurações de Tom (EQ Geral)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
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
private fun DbSliderCard(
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
