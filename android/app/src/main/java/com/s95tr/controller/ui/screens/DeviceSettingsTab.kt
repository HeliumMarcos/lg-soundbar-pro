package com.s95tr.controller.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.ui.theme.AccentIndigo
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.StatusGreen
import com.s95tr.controller.ui.theme.StatusRed
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary

@Composable
fun DeviceSettingsTab(
    state: SoundbarState,
    currentIp: String,
    onRenameDevice: (String) -> Unit,
    onBackLightChange: (Int) -> Unit,
    onVoiceFeedbackChange: (Boolean) -> Unit,
    onOpenNetworkDialog: () -> Unit
) {
    val diag = state.diagnostics
    val out = state.soundOutput
    var showRenameDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Identificação do Dispositivo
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Apelido do dispositivo", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = state.deviceName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        IconButton(onClick = { showRenameDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Renomear", tint = AccentPeriwinkle)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SurfaceCardElevated)

                    InfoRow("Modelo detectado", state.modelName.ifBlank { "—" })
                    InfoRow("País / Região", diag.country.ifBlank { "—" })
                    InfoRow("LG WOWCAST", if (state.wowConnected) "Conectado" else "Automático (em espera)")
                }
            }
        }

        // 2. Controles de Hardware (Display & Voz)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Display e Comportamento",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Column {
                        Text("Brilho do display frontal", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        val levels = listOf(0 to "Auto / Brilho", 1 to "Médio", 2 to "Escuro")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            levels.forEach { (id, label) ->
                                FilterChip(
                                    selected = out.backLight == id,
                                    onClick = { onBackLightChange(id) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentIndigo,
                                        selectedLabelColor = TextPrimary
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = SurfaceCardElevated)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Feedback de voz", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(
                                "Anúncios falados da soundbar ao trocar modos ou conexões.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = out.voiceFeedback,
                            onCheckedChange = onVoiceFeedbackChange
                        )
                    }
                }
            }
        }

        // 3. Rede & Wi-Fi
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Rede & Wi-Fi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        TextButton(onClick = onOpenNetworkDialog) {
                            Icon(Icons.Rounded.Router, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Alterar IP / Scan")
                        }
                    }

                    InfoRow("Rede Wi-Fi (SSID)", state.wifiSsid.ifBlank { "—" })
                    InfoRow("Sinal Wi-Fi", if (state.wifiRssi > 0) "${state.wifiRssi} / 5" else "—")
                    InfoRow("Canal Wi-Fi", if (diag.wifiChannel > 0) "Canal ${diag.wifiChannel}" else "—")
                    InfoRow("Endereço IPv4", diag.ipv4Address.ifBlank { currentIp })
                    InfoRow("Endereço MAC", diag.macAddress.ifBlank { "—" })
                }
            }
        }

        // 4. Diagnóstico de Alto-falantes Sem Fio (DIAG_INFO)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SpeakerGroup, contentDescription = null, tint = AccentPeriwinkle, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Diagnóstico de Hardware (DIAG_INFO)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    StatusRow("Subwoofer sem fio", state.wooferConnected)
                    StatusRow("Traseiro Esquerdo (L)", state.rearLeftConnected)
                    StatusRow("Traseiro Direito (R)", state.rearRightConnected)
                    StatusRow("Amplificador interno", diag.ampOk)
                }
            }
        }

        // 5. Sobre o App
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("LG Soundbar Pro • v1.0.0", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(
                            "Controle 100% local via TCP 9741 (Temescal). Suporta Quick Settings Tile e Widget na tela inicial.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        var nameInput by remember(state.deviceName) { mutableStateOf(state.deviceName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Renomear Soundbar", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Novo apelido") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameDevice(nameInput)
                        showRenameDialog = false
                    },
                    enabled = nameInput.isNotBlank()
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
    }
}

@Composable
private fun StatusRow(label: String, ok: Boolean?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            val dotColor = when (ok) {
                true -> StatusGreen
                false -> StatusRed
                null -> TextSecondary
            }
            val text = when (ok) {
                true -> "Conectado"
                false -> "Desconectado"
                null -> "Aguardando..."
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}
