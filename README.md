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

## Key Features (v0.8.0)

- **100% Local & Ultra-Fast (`~10–21 ms`)**: Talks directly to your soundbar over Wi-Fi via AES-256-CBC TCP `9741` — zero internet, zero LG cloud, zero Personal Access Token (PAT) required.
- **Universal Auto-Detection**: Automatically identifies your soundbar model (`PRODUCT_INFO`), active inputs (`ai_func_list`), supported DSP Sound Effects (`ai_eq_list`), and physical speaker level groups (`SETTING_VIEW_INFO`).
- **Wi-Fi Auto-Scan**: Built-in parallel subnet scanner discovers LG Soundbars on your local Wi-Fi automatically — no manual IP typing required.
- **Interactive Acoustic Speaker Map**: Top-down visual room layout where tapping any speaker highlights and scrolls straight to its slider (distinctly separating front Atmos L/R height drivers from the center up-firing voice driver and side surround drivers).
- **1-Tap Presets & Custom Macros**: Includes factory presets (*Cinema Atmos*, *Night/Madrugada*, *Music Punch*, *Flat 0 dB*) plus **Save Current State as Custom Preset** (persisted locally).
- **Streamlined 3-Tab Dark UI**:
  - **Control**: Live audio codec badge, Power, Volume (`-`/`+`/Slider/Mute), circular tactile **Functions/Inputs** buttons, 8 DSP Sound Effects, 1-Tap Presets, Night Mode, and live Room Calibration status.
  - **Sound Settings**: Side-by-side **Speaker Levels** (with Interactive Map + 1-tap `Reset 0 dB`) and **Tone Settings** (3-band EQ: Treble, Mid, Bass + `Reset EQ`).
  - **Sound Output**: DRC (Dolby), Neural:X (DTS), Dialog Control (`0–6`, DTS:X), Auto Volume, AV Sync (`0–300 ms`), Surround Sound, and Auto Power.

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
- [ ] **Phase 4 — Advanced Telemetry, Wi-Fi & System Integrations**:
  - [ ] **Detailed Audio Codec & Channel Detection**: Distinguish AC-3, E-AC-3 (DD+), TrueHD, Dolby Atmos, DTS, DTS-HD MA, DTS:X, and channel layout (`2.0`, `5.1`, `7.1`, etc.).
  - [ ] **Device Settings & Wi-Fi Screen**: Live `DIAG_INFO` telemetry (real Subwoofer / Rear L / Rear R connection status, Wi-Fi SSID & signal strength, IPv4/IPv6, MAC), rename device, display dimmer (`i_back_light`), voice feedback, LG WOWCAST, and Wi-Fi management.
  - [ ] **Trigger AI Room Calibration** directly over TCP `9741`.
  - [ ] **Android Quick Settings Tile** & **Home Screen Widget**.
  - [ ] **Custom App Icon + Minified Signed Release APK** (R8/ProGuard, ~3–4 MB).
