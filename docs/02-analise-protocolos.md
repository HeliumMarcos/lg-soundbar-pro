# 02 — Análise de Protocolos & Descobertas da Engenharia Reversa (S95TR)

> **RESULTADO DA FASE 1 (VALIDADO AO VIVO EM `192.168.31.95:9741`)**:
> A **LG S95TR** mantém a porta **TCP `9741` (Protocolo Local Temescal)** **100% ABERTA e FUNCIONAL** na rede local (`~41 ms`), expondo **todos os controles vistos nos 7 prints do LG ThinQ** — sem precisar de nuvem, conta LG, internet ou token PAT!

---

## 1. Portas Abertas Confirmadas na LG S95TR

| Porta TCP | Serviço | Status | Latência |
| :---: | :--- | :---: | :---: |
| **`9741`** | **LG Temescal (Protocolo Local Soundbar)** | **ABERTA** | `41.1 ms` |
| `8008` | Google Cast HTTP (`eureka_info`) | ABERTA | `12.7 ms` |
| `8009` | Google Cast TLS | ABERTA | `8.4 ms` |
| `7000` | AirPlay / RTSP | ABERTA | `5.6 ms` |
| `8443` | HTTPS Alt | ABERTA | `2.6 ms` |

---

## 2. Especificação do Protocolo Local Temescal (Validado na S95TR)

- **Transporte**: Socket TCP para `<IP>:9741`.
- **Enquadramento (Framing)**:
  - `1 byte`: `0x10` (marcador de início)
  - `4 bytes`: tamanho do payload criptografado em big-endian (`uint32`)
  - `N bytes`: JSON UTF-8 com padding PKCS7 criptografado em **AES-256-CBC** (chave/IV públicos do `google/python-temescal`).
- **Formato de Leitura (`get`)**: `{"cmd":"get","msg":"<VIEW_NAME>"}`
- **Formato de Escrita (`set`)**: `{"cmd":"set","msg":"<VIEW_NAME>","data":{...}}`
- **Resposta da S95TR**: `{"msg":"<VIEW_NAME>","cmd":"notibyget","data":{...},"result":"ok"}`

---

## 3. Mapa Completo de Campos JSON Descobertos na LG S95TR

### A. `SPK_LIST_VIEW_INFO` (Dashboard, Volume, Power e Codec Ativo)
| Campo JSON | Tipo | Valor Observado | Significado na UI |
| :--- | :--- | :--- | :--- |
| `i_vol` | `int` | `18` (`0..100`) | Volume atual |
| `b_mute` | `bool` | `false` | Mudo |
| `b_powerstatus` | `bool` | `true` | Ligada / Standby |
| `i_curr_func` | `int` | `20` | Entrada ativa (`20` = HDMI eARC/ARC) |
| `s_audio_source` | `string` | `" PCM "` | Codec ativo em tempo real (`DOLBY AUDIO`, `PCM`, etc.) |
| `s_user_name` | `string` | `"LG S95TR Soundbar"` | Apelido do dispositivo |
| `b_wow_connect` | `bool` | `false` | Conexão LG WOWCAST |
| `i_calibration_status` | `int` | `3` | Status da Room Calibration |

### B. `EQ_VIEW_INFO` (Efeitos Sonoros + Configurações de Tom)
> **DESCOBERTA CRÍTICA DE OFFSET**: Os campos de ganho (`i_bass`, `i_middle`, `i_treble`) usam **índice base 0**!
> Fórmula: `valor_dB = valor_bruto + min` (e ao enviar: `valor_bruto = valor_dB - min`).
> Exemplo: com `min = -6` e `max = +6`, **`0 dB` corresponde ao valor bruto `6`**.

| Campo JSON | Tipo | Faixa Bruta | Faixa em dB | Significado |
| :--- | :--- | :---: | :---: | :--- |
| `i_curr_eq` | `int` | Enum (`ai_eq_list`) | — | Efeito sonoro ativo (`7` = Cinema) |
| `i_treble` | `int` | `0..12` | `-6..+6 dB` | Agudos |
| `i_middle` | `int` | `0..12` | `-6..+6 dB` | Médio |
| `i_bass` | `int` | `0..12` | `-6..+6 dB` | Grave |

#### Tabela de Efeitos Sonoros (`ai_eq_list` da S95TR)
| ID (`i_curr_eq`) | Nome no LG ThinQ |
| :---: | :--- |
| `19` | `AI Sound Pro` |
| `0` | `Standard` |
| `7` | `Cinema` *(validado ao vivo)* |
| `26` | `Clear Voice Pro` |
| `21` | `Sports` |
| `6` | `Music` |
| `22` | `Game` |
| `14` | `Bass Blast` |

### C. `SETTING_VIEW_INFO` (Os 7 Canais de Alto-falante + Saída de Som + Modo Noturno)
> **MESMA REGRA DE OFFSET**: Todos os 7 canais usam **índice base 0** (`valor_bruto = valor_dB - min`).
> - Para o Subwoofer (`-15..+6 dB`): **`0 dB` = `15`** (`-15 dB` = `0`, `+6 dB` = `21`).
> - Para os outros 6 canais (`-6..+6 dB`): **`0 dB` = `6`** (`-6 dB` = `0`, `+6 dB` = `12`).

| Campo JSON | Tipo | Faixa Bruta | Faixa Real | Controle na UI |
| :--- | :--- | :---: | :---: | :--- |
| `i_woofer_level` | `int` | `0..21` | `-15..+6 dB` | Nível do subwoofer |
| `i_center_level` | `int` | `0..12` | `-6..+6 dB` | Nível do alto-falante central |
| `i_top_level` | `int` | `0..12` | `-6..+6 dB` | Nível do alto-falante superior |
| `i_side_level` | `int` | `0..12` | `-6..+6 dB` | Nível de alto-falante lateral |
| `i_rear_level` | `int` | `0..12` | `-6..+6 dB` | Nível do alto-falante traseiro |
| `i_rear_top_level` | `int` | `0..12` | `-6..+6 dB` | Nível do alto-falante superior traseiro |
| `i_rear_side_level` | `int` | `0..12` | `-6..+6 dB` | Nível do alto-falante lateral traseiro |
| `b_night_time` | `bool` | `true`/`false` | ON/OFF | Modo noturno |
| `b_drc` | `bool` | `true`/`false` | ON/OFF | Dynamic Range Control (DRC) |
| `b_neuralx` | `bool` | `true`/`false` | ON/OFF | Neural:X |
| `b_enable_dialog` | `bool` | `true`/`false` | Read-only | Indica se Dialog Control está disponível (DTS:X) |
| `i_dialog_level` | `int` | `0..6` | `0..6` | Dialog Control |
| `b_auto_vol` | `bool` | `true`/`false` | ON/OFF | Ativação/Desativação automática do volume |
| `i_av_sync` | `int` | `0..300` | `0..300 ms` | AV Sync |
| `b_rear` | `bool` | `true`/`false` | ON/OFF | Configuração do som surround |
| `b_auto_power` | `bool` | `true`/`false` | ON/OFF | Auto Power (em Outros ajustes) |
| `i_back_light` | `int` | `0..2` | — | Brilho do display frontal |
| `i_wow_mode` | `int` | `0..N` | — | Modo LG WOWCAST |

### D. `FUNC_VIEW_INFO` (Entradas / Funções)
- `ai_func_list`: `[15, 1, 0, 6, 19]` → `Optical/HDMI ARC (15)`, `Bluetooth (1)`, `Wi-Fi (0)`, `HDMI (6)`, `USB (19)`.

---

## 4. Decisão Arquitetural Confirmada

Com a porta **TCP `9741`** aberta e expondo **100% dos controles**, e após testar a **API oficial LG ThinQ Connect** (`https://api-aic.lgthinq.com`, `country=BR`) com PAT válido e confirmar que ela retorna **`0 dispositivos`** para a S95TR (a API ThinQ Connect atual não expõe soundbars na conta), fica definitivamente confirmado:

- **Transporte definitivo do APK Android**: **100% Local via Temescal TCP `9741`**.
- **Vantagens**: zero dependência de nuvem/PAT/login LG, latência média `~41 ms` e controle integral de todos os 7 canais 9.1.5, EQ 3 bandas, Saída de Som e Efeitos Sonoros.
- **Descompilação do APK LG ThinQ**: **desnecessária**, pois a própria S95TR já entrega o esquema completo ao vivo pela porta `9741`.
