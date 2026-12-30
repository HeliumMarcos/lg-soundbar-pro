# Changelog — LG S95TR Controller

Todas as etapas de engenharia reversa, decisões técnicas, descobertas de protocolo e modificações de código são registradas detalhadamente neste arquivo (formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/)).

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
