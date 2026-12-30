# 03 — Arquitetura do App Android (Kotlin + Jetpack Compose)

Este documento define a arquitetura técnica planejada para o APK **LG S95TR Controller**, garantindo que a interface seja independente do protocolo descoberto na Fase 1 (Local TCP `9741`, ThinQ Connect ou ThinQ2).

---

## Stack Tecnológica Recomendada

- **Linguagem**: Kotlin (Coroutines + `StateFlow`)
- **UI**: Jetpack Compose + Material 3 (Dark Theme nativo inspirado no visual escuro do LG ThinQ, porém mais denso e responsivo)
- **Rede**:
  - `OkHttp` + `Retrofit` + `Kotlinx Serialization` (para REST / ThinQ Connect / ThinQ2)
  - `Ktor Sockets` ou `java.net.Socket` + `javax.crypto.Cipher` (`AES/CBC/PKCS5Padding`) (se Temescal TCP `9741` estiver ativo)
  - `Eclipse Paho` / MQTT (para atualizações em tempo real na nuvem, se aplicável)
- **Persistência Local**: `DataStore` (Preferences/Proto) ou `Room` para salvar **Presets/Macros personalizados**, IP da soundbar e credenciais criptografadas (`EncryptedSharedPreferences`).
- **Integração com o Android**:
  - `TileService` (Quick Settings na barra de notificações)
  - `Glance` (Widget de tela inicial)

---

## Arquitetura em Camadas (Clean / MVVM)

```mermaid
flowchart LR
    UI["Camada UI (Jetpack Compose)"] --> VM["SoundbarViewModel (StateFlow)"]
    VM --> UC["Casos de Uso (ApplyPreset, SetChannelLevel, SetSoundMode)"]
    UC --> REPO["SoundbarRepository"]
    REPO --> T1["LocalTemescalTransport (TCP 9741)"]
    REPO --> T2["ThinQConnectTransport (REST + MQTT)"]
    REPO --> T3["MockTransport (Modo Demo / Testes de UI)"]
    REPO --> DB["PresetStore (Presets/Macros Locais)"]
```

### Por que usar `SoundbarTransport` como interface?
Podemos começar a construir e testar toda a interface Android imediatamente com o **`MockTransport`** (simulando a S95TR com os valores reais dos seus prints), e plugar o transporte real (`LocalTemescalTransport` ou `ThinQConnectTransport`) assim que a Fase 1 confirmar os payloads exatos — **sem reescrever nenhuma tela**.

---

## Modelo de Domínio (`SoundbarState`)

Baseado diretamente na engenharia reversa da UI (`docs/01-engenharia-reversa-ui.md`):

```kotlin
data class SoundbarState(
    val deviceName: String = "LG S95TR Soundbar",
    val isPoweredOn: Boolean = true,
    val subwooferConnected: Boolean = true,
    val rearSpeakersConnected: Boolean = true,
    val activeAudioFormat: String = "DOLBY AUDIO", // DOLBY ATMOS, DTS:X, PCM...
    val volume: Int = 18,
    val isMuted: Boolean = false,
    val inputSource: InputSource = InputSource.OPTICAL_HDMI_ARC,
    val soundEffect: SoundEffect = SoundEffect.CINEMA,
    val nightMode: Boolean = false,
    val speakerLevels: SpeakerLevels = SpeakerLevels(),
    val soundOutput: SoundOutputSettings = SoundOutputSettings(),
    val tone: ToneSettings = ToneSettings()
)

data class SpeakerLevels(
    val subwoofer: Int = 0,   // -15..+6 dB
    val center: Int = 0,      //  -6..+6 dB
    val frontTop: Int = 0,    //  -6..+6 dB
    val frontSide: Int = 0,   //  -6..+6 dB
    val rear: Int = 0,        //  -6..+6 dB
    val rearTop: Int = 0,     //  -6..+6 dB
    val rearSide: Int = 0     //  -6..+6 dB
)

data class SoundOutputSettings(
    val drc: Boolean = false,
    val neuralX: Boolean = false,
    val dialogControl: Int = 0,          // 0..6 (ativo apenas em DTS:X)
    val dialogControlAvailable: Boolean = false,
    val autoVolume: Boolean = false,
    val avSyncMs: Int = 0,               // 0..300 ms
    val surroundSound: Boolean = false
)

data class ToneSettings(
    val treble: Int = 0, // -6..+6 dB
    val mid: Int = 0,    // -6..+6 dB
    val bass: Int = 0    // -6..+6 dB
)
```

---

## Estrutura de Telas Melhorada (vs. LG ThinQ)

| Aba / Seção | Conteúdo | Melhoria sobre o LG ThinQ |
| :--- | :--- | :--- |
| **1. Controle** | Cabeçalho compacto (Status Sub/Rear + Badge Codec + Power), Volume com botões `-1 / +1` e slider suave, Chips de Entrada (`Wi-Fi`, `BT`, `USB`, `HDMI ARC`), Seletor rápido de `Efeito Sonoro`, Toggle `Modo Noturno` e barra de **Presets de 1 Toque**. | Elimina rolagem longa e coloca os Presets na tela inicial. |
| **2. Mixer 9.1.5** | Todos os **7 canais** (`Subwoofer` até `Lateral Traseiro`) + **EQ 3 Bandas** (`Agudos`, `Médio`, `Grave`) em uma tela limpa com botão **"Resetar para 0 dB"** e **"Salvar como Preset"**. | Junta `Configurações do som` e `Configurações de tom` em um console de áudio único. |
| **3. Avançado** | `DRC`, `Neural:X`, `Dialog Control`, `Auto Volume`, `AV Sync (0–300ms)`, `Surround Sound`, além de diagnóstico de conexão (latência, protocolo ativo, IP/Token). | Acesso direto sem navegar por abas escondidas. |

---

## Macros / Presets Sugeridos de Fábrica (Editáveis)

1. **Cinema Completo**: `Cinema` | Modo Noturno `OFF` | Surround `ON` | Subwoofer `+2 dB` | Central `+1 dB` | Traseiros `+2 dB`.
2. **Madrugada**: `Clear Voice Pro` | Modo Noturno `ON` | DRC `ON` | Auto Volume `ON` | Subwoofer `-6 dB` | Central `+3 dB`.
3. **Música Punch**: `Music` | Modo Noturno `OFF` | Grave `+2 dB` | Agudos `+1 dB` | Subwoofer `+3 dB`.
4. **Flat / Padrão (0 dB)**: `Standard` | Todos os 7 canais e EQ em `0 dB`.
