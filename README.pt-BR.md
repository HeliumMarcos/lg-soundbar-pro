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

## Principais Recursos (v1.0.0)

- **100% Local e Instantâneo (`~10–24 ms`)**: Comunicação direta na rede Wi-Fi via socket TCP `9741` com criptografia AES-256-CBC — sem internet, sem servidores da LG e sem token PAT.
- **Detecção Automática Universal**: Reconhece automaticamente o modelo da soundbar (`PRODUCT_INFO`), entradas disponíveis (`ai_func_list`), modos de Efeito Sonoro (`ai_eq_list`) e os grupos de canais físicos suportados (`SETTING_VIEW_INFO`).
- **Auto-Scan Wi-Fi & Reconexão Automática**: Busca paralela automática na sub-rede local + reconexão automática ao retornar ao app (`ON_RESUME`).
- **Mapa Acústico Audiophile Interativo**: Diagrama top-down clicável com ondas acústicas direcionais — toque em qualquer alto-falante (incluindo Frontais E/D de referência) para destacar e rolar até o slider, distinguindo Atmos E/D (`③`), central superior de voz (`④`) e surround laterais (`⑤`).
- **Detecção de Codec & Inspetor de Stream ao Vivo**: Classifica Dolby Atmos, TrueHD, DD+ (E-AC-3), Dolby Digital (AC-3), DTS:X, DTS-HD MA e PCM, com popup de telemetria bruta ao tocar no badge.
- **Presets de 1 Toque (Fábrica + Personalizados)**: Perfis prontos + botão **"Salvar atual"** para criar seus próprios presets localmente.
- **Integrações Nativas Android**: **Quick Settings Tile** (*Modo Noturno LG*) + **Widget 4×1** na tela inicial (Vol −/+, Mudo, Noturno, Power) + ícone vetorial adaptativo próprio + APK Release otimizado com R8.
- **Interface Escura em 4 Abas**: **Controle** | **Som** (Nível do alto-falante + Configurações de tom lado a lado) | **Saída** (DRC, Neural:X, Dialog Control, Auto Volume, AV Sync, Surround, Auto Power) | **Ajustes** (Renomear, Brilho do Display, Feedback de Voz, Wi-Fi e Diagnóstico `DIAG_INFO`).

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
- [x] **Fase 4 — Recursos Avançados, Wi-Fi & Integrações Android (`v0.9.0` → `v1.0.0`)**:
  - [x] **Parser de Codec/Canais + Inspetor de Stream ao Vivo** (Dolby Atmos / TrueHD / E-AC-3 / AC-3 / DTS:X / PCM).
  - [x] **Tela de Ajustes & Wi-Fi** (telemetria real `DIAG_INFO`, SSID/Sinal/Canal Wi-Fi, IPv4/MAC, Renomear, Brilho do Display, Feedback de Voz, WOWCAST e Auto-Reconexão).
  - [x] **Quick Settings Tile** (barra de notificações) e **Widget 4×1** de tela inicial.
  - [x] **Ícone vetorial próprio + Build Release otimizado (R8/ProGuard)**.
  - [ ] **Refinamentos Ao Vivo (opcional, depende de reprodução/calibração ativa)**: validar strings brutas AC-3 vs E-AC-3 durante reprodução e capturar o comando exato de disparo do **AI Room Calibration**.
