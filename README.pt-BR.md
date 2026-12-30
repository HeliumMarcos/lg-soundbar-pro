<div align="center">

# LG Soundbar Pro

**Aplicativo Android rápido, leve e 100% local para Soundbars Wi-Fi da LG (TCP 9741 / Temescal) — sem nuvem, sem login LG e com latência de ~10–21 ms.**

🇺🇸 **[English](README.md)** | 🇧🇷 **Português (Brasil)**

![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Protocol](https://img.shields.io/badge/Protocolo-Local%20TCP%209741-4F5FD8)
![Cloud](https://img.shields.io/badge/Nuvem-Zero%20Depend%C3%AAncia-34D399)

</div>

---

## Por que criar o LG Soundbar Pro?

O aplicativo oficial **LG ThinQ** ocupa mais de **600 MB**, exige login na nuvem da LG e espalha os controles mais usados da soundbar em vários submenus lentos.

O **LG Soundbar Pro** é um aplicativo Android nativo de código aberto (**Kotlin + Jetpack Compose**) desenvolvido para substituir e **melhorar drasticamente** a experiência de controle de **qualquer Soundbar Wi-Fi da LG** compatível com o protocolo local **Temescal (TCP `9741`)** — como **S95TR**, **S95QR**, **S90QY/TR**, **SC9S**, **SG10TY**, linhas **SP/SN/SL/SK** e outras.

---

## Principais Recursos (v0.8.0)

- **100% Local e Instantâneo (`~10–21 ms`)**: Comunicação direta na rede Wi-Fi via socket TCP `9741` com criptografia AES-256-CBC — sem internet, sem servidores da LG e sem token PAT.
- **Detecção Automática Universal**: Reconhece automaticamente o modelo da soundbar (`PRODUCT_INFO`), entradas disponíveis (`ai_func_list`), modos de Efeito Sonoro (`ai_eq_list`) e os grupos de canais físicos suportados (`SETTING_VIEW_INFO`).
- **Auto-Scan na Rede Wi-Fi**: Busca paralela automática na sub-rede local para localizar qualquer soundbar LG sem precisar digitar o IP manualmente.
- **Mapa Acústico Interativo**: Diagrama top-down clicável — toque em qualquer alto-falante no mapa para destacar e rolar automaticamente até o slider correspondente (distinguindo claramente os drivers Atmos superiores E/D, o central superior de voz e os surround laterais).
- **Presets de 1 Toque (Fábrica + Personalizados)**: Inclui 4 perfis prontos (*Cinema Atmos*, *Madrugada*, *Música Punch*, *Flat 0 dB*) + botão **"Salvar atual"** para criar e gerenciar seus próprios presets localmente.
- **Interface Escura em 3 Abas**:
  - **Controle**: Badge do codec ativo, Power, Volume (`-`/`+`/Slider/Mudo), botões circulares de **Funções**, 8 Efeitos Sonoros, Presets 1 Toque, Modo Noturno e status do Room Calibration.
  - **Config. Som**: Sub-abas lado a lado de **Nível do alto-falante** (com Mapa Acústico clicável + `Zerar 0 dB`) e **Configurações de tom** (EQ 3 bandas: Agudos, Médio, Grave + `Zerar EQ`).
  - **Saída de som**: DRC (Dolby), Neural:X (DTS), Dialog Control (`0–6`, DTS:X), Auto Volume, AV Sync (`0–300 ms`), Som Surround e Auto Power.

---

## Estrutura do Repositório

```text
lg-soundbar-pro/
├── README.md                          # Documentação principal em Inglês
├── README.pt-BR.md                    # Documentação completa em Português (Brasil)
├── CHANGELOG.md                       # Registro detalhado de cada passo e versão
├── android/                           # Projeto Android nativo (Kotlin + Jetpack Compose + Gradle 9)
├── assets/screenshots/                # Prints de referência do LG ThinQ v5.2.18330
├── docs/
│   ├── 01-engenharia-reversa-ui.md    # Mapeamento completo de telas, controles e faixas
│   ├── 02-analise-protocolos.md       # Especificação do protocolo TCP 9741 e offsets base 0
│   └── 03-arquitetura-app-android.md  # Arquitetura Clean/MVVM do app Android
└── tools/probe/                       # Ferramentas CLI em Python para descoberta e inspeção
    ├── s95tr_probe.py
    └── temescal_inspect.py
```

---

## Como Compilar o APK

Requisitos: **JDK 17–27**, **Android SDK (API 36)**, **Gradle 9.5+**.

1. Configure o caminho do Android SDK em `android/local.properties`:
   ```properties
   sdk.dir=C\:\\Users\\<SEU_USUARIO>\\AppData\\Local\\Android\\Sdk
   ```
2. Compile o APK de debug:
   ```powershell
   cd android
   gradle assembleDebug
   ```
3. Instale `android/app/build/outputs/apk/debug/app-debug.apk` no seu Android conectado à mesma rede Wi-Fi da soundbar.

---

## Roadmap

- [x] **Fases 0 e 1 — Engenharia Reversa & Validação de Protocolo**: Mapeamento das telas do LG ThinQ e validação ao vivo da porta TCP `9741` (`SPK_LIST_VIEW_INFO`, `EQ_VIEW_INFO`, `FUNC_VIEW_INFO`, `SETTING_VIEW_INFO`, `PRODUCT_INFO`, `DIAG_INFO`) + descoberta dos offsets base 0 em dB.
- [x] **Fases 2 e 3 — App Android Universal (`v0.3.0` → `v0.8.0`)**: App nativo Kotlin/Compose, detecção automática de modelo/canais, Auto-Scan Wi-Fi, Presets personalizados, Mapa Acústico clicável e abas dedicadas.
- [ ] **Fase 4 — Recursos Avançados, Codec Detalhado, Wi-Fi & Configurações**:
  - [ ] **Detecção detalhada de Codec e Canais de Áudio**: distinguir AC-3, E-AC-3 (DD+), TrueHD, Dolby Atmos, DTS, DTS-HD MA, DTS:X e contagem de canais (`2.0`, `5.1`, `7.1`, etc.).
  - [ ] **Tela de Configurações do Dispositivo & Wi-Fi**: telemetria real do `DIAG_INFO` (conexão Subwoofer / Traseiros E e D, SSID e sinal Wi-Fi `i_rssi`, IPv4/IPv6, MAC), alterar apelido (`s_user_name`), brilho do display (`i_back_light`), feedback de voz, LG WOWCAST e gerenciamento de rede Wi-Fi.
  - [ ] **Disparo real de AI Room Calibration** diretamente pela porta `9741`.
  - [ ] **Quick Settings Tile** (barra de notificações) e **Widget** de tela inicial.
  - [ ] **Ícone próprio + Build Release otimizado (R8/ProGuard)** assinado (~3–4 MB).
