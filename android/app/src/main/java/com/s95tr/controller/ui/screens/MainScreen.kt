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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
    val presets by viewModel.presets.collectAsState()
    val activePresetId by viewModel.activePresetId.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val discovered by viewModel.discoveredSoundbars.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showIpDialog by remember { mutableStateOf(false) }

    // Reconexão e atualização automática ao voltar para o app
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.ensureConnected()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
                    label = { Text("Som") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.SurroundSound, contentDescription = null) },
                    label = { Text("Saída") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text("Ajustes") }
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
                    presets = presets,
                    activePresetId = activePresetId,
                    onPowerToggle = viewModel::togglePower,
                    onVolumeChange = viewModel::setVolume,
                    onVolumeStep = viewModel::stepVolume,
                    onMuteToggle = viewModel::toggleMute,
                    onInputSelected = viewModel::setInput,
                    onSoundEffectSelected = viewModel::setSoundEffect,
                    onNightModeToggle = viewModel::setNightMode,
                    onPresetApply = viewModel::applyPreset,
                    onSaveCustomPreset = viewModel::saveCurrentAsPreset,
                    onDeleteCustomPreset = viewModel::deleteCustomPreset
                )

                1 -> SoundSettingsTab(
                    state = state,
                    onSpeakerLevelChange = viewModel::setSpeakerLevel,
                    onResetSpeakers = viewModel::resetSpeakerLevels,
                    onToneChange = viewModel::setTone,
                    onResetTone = viewModel::resetTone
                )

                2 -> SoundOutputTab(
                    state = state,
                    onDrcChange = viewModel::setDrc,
                    onNeuralXChange = viewModel::setNeuralX,
                    onDialogControlChange = viewModel::setDialogControl,
                    onAutoVolumeChange = viewModel::setAutoVolume,
                    onAvSyncChange = viewModel::setAvSync,
                    onSurroundChange = viewModel::setSurroundSound,
                    onAutoPowerChange = viewModel::setAutoPower
                )

                3 -> DeviceSettingsTab(
                    state = state,
                    currentIp = currentIp,
                    onRenameDevice = viewModel::setDeviceName,
                    onBackLightChange = viewModel::setBackLight,
                    onVoiceFeedbackChange = viewModel::setVoiceFeedback,
                    onOpenNetworkDialog = { showIpDialog = true }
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Informe o IP local ou busque automaticamente na rede Wi-Fi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = ipInput,
                        onValueChange = { ipInput = it },
                        label = { Text("IP da Soundbar") },
                        singleLine = true
                    )
                    FilledTonalButton(
                        onClick = { viewModel.scanNetwork() },
                        enabled = !isScanning
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Procurando na rede...")
                        } else {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Procurar soundbars no Wi-Fi")
                        }
                    }
                    if (discovered.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Encontradas (${discovered.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusGreen
                            )
                            discovered.forEach { item ->
                                Surface(
                                    color = BgDark,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            ipInput = item.ip
                                            viewModel.connectTo(item.ip)
                                            showIpDialog = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "LG Soundbar • ${item.ip}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${item.latencyMs} ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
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
