package com.s95tr.controller.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.ConnectionStatus
import com.s95tr.controller.ui.SoundbarViewModel
import com.s95tr.controller.ui.theme.BgDark
import com.s95tr.controller.ui.theme.StatusAmber
import com.s95tr.controller.ui.theme.StatusGreen
import com.s95tr.controller.ui.theme.StatusRed
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: SoundbarViewModel) {
    val state by viewModel.state.collectAsState()
    val status by viewModel.connectionStatus.collectAsState()
    val currentIp by viewModel.currentIp.collectAsState()
    val activePresetId by viewModel.activePresetId.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showIpDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark),
                title = {
                    Column {
                        Text(
                            text = state.deviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        ConnectionPill(
                            status = status,
                            onClick = { showIpDialog = true }
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showIpDialog = true }) {
                        Icon(Icons.Rounded.Router, contentDescription = "Configurar IP", tint = TextSecondary)
                    }
                    IconButton(onClick = { viewModel.reconnect() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reconectar", tint = TextSecondary)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceCard) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Speaker, contentDescription = null) },
                    label = { Text("Controle") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                    label = { Text("Config. Som") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Equalizer, contentDescription = null) },
                    label = { Text("Config. Tom") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> ControlTab(
                    state = state,
                    presets = viewModel.presets,
                    activePresetId = activePresetId,
                    onPowerToggle = viewModel::togglePower,
                    onVolumeChange = viewModel::setVolume,
                    onVolumeStep = viewModel::stepVolume,
                    onMuteToggle = viewModel::toggleMute,
                    onInputSelected = viewModel::setInput,
                    onSoundEffectSelected = viewModel::setSoundEffect,
                    onNightModeToggle = viewModel::setNightMode,
                    onPresetApply = viewModel::applyPreset
                )

                1 -> SoundSettingsTab(
                    state = state,
                    onSpeakerLevelChange = viewModel::setSpeakerLevel,
                    onResetSpeakers = viewModel::resetSpeakerLevels,
                    onDrcChange = viewModel::setDrc,
                    onNeuralXChange = viewModel::setNeuralX,
                    onDialogControlChange = viewModel::setDialogControl,
                    onAutoVolumeChange = viewModel::setAutoVolume,
                    onAvSyncChange = viewModel::setAvSync,
                    onSurroundChange = viewModel::setSurroundSound,
                    onAutoPowerChange = viewModel::setAutoPower
                )

                2 -> ToneSettingsTab(
                    state = state,
                    onToneChange = viewModel::setTone,
                    onResetTone = viewModel::resetTone
                )
            }
        }
    }

    if (showIpDialog) {
        var ipInput by remember(currentIp) { mutableStateOf(currentIp) }
        AlertDialog(
            onDismissRequest = { showIpDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Conexão Local (TCP 9741)", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Informe o IP local da sua Soundbar LG na mesma rede Wi-Fi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = ipInput,
                        onValueChange = { ipInput = it },
                        label = { Text("IP da Soundbar") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.connectTo(ipInput)
                    showIpDialog = false
                }) {
                    Text("Conectar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIpDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ConnectionPill(
    status: ConnectionStatus,
    onClick: () -> Unit
) {
    val (dotColor, text) = when (status) {
        is ConnectionStatus.Connected -> StatusGreen to "Local ${status.ip} (${status.latencyMs} ms)"
        is ConnectionStatus.Connecting -> StatusAmber to "Conectando em ${status.ip}..."
        is ConnectionStatus.Error -> StatusRed to "Erro: ${status.message}"
        ConnectionStatus.Disconnected -> TextSecondary to "Desconectado — toque para configurar IP"
    }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .padding(top = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}
