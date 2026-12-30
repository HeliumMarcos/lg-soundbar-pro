# LG S95TR Controller — App Android Personalizado

Projeto de engenharia reversa, documentação técnica e desenvolvimento de um aplicativo Android nativo (Kotlin + Jetpack Compose) focado em replicar e **melhorar drasticamente** a experiência de controle da soundbar **LG S95TR (9.1.5 canais)** em relação ao aplicativo oficial **LG ThinQ**.

---

## Objetivo do Projeto

O aplicativo oficial **LG ThinQ (v5.2.18330)** ocupa ~602 MB e espalha os controles mais usados da soundbar em diversos submenus lentos. Este projeto visa construir um APK leve, rápido e focado exclusivamente na S95TR com:

- **Controle unificado em menos toques**: Volume, Efeito Sonoro, Codec ativo (`DOLBY AUDIO` / `DTS:X`), Entradas e Modo Noturno acessíveis imediatamente.
- **Mixer de 7 canais na mesma tela**: Sliders agrupados (Subwoofer, Central, Superior, Lateral, Traseiro, Superior Traseiro, Lateral Traseiro) + EQ de 3 bandas (Agudos, Médio, Grave).
- **Presets / Macros de 1 toque**: Ex.: *"Cinema Noite"* (Modo Noturno ON, Sub -4 dB, Central +3 dB, DRC ON) ou *"Música Punch"* (Music, Sub +2 dB, Grave +2 dB).
- **Atalhos nativos Android**: Quick Settings Tile na barra de notificações e Widget de tela inicial.
- **Camada de transporte desacoplada**: Suporte preparado para comunicação local (baixa latência) e/ou nuvem LG ThinQ Connect, conforme o que a S95TR expor na Fase 1 de descoberta.

---

## Estrutura do Repositório

```text
lg-s95tr-controller/
├── README.md                          # Visão geral e roadmap do projeto
├── CHANGELOG.md                       # Registro cronológico detalhado de cada passo e mudança
├── .env.example                       # Modelo de configuração local (IP / Token PAT)
├── assets/
│   └── screenshots/                   # Prints originais do LG ThinQ v5.2.18330 (S95TR)
├── docs/
│   ├── 01-engenharia-reversa-ui.md    # Mapeamento completo de telas, controles, faixas e estados
│   ├── 02-analise-protocolos.md       # Análise dos protocolos (TCP 9741, ThinQ Connect, ThinQ2)
│   ├── 03-arquitetura-app-android.md  # Arquitetura Kotlin/Compose e melhorias de UX
│   └── captures/                      # Dumps de JSON (Device Profile, respostas de rede)
└── tools/
    └── probe/                         # Ferramenta CLI em Python para sondar a S95TR
        ├── README.md
        ├── requirements.txt
        └── s95tr_probe.py
```

---

## Roadmap

- [x] **Fase 0 — Levantamento Funcional & Repositório**: Captura e catalogação completa das 7 telas do LG ThinQ v5.2.18330 para a LG S95TR; estruturação do repositório e documentação.
- [ ] **Fase 1 — Descoberta de Protocolo (Sondagem na S95TR)**:
  - Executar `tools/probe/s95tr_probe.py` na mesma rede Wi-Fi da soundbar (`L1_IoT`) para verificar portas abertas (TCP `9741`, Cast `8008/8009`, HTTP/UPnP).
  - Validar a API oficial **ThinQ Connect** com PAT para extrair o `Device Profile` JSON da S95TR.
  - Caso algum controle avançado não esteja exposto, mapear payloads exatos do protocolo ThinQ2.
- [ ] **Fase 2 — Protótipo CLI de Controle**: Validar leitura de estado e envio de comandos reais (volume, efeito sonoro, níveis dos 7 canais, EQ, DRC, Neural:X, AV Sync).
- [x] **Fase 3 — App Android Universal (`LG Soundbar Pro`)**:
  - [x] Cliente nativo Temescal TCP `9741` (AES-256-CBC), detecção automática de modelo e canais.
  - [x] Controle principal + Funções circulares + Presets de fábrica e personalizados + Auto-Scan Wi-Fi.
  - [x] Config. Som (`Nível do alto-falante` com Mapa Acústico interativo + `Configurações de tom`) e `Saída de som`.
- [ ] **Fase 4 — Recursos Avançados, Codec Detalhado, Wi-Fi & Configurações**:
  - [ ] **Detecção detalhada de Codec e Canais de Áudio**: distinguir AC-3, E-AC-3 (DD+), TrueHD, Dolby Atmos, DTS, DTS-HD MA, DTS:X e contagem de canais (2.0, 5.1, 7.1, etc.) conforme telemetria disponível na soundbar/fonte.
  - [ ] **Tela de Configurações do Dispositivo & Wi-Fi**:
    - Informações do dispositivo (modelo, IPv4/IPv6, MAC, canal e banda Wi-Fi `i_wifi_ch`/`i_wifi_bw`, firmware).
    - Alterar apelido da soundbar (`s_user_name`), brilho do display (`i_back_light`), feedback de voz (`b_voice_feedback`), LG WOWCAST (`i_wow_mode`), Spotify Connect / Google Cast e gerenciamento de rede Wi-Fi.
  - [ ] **Disparo real de AI Room Calibration** via porta `9741`.
  - [ ] **Quick Settings Tile** (barra de notificações) e **Widget** de tela inicial.
  - [ ] **Ícone dedicado + Build Release otimizado (R8/ProGuard)** assinado.

---

## Como Começar (Fase 1)

Consulte [tools/probe/README.md](tools/probe/README.md) para executar a sondagem inicial contra o IP da sua **LG S95TR** e salvar os resultados em `docs/captures/`.
