package com.s95tr.controller.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s95tr.controller.model.InputSource
import com.s95tr.controller.model.SoundEffect
import com.s95tr.controller.model.SoundPreset
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.ui.theme.AccentIndigo
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.StatusGreen
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlTab(
    state: SoundbarState,
    presets: List<SoundPreset>,
    activePresetId: String?,
    onPowerToggle: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onVolumeStep: (Int) -> Unit,
    onMuteToggle: () -> Unit,
    onInputSelected: (InputSource) -> Unit,
    onSoundEffectSelected: (SoundEffect) -> Unit,
    onNightModeToggle: (Boolean) -> Unit,
    onPresetApply: (SoundPreset) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onDeleteCustomPreset: (String) -> Unit
) {
    var showSoundEffectsSheet by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var showStreamDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Cabeçalho: Efeito Sonoro + Codec + Botão Power
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSoundEffectsSheet = true }
                                .padding(4.dp)
                        ) {
                            Text(
                                text = "Efeito sonoro",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = state.soundEffect.label,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Rounded.ExpandMore,
                                    contentDescription = "Escolher efeito sonoro",
                                    tint = AccentPeriwinkle
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val stream = state.audioStream
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showStreamDialog = true }
                            ) {
                                Surface(
                                    color = if (stream.isSpatial3D) {
                                        AccentIndigo.copy(alpha = 0.45f)
                                    } else {
                                        AccentIndigo.copy(alpha = 0.25f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${stream.codecLabel} • ${stream.detailLabel}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AccentPeriwinkle
                                    )
                                }
                                Surface(
                                    color = SurfaceCardElevated,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = stream.channelHint,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        FilledTonalIconButton(
                            onClick = onPowerToggle,
                            modifier = Modifier.size(56.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (state.isPoweredOn) AccentPeriwinkle else SurfaceCardElevated,
                                contentColor = if (state.isPoweredOn) Color(0xFF0B0C10) else TextSecondary
                            )
                        ) {
                            Icon(
                                Icons.Rounded.PowerSettingsNew,
                                contentDescription = "Ligar/Desligar",
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    val subOk = state.wooferConnected ?: state.isPoweredOn
                    val rearOk = if (state.rearLeftConnected != null || state.rearRightConnected != null) {
                        (state.rearLeftConnected == true) && (state.rearRightConnected == true)
                    } else state.isPoweredOn
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SpeakerBadge("Subwoofer", connected = subOk)
                        if (state.supportedChannels.any { it.key.contains("rear") }) {
                            SpeakerBadge("Alto-falante traseiro", connected = rearOk)
                        }
                    }
                }
            }
        }

        // 2. Volume Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { onVolumeStep(-1) },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = SurfaceCardElevated
                            )
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Diminuir volume")
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Volume", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = if (state.isMuted) "MUDO" else state.volume.toString(),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isMuted) TextSecondary else TextPrimary
                            )
                        }

                        FilledTonalIconButton(
                            onClick = { onVolumeStep(1) },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = SurfaceCardElevated
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Aumentar volume")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = onMuteToggle) {
                            Icon(
                                imageVector = if (state.isMuted) Icons.AutoMirrored.Rounded.VolumeOff
                                else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Mudo",
                                tint = if (state.isMuted) TextSecondary else AccentPeriwinkle
                            )
                        }
                        Slider(
                            value = state.volume.toFloat(),
                            onValueChange = { onVolumeChange(it.roundToInt()) },
                            valueRange = state.volumeMin.toFloat()..state.volumeMax.toFloat(),
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = AccentPeriwinkle,
                                activeTrackColor = AccentPeriwinkle,
                                inactiveTrackColor = SurfaceCardElevated
                            )
                        )
                    }
                }
            }
        }

        // 3. Funções / Entradas (Botões circulares estilo audiophile inspirados no LG ThinQ)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Input,
                                contentDescription = null,
                                tint = AccentPeriwinkle,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Funções",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            color = SurfaceCardElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = state.inputSource.label,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentPeriwinkle,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    val inputs = state.supportedInputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top
                    ) {
                        inputs.forEach { source ->
                            FunctionCircleButton(
                                source = source,
                                selected = state.inputSource == source,
                                onClick = { onInputSelected(source) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 4. Presets de 1 Toque (Macros Exclusivas + Personalizados)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Presets Rápidos (1 Toque)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = { showSavePresetDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Salvar atual", style = MaterialTheme.typography.labelMedium)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(presets, key = { it.id }) { preset ->
                        val selected = preset.id == activePresetId
                        Card(
                            onClick = { onPresetApply(preset) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) AccentIndigo.copy(alpha = 0.35f) else SurfaceCard
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) AccentPeriwinkle else SurfaceCardElevated
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.width(184.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (preset.isCustom) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Excluir preset",
                                            tint = TextSecondary,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { onDeleteCustomPreset(preset.id) }
                                        )
                                    } else if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = AccentPeriwinkle,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Modo Noturno
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Modo noturno",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                "Reduz a intensidade dos graves durante a madrugada.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = state.nightMode,
                        onCheckedChange = onNightModeToggle
                    )
                }
            }
        }

        // 6. Room Calibration (Status ao vivo)
        item {
            val calibLabel = when (state.calibrationStatus) {
                3 -> "Calibrada"
                1, 2 -> "Em andamento"
                else -> "Não calibrada"
            }
            Card(
                onClick = { showCalibrationDialog = true },
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = AccentPeriwinkle,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Room Calibration",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                "Otimiza o som para se adequar ao espaço.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        color = if (state.calibrationStatus == 3) StatusGreen.copy(alpha = 0.18f) else SurfaceCardElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = calibLabel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.calibrationStatus == 3) StatusGreen else TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showSavePresetDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Salvar Preset Personalizado", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Salva o Efeito Sonoro, Modo Noturno, DRC, Surround, todos os canais e o EQ atuais.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = presetName,
                        onValueChange = { presetName = it },
                        label = { Text("Nome do preset") },
                        placeholder = { Text("Ex.: Meu Cinema") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomPreset(presetName)
                        showSavePresetDialog = false
                    },
                    enabled = presetName.isNotBlank()
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showStreamDialog) {
        val stream = state.audioStream
        AlertDialog(
            onDismissRequest = { showStreamDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Stream de Áudio Recebido", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Codec: ${stream.codecLabel} (${stream.detailLabel})", color = AccentPeriwinkle, fontWeight = FontWeight.SemiBold)
                    Text("Canais / Camada: ${stream.channelHint}", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    Text("String bruta (s_audio_source): \"${stream.rawSource}\"", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    Text("Stream type (PLAY_INFO): ${stream.streamType}", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    if (state.wifiSsid.isNotBlank()) {
                        Text("Wi-Fi: ${state.wifiSsid} (sinal ${state.wifiRssi}/5)", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStreamDialog = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            containerColor = SurfaceCard,
            title = { Text("AI Room Calibration", color = TextPrimary) },
            text = {
                Text(
                    "Status reportado pela soundbar: ${
                        when (state.calibrationStatus) {
                            3 -> "Calibrada e ativa (código 3)."
                            1, 2 -> "Calibração em andamento (código ${state.calibrationStatus})."
                            else -> "Não calibrada (código ${state.calibrationStatus})."
                        }
                    }\n\nO disparo remoto do teste acústico via porta 9741 será habilitado assim que capturarmos o comando exato de início na soundbar.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) {
                    Text("Entendi")
                }
            }
        )
    }

    if (showSoundEffectsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSoundEffectsSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    "Efeitos sonoros",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(12.dp))
                state.supportedSoundEffects.forEach { effect ->
                    val selected = effect == state.soundEffect
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) AccentIndigo.copy(alpha = 0.28f) else Color.Transparent)
                            .clickable {
                                onSoundEffectSelected(effect)
                                showSoundEffectsSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (selected) AccentPeriwinkle else TextSecondary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                effect.label,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                effect.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = AccentPeriwinkle)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FunctionCircleButton(
    source: InputSource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) Color.White else TextSecondary,
        label = "funcIconColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) AccentPeriwinkle else TextSecondary,
        label = "funcLabelColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    if (selected) {
                        Brush.linearGradient(listOf(AccentIndigo, AccentPeriwinkle))
                    } else {
                        Brush.linearGradient(listOf(SurfaceCardElevated, SurfaceCardElevated))
                    }
                )
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) AccentPeriwinkle else Color.White.copy(alpha = 0.08f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = inputIcon(source),
                contentDescription = source.label,
                tint = iconColor,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = source.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = labelColor,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp,
            maxLines = 2
        )
    }
}

@Composable
private fun SpeakerBadge(label: String, connected: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (connected) StatusGreen else TextSecondary)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}

private fun inputIcon(source: InputSource): ImageVector = when (source) {
    InputSource.WIFI -> Icons.Rounded.Wifi
    InputSource.BLUETOOTH -> Icons.Rounded.Bluetooth
    InputSource.HDMI -> Icons.Rounded.SettingsInputHdmi
    InputSource.OPTICAL_HDMI_ARC -> Icons.Rounded.SettingsInputComponent
    InputSource.USB -> Icons.Rounded.Usb
    InputSource.AUX -> Icons.Rounded.Cable
}
