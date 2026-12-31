# Changelog — LG S95TR Controller

Todas as etapas de engenharia reversa, decisões técnicas, descobertas de protocolo e modificações de código são registradas detalhadamente neste arquivo (formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/)).

---

## [1.0.0] - 2026-12-30 — Release Completo: Ajustes/Wi-Fi, Quick Settings Tile, Widget Home, Ícone Vetorial e Build R8

### Adicionado
- **4ª Aba — Ajustes do Dispositivo & Wi-Fi (`DeviceSettingsTab.kt`)**:
  - Edição de apelido da soundbar (`s_user_name`), país/região e status LG WOWCAST.
  - Controle de **brilho do display frontal (`i_back_light`: Auto/Médio/Escuro)** e toggle de **Feedback de voz (`b_voice_feedback`)**.
  - Telemetria completa de rede Wi-Fi (`SSID`, sinal `i_rssi/5`, canal Wi-Fi `i_wifi_ch`, IPv4, MAC) com atalho para Auto-Scan.
  - **Diagnóstico de Hardware em tempo real (`DIAG_INFO`)**: Subwoofer sem fio, Traseiro Esquerdo (L), Traseiro Direito (R) e Amplificador interno.
- **Auto-reconexão inteligente (`ON_RESUME`)**: ao retornar do segundo plano, o app reconecta ou atualiza automaticamente o estado da soundbar.
- **Android Quick Settings Tile (`NightModeTileService.kt`)**: atalho nativo **"Modo Noturno LG"** na barra de notificações do Android para alternar o Modo Noturno em 1 toque sem abrir o app.
- **Widget de Tela Inicial 4×1 (`SoundbarWidgetProvider.kt`)**: controles diretos de **Vol −**, **Vol +**, **Mudo**, **Noturno** e **Power** direto na home do celular.
- **Ícone Vetorial Adaptativo (`ic_launcher`)**: ícone exclusivo escuro com barra de som e ondas Atmos em índigo/periwinkle.
- **Build Release Otimizado (R8 / ProGuard)**: `isMinifyEnabled = true` + `isShrinkResources = true` reduzindo drasticamente o tamanho final do APK.

---

## [0.9.0] - 2026-12-30 — Visual Audiophile do Mapa Acústico + Detecção de Codec/Canais + `DIAG_INFO` Real

### Melhorado
- **Redesign Audiophile do Mapa Acústico (`SpeakerMapCard.kt`)**:
  - Cabeçalho limpo sem quebra de linha no badge de canal selecionado.
  - Chassis metálico com gradiente da soundbar, sofá estilizado com encosto e braços, campo surround concêntrico e **ondas acústicas direcionais** irradiando do driver selecionado.
- **Detecção de Codec & Canais (`AudioStreamInfo.kt` + `ControlTab.kt`)**:
  - Parser detalhado que distingue **Dolby Atmos (TrueHD / E-AC-3 JOC)**, **Dolby TrueHD**, **Dolby Digital+ (E-AC-3)**, **Dolby Digital (AC-3)**, **DTS:X**, **DTS-HD MA**, **DTS Digital**, **Multi-Ch PCM** e **PCM 2.0**, exibindo badge de codec + badge de canais/camada.
  - **Inspetor de Stream ao Vivo**: tocar no badge do codec abre os valores brutos (`s_audio_source`, `i_stream_type`, Wi-Fi SSID/RSSI) reportados em tempo real pela soundbar.
- **Telemetria Real via `DIAG_INFO` (`TemescalClient.kt`)**: status de conexão do Subwoofer (`b_woofer_connected`) e Traseiros (`b_rear_l_connected`, `b_rear_r_connected`) agora refletem o hardware real.

---

## [0.8.2] - 2026-12-30 — Frontais E/D (①) Visíveis e Clicáveis no Mapa Acústico

### Melhorado
- **Mapa Acústico (`SpeakerMapCard.kt`)**: os canais **① Frontais E/D (Left & Right front-firing)** agora possuem destaque azul-ciano suave na barra e são clicáveis, informando claramente que atuam como referência fixa `0 dB` controlada pelo Volume geral (a LG não expõe slider de trim separado para Front L/R no firmware).

---

## [0.8.1] - 2026-12-30 — Renomeação do Repositório (`lg-soundbar-pro`) e README Bilíngue (EN / pt-BR)

### Alterado
- **Repositório renomeado no GitHub**: `HeliumMarcos/lg-s95tr-controller` → **`HeliumMarcos/lg-soundbar-pro`** (com About, descrição e topics atualizados para maior descoberta).
- **Documentação bilíngue**: `README.md` em inglês (padrão internacional do GitHub) + `README.pt-BR.md` em português do Brasil com alternador de idioma no topo.

---

## [0.8.0] - 2026-12-30 — Correção de Canais Parciais, Mapa Acústico Clicável e Descoberta de `DIAG_INFO`

### Corrigido
- **Bug de canais sumindo ao mover um slider (`TemescalClient.kt`)**: ao alterar um canal individual (ex.: Subwoofer), a S95TR devolve uma notificação parcial contendo apenas a chave modificada (`i_woofer_level`). Agora `supportedChannels` faz **união** em atualizações parciais em vez de sobrescrever a lista, mantendo todos os 7 sliders e todos os drivers do Mapa Acústico sempre visíveis.

### Adicionado
- **Mapa Acústico Clicável (`SpeakerMapCard.kt` + `SoundSettingsTab.kt`)**: agora é possível **tocar diretamente em qualquer alto-falante no mapa** (Subwoofer, Central/④, Superiores ③, Laterais ⑤, Traseiros ⑧, Superiores Traseiros ⑦, Laterais Traseiros ⑨) para destacá-lo no mapa, acender a borda do slider correspondente e rolar automaticamente até ele.
- **Descoberta do comando `DIAG_INFO` (TCP 9741)**: retorna status real de conexão sem fio (`b_woofer_connected`, `b_rear_l_connected`, `b_rear_r_connected`), SSID Wi-Fi (`s_ssid`) e sinal (`i_rssi`), já planejado para a tela de Configurações & Wi-Fi.
- **Roadmap atualizado (`README.md`)**: incluídos itens de **Codec/Canais detalhados** (AC-3 vs E-AC-3 vs TrueHD/Atmos/DTS:X) e **Configurações do Dispositivo & Wi-Fi**.

---

## [0.7.0] - 2026-12-30 — Mapa Acústico Interativo, Presets Personalizados e Auto-Scan Wi-Fi

### Adicionado
- **Mapa Acústico Interativo (`ui/components/SpeakerMapCard.kt`)**: diagrama top-down no topo de *Nível do alto-falante* que destaca os drivers correspondentes em tempo real ao tocar ou arrastar cada slider, distinguindo corretamente:
  - `② Central` + `④ Central superior` (up-firing de voz, em destaque âmbar) vs. `③ Superiores E/D` (Atmos teto frontal)
  - `⑤ Laterais E/D` (surround lateral na barra), `⑥ Subwoofer`, `⑦ Superiores traseiros (Atmos)`, `⑧ Traseiros frontais` e `⑨ Laterais traseiros`.
  - Adapta-se automaticamente aos canais reportados por cada modelo LG.
- **Presets Personalizados (`SoundbarRepository.kt` + `ControlTab.kt`)**: botão **"+ Salvar atual"** para salvar combinações próprias (Efeito Sonoro, Modo Noturno, DRC, Auto Volume, Surround, todos os níveis de alto-falantes e EQ) localmente em JSON, com exclusão rápida no card.
- **Descoberta Automática na Rede Wi-Fi (`protocol/SoundbarScanner.kt`)**: scanner paralelo na sub-rede `/24` (porta TCP `9741`) acessível no diálogo de conexão (**"Procurar soundbars no Wi-Fi"**), permitindo conectar sem digitar o IP manualmente.

---

## [0.6.0] - 2026-12-30 — Inversão das Abas (Alto-falantes + Tom lado a lado / Saída de Som separada)

### Alterado
- **Inversão de menus solicitada**:
  - **Config. Som (`SoundSettingsTab.kt`)**: agora agrupa lado a lado as 2 sub-abas de sliders — **`Nível do alto-falante`** e **`Configurações de tom`**.
  - **Saída de som (`SoundOutputTab.kt`)**: movida para a 3ª aba da barra inferior com `DRC`, `Neural:X`, `Dialog Control`, `Auto Volume`, `AV Sync`, `Som Surround` e `Auto Power`.

### Removido
- `ToneSettingsTab.kt` (integrado como sub-aba em `SoundSettingsTab.kt`).

---

## [0.5.0] - 2026-12-30 — Menus Separados (Config. Som / Config. Tom), Correções de UI e Room Calibration

### Alterado
- **Menus separados na barra inferior**:
  - **Controle**: Efeito Sonoro, Codec, Power, Volume, Funções (botões circulares), Presets 1 Toque, Modo Noturno e card de **Room Calibration**.
  - **Config. Som (`SoundSettingsTab.kt`)**: menu unificado com 2 sub-abas no topo (*Nível do alto-falante* + *Saída de som*), replicando a organização do LG ThinQ com respostas instantâneas.
  - **Config. Tom (`ToneSettingsTab.kt`)**: menu dedicado para *Agudos*, *Médio* e *Grave* (`-6..+6 dB`) com botão **Zerar EQ**.
- **Remoção de modelo duplicado**: o nome/modelo detectado da soundbar aparece apenas uma vez no cabeçalho superior (acima do IP/latência), removendo o badge redundante no card de Efeito Sonoro e o texto confuso `(7 canais)` do Mixer.
- **Correção de layout do botão `Zerar 0 dB`**: corrigida a quebra vertical de texto (`Z/er/ar/0/d/B`) usando `Modifier.weight(1f)` no título e `maxLines = 1, softWrap = false` no botão.
- **Room Calibration (`i_calibration_status`)**: adicionado card no dashboard exibindo o status em tempo real reportado pela soundbar (`Calibrada`, `Em andamento`, `Não calibrada`).

### Removido
- `MixerTab.kt` e `AdvancedTab.kt` (substituídos por `SoundSettingsTab.kt` e `ToneSettingsTab.kt`).

---

## [0.4.0] - 2026-12-30 — Suporte Universal LG Soundbar + Novo Visual de Funções

### Alterado
- **Nome do aplicativo generalizado**: renomeado de `LG S95TR Controller` para **`LG Soundbar Pro`** para atender qualquer soundbar Wi-Fi LG compatível com Temescal TCP `9741`.
- **Detecção automática de modelo (`PRODUCT_INFO`)**: ao conectar, o app consulta `s_model_name` (ex.: `S95TR`), exibe o badge do modelo no cabeçalho e adapta automaticamente:
  - **Canais do Mixer**: exibe apenas os canais realmente reportados pelo modelo em `SETTING_VIEW_INFO` (ex.: 7 canais na S95TR, menos canais em modelos 3.1.2 / 5.1.2).
  - **Efeitos Sonoros**: ordenados e filtrados dinamicamente por `ai_eq_list`.
  - **Funções / Entradas**: populadas dinamicamente por `ai_func_list`.
- **Redesign completo da seção `Funções` (`ControlTab.kt`)**: substituídos os chips antigos por **botões circulares táteis (56 dp)** inspirados no visual do LG ThinQ, com gradiente índigo/periwinkle animado no item ativo, borda sutil, indicador de entrada selecionada no cabeçalho do card e rótulos alinhados.

---

## [0.3.0] - 2026-12-30 — Fase 3: App Android Nativo (Kotlin + Jetpack Compose + Temescal TCP 9741)

### Adicionado
- **Projeto Android (`android/`)** configurado com **Gradle 9.5 + AGP 9.0.1 + Jetpack Compose (Material 3 Dark Theme)** (`compileSdk 36`, `minSdk 26`).
- **Cliente Nativo Temescal TCP `9741` (`protocol/TemescalClient.kt`)**:
  - Conexão TCP persistente com criptografia **AES-256-CBC** nativa (`javax.crypto.Cipher`) e listener em tempo real via Kotlin Coroutines (`StateFlow`).
  - Conversão automática de offsets base 0 validados na S95TR (`0 dB = 15` no subwoofer, `0 dB = 6` nos demais canais e EQ).
- **Interface Melhorada em 3 Abas (`ui/screens/`)**:
  - **Controle (`ControlTab.kt`)**: Badge de codec ativo (`DOLBY AUDIO` / `PCM` / `DTS:X`), Power, Volume `- / + / Slider / Mudo`, **4 Presets Rápidos de 1 Toque** (*Cinema Atmos*, *Madrugada*, *Música Punch*, *Flat 0 dB*), seletor dos 8 Efeitos Sonoros (Bottom Sheet), Entradas (`Wi-Fi`, `Bluetooth`, `HDMI In`, `Optical/ARC`, `USB`) e toggle de Modo Noturno.
  - **Mixer 9.1.5 (`MixerTab.kt`)**: Todos os **7 canais de alto-falante** + **EQ de 3 bandas** (`Agudos`, `Médio`, `Grave`) na mesma tela, com botão de 1 toque **"Zerar 0 dB"**.
  - **Avançado (`AdvancedTab.kt`)**: `DRC`, `Neural:X`, `Dialog Control (0..6)` condicional a DTS:X, `Auto Volume`, `AV Sync (0..300 ms)`, `Som Surround` e `Auto Power`.
- **Persistência de IP (`data/SoundbarRepository.kt`)**: IP padrão `192.168.31.95` editável direto pela barra superior com indicador de latência em milissegundos.

---

## [0.2.0] - 2026-12-30 — Fase 1: Validação ao Vivo do Protocolo Local Temescal (TCP 9741)

### Descoberto & Validado (LG S95TR em `192.168.31.95`)
- **API oficial LG ThinQ Connect testada com PAT (`country=BR`)**: autenticação aceita (`200 OK`), porém retorna **`0 dispositivos`** — confirmando que a API ThinQ Connect não expõe a S95TR e que o protocolo local **Temescal TCP `9741`** é o caminho definitivo.
- **Porta TCP `9741` (Temescal) confirmada ABERTA** com latência de `~41 ms` — dispensando nuvem/PAT para controle local!
- **100% dos controles das 7 telas do LG ThinQ mapeados localmente** via `SPK_LIST_VIEW_INFO`, `EQ_VIEW_INFO`, `FUNC_VIEW_INFO` e `SETTING_VIEW_INFO`:
  - Volume (`i_vol`), Mudo (`b_mute`), Power (`b_powerstatus`), Codec em tempo real (`s_audio_source`).
  - Todos os 8 Efeitos Sonoros (`ai_eq_list`: `19, 0, 7, 26, 21, 6, 22, 14`).
  - Todos os **7 canais de alto-falante** (`i_woofer_level`, `i_center_level`, `i_top_level`, `i_side_level`, `i_rear_level`, `i_rear_top_level`, `i_rear_side_level`).
  - Todos os 6 controles de Saída de Som (`b_drc`, `b_neuralx`, `b_enable_dialog`/`i_dialog_level`, `b_auto_vol`, `i_av_sync`, `b_rear`) e Modo Noturno (`b_night_time`).
  - EQ de 3 bandas (`i_treble`, `i_middle`, `i_bass`).
- **Descoberta crítica de offset numérico**: a S95TR codifica todos os sliders com valores negativos como **inteiros base 0** (`valor_bruto = dB - min`): Subwoofer `0 dB = 15`, demais canais e EQ `0 dB = 6`.

### Adicionado
- `tools/probe/temescal_inspect.py`: inspetor somente-leitura AES-256-CBC para TCP `9741`.
- Proteção no `.gitignore` para não versionar arquivos `docs/captures/*.json` (evitando vazar MAC/UUID/IP local).

### Modificado
- `docs/02-analise-protocolos.md`: atualizado com o mapa completo e verificado de campos JSON da S95TR.

---

## [0.1.0] - 2026-12-30 — Fase 0: Repositório, Engenharia Reversa de UI e Sonda de Descoberta

### Adicionado
- **Repositório Git inicial (`main`)** estruturado com `.gitignore`, `.env.example` e `README.md`.
- **Acervo de prints de referência (`assets/screenshots/`)**: 7 telas oficiais do aplicativo **LG ThinQ v5.2.18330** conectado à **LG S95TR Soundbar** (`01_app_info.jpg` até `07_device_settings.jpg`).
- **Documentação de Engenharia Reversa Funcional (`docs/01-engenharia-reversa-ui.md`)**:
  - Catalogação completa de telemetrias (`Subwoofer`, `Alto-falante traseiro`, formato de áudio ativo `DOLBY AUDIO`).
  - Inventário dos 8 **Efeitos Sonoros** (`AI Sound Pro`, `Standard`, `Cinema`, `Clear Voice Pro`, `Sports`, `Music`, `Game`, `Bass Blast`).
  - Inventário dos **7 canais independentes de nível do alto-falante** (Subwoofer `-15..+6 dB`; Central, Superior, Lateral, Traseiro, Superior Traseiro e Lateral Traseiro `-6..+6 dB`).
  - Inventário dos **6 ajustes de Saída de Som** (`DRC`, `Neural:X`, `Dialog Control 0..6` condicional a DTS:X, `Auto Volume`, `AV Sync 0..300 ms`, `Surround Sound`).
  - Inventário do **EQ de 3 bandas** (`Agudos`, `Médio`, `Grave` `-6..+6 dB`) e das configurações gerais (WOWCAST, Cast, Spotify, rede `L1_IoT`).
- **Análise de Protocolos e Estratégia de Engenharia Reversa (`docs/02-analise-protocolos.md`)**:
  - Comparativo técnico e fluxograma de decisão entre **Temescal Local (TCP 9741)**, **API Oficial LG ThinQ Connect (REST + MQTT)** e **Protocolo Interno ThinQ2**.
- **Arquitetura Alvo do App Android (`docs/03-arquitetura-app-android.md`)**:
  - Definição de stack (Kotlin, Jetpack Compose, Material 3, `StateFlow`, `TileService`, `DataStore`).
  - Modelo de domínio `SoundbarState` / `SpeakerLevels` / `SoundOutputSettings` / `ToneSettings`.
  - Camada `SoundbarTransport` desacoplada com suporte a `MockTransport`, permitindo desenvolver a UI antes mesmo de finalizar o transporte de rede.
- **Ferramenta CLI de Sondagem (`tools/probe/s95tr_probe.py`)**:
  - Scan de portas TCP locais (`9741`, `8008`, `8009`, `7000`, `7100`, `80`, `443`, `8080`, `8443`, `49152`, `49153`) + leitura de `eureka_info` (Google Cast).
  - Descoberta SSDP/UPnP na rede local (`--discover`).
  - Consulta à API oficial LG ThinQ Connect (`/devices`, `/profile`, `/state`) com gravação automática de relatórios JSON em `docs/captures/`.

### Próximo Passo Planejado (Fase 1)
- Executar `tools/probe/s95tr_probe.py` na rede da LG S95TR para validar se a porta TCP `9741` está aberta e/ou capturar o `Device Profile` JSON oficial via ThinQ Connect.
