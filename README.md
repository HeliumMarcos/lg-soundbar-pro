<div align="center">

# LG Soundbar Pro

**Fast, lightweight, 100% local Android controller for LG Wi-Fi Soundbars (TCP 9741 / Temescal) — no cloud, no LG account, ~10–21 ms latency.**

🇺🇸 **English** | 🇧🇷 **[Português (Brasil)](README.pt-BR.md)**

![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Protocol](https://img.shields.io/badge/Protocol-Local%20TCP%209741-4F5FD8)
![Cloud](https://img.shields.io/badge/Cloud%20Required-None-34D399)

</div>

---

## Why LG Soundbar Pro?

The official **LG ThinQ** app takes **600+ MB**, requires cloud login, and buries everyday soundbar controls across slow nested menus.

**LG Soundbar Pro** is an open-source, native Android app (**Kotlin + Jetpack Compose**) built to replace and dramatically improve that experience for **any LG Wi-Fi Soundbar** supporting the local **Temescal (TCP `9741`)** protocol (such as **S95TR**, **S95QR**, **S90QY/TR**, **SC9S**, **SG10TY**, **SP/SN/SL/SK** series, and more).

---

## Key Features (v1.0.0)

- **100% Local & Ultra-Fast (`~10–24 ms`)**: Talks directly to your soundbar over Wi-Fi via AES-256-CBC TCP `9741` — zero internet, zero LG cloud, zero Personal Access Token (PAT) required.
- **Universal Auto-Detection**: Automatically identifies your soundbar model (`PRODUCT_INFO`), active inputs (`ai_func_list`), supported DSP Sound Effects (`ai_eq_list`), and physical speaker level groups (`SETTING_VIEW_INFO`).
- **Wi-Fi Auto-Scan & Auto-Reconnect**: Built-in parallel subnet scanner discovers LG Soundbars automatically, with `ON_RESUME` auto-reconnection.
- **Audiophile Interactive Acoustic Map**: Top-down visual room layout with directional acoustic waves — tap any speaker (including Front L/R reference) to highlight and jump straight to its slider, distinctly separating front Atmos L/R (`③`), center up-firing voice (`④`), and side surrounds (`⑤`).
- **Detailed Audio Codec & Stream Inspector**: Classifies Dolby Atmos, TrueHD, DD+ (E-AC-3), Dolby Digital (AC-3), DTS:X, DTS-HD MA, and PCM with a live tap-to-inspect raw stream popup.
- **1-Tap Presets & Custom Macros**: Factory presets + **Save Current State as Custom Preset** persisted locally.
- **Android System Integrations**: Native **Quick Settings Tile** (*Modo Noturno LG*) + **4×1 Home Screen Widget** (Vol −/+, Mute, Night Mode, Power) + custom adaptive vector icon + R8-minified Release APK.
- **Streamlined 4-Tab Dark UI**: **Control** | **Sound** (Speaker Levels + Tone EQ side-by-side) | **Output** (DRC, Neural:X, Dialog Control, Auto Volume, AV Sync, Surround, Auto Power) | **Settings** (Rename, Display Dimmer, Voice Feedback, Wi-Fi & `DIAG_INFO` hardware telemetry).

---

## Repository Structure

```text
lg-soundbar-pro/
├── README.md                          # English overview & roadmap
├── README.pt-BR.md                    # Portuguese (Brazil) overview & roadmap
├── CHANGELOG.md                       # Detailed step-by-step version history
├── android/                           # Native Android app (Kotlin + Jetpack Compose + Gradle 9)
├── assets/screenshots/                # LG ThinQ v5.2.18330 reference screenshots
├── docs/
│   ├── 01-engenharia-reversa-ui.md    # Complete UI & feature reverse-engineering map
│   ├── 02-analise-protocolos.md       # Live TCP 9741 protocol & 0-based dB offset spec
│   └── 03-arquitetura-app-android.md  # Android Clean/MVVM architecture
└── tools/probe/                       # Python CLI tools for LAN discovery & TCP 9741 inspection
    ├── s95tr_probe.py
    └── temescal_inspect.py
```

---

## Building the Android APK

Requirements: **JDK 17–27**, **Android SDK (API 36)**, **Gradle 9.5+**.

1. Configure your local SDK path in `android/local.properties`:
   ```properties
   sdk.dir=C\:\\Users\\<YOUR_USER>\\AppData\\Local\\Android\\Sdk
   ```
2. Build the debug APK:
   ```bash
   cd android
   gradle assembleDebug
   ```
3. Install `android/app/build/outputs/apk/debug/app-debug.apk` on your Android phone connected to the same Wi-Fi network as your LG Soundbar.

---

## Roadmap

- [x] **Phase 0–1 — Reverse Engineering & Protocol Validation**: Mapped all LG ThinQ controls and validated live TCP `9741` payloads (`SPK_LIST_VIEW_INFO`, `EQ_VIEW_INFO`, `FUNC_VIEW_INFO`, `SETTING_VIEW_INFO`, `PRODUCT_INFO`, `DIAG_INFO`) including 0-based dB offsets.
- [x] **Phase 2–3 — Universal Android App (`v0.3.0` → `v0.8.0`)**: Native Kotlin/Compose app, auto-model/channel detection, Wi-Fi Auto-Scan, custom 1-tap presets, clickable Interactive Acoustic Map, and split Sound/Tone & Sound Output tabs.
- [x] **Phase 4 — Advanced Telemetry, Wi-Fi & System Integrations (`v0.9.0` → `v1.0.0`)**:
  - [x] **Audio Codec & Channel Parser + Live Stream Inspector** (Dolby Atmos / TrueHD / E-AC-3 / AC-3 / DTS:X / PCM).
  - [x] **Device Settings & Wi-Fi Tab** (`DIAG_INFO` wireless hardware diagnostics, Wi-Fi SSID/RSSI/Channel, IPv4/MAC, Rename, Display Dimmer, Voice Feedback, WOWCAST, Auto-Reconnect).
  - [x] **Android Quick Settings Tile** & **4×1 Home Screen Widget**.
  - [x] **Custom Adaptive Vector Icon + R8-Minified Release APK**.
  - [ ] **Live Capture Refinements (optional, requires active playback/calibration)**: Fine-tune AC-3 vs E-AC-3 raw strings if firmware differentiates them, and capture the exact trigger command for **AI Room Calibration**.
