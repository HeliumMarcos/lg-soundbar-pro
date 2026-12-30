# 01 — Engenharia Reversa Funcional da UI (LG ThinQ v5.2.18330)

Este documento cataloga **todos os elementos, telemetrias, comandos, faixas de valores e regras condicionais** extraídos dos 7 prints oficiais do aplicativo **LG ThinQ** conectado à soundbar **LG S95TR**.

- **Aplicativo de referência**: LG ThinQ — Versão `5.2.18330` (~602 MB de armazenamento)
- **Dispositivo alvo**: `LG S95TR Soundbar` (sistema 9.1.5 canais com subwoofer e caixas traseiras sem fio)
- **Ambiente observado nos prints**: Localização `Minha Casa-Sala de estar` | Rede Wi-Fi `L1_IoT`

---

## Mapa de Telas Catalogadas

| # | Arquivo de Print | Tela no LG ThinQ | Função Principal |
| :-: | :--- | :--- | :--- |
| 01 | `assets/screenshots/01_app_info.jpg` | Informações do app | Versão `5.2.18330`, tamanho e permissões |
| 02 | `assets/screenshots/02_main_dashboard.jpg` | Dashboard da S95TR | Status, volume, entradas, modo noturno e atalhos |
| 03 | `assets/screenshots/03_sound_effects.jpg` | Efeitos sonoros (Bottom Sheet) | Seleção entre 8 modos DSP |
| 04 | `assets/screenshots/04_speaker_levels.jpg` | Configurações do som → Nível do alto-falante | Ajuste de ganho individual de 7 canais |
| 05 | `assets/screenshots/05_sound_output.jpg` | Configurações do som → Saída de som | DRC, Neural:X, Dialog Control, Auto Volume, AV Sync, Surround |
| 06 | `assets/screenshots/06_tone_settings.jpg` | Configurações de tom | Equalizador de 3 bandas (Agudos, Médio, Grave) |
| 07 | `assets/screenshots/07_device_settings.jpg` | Configurações (Engrenagem) | Rede, WOWCAST, Cast, Spotify, informações e reset |

---

## Inventário Detalhado de Estados e Comandos

### 1. Dashboard Principal (`02_main_dashboard.jpg`)

#### Telemetria (Somente Leitura)
| Campo UI | Valor Observado | Tipo Provável | Observações |
| :--- | :--- | :--- | :--- |
| Apelido do dispositivo | `LG S95TR Soundbar` | `String` | Editável em Configurações |
| Status do Subwoofer | `Conectado` (ponto verde) | `Boolean` / `Enum` | Conexão wireless proprietária |
| Status do Alto-falante traseiro | `Conectado` (ponto verde) | `Boolean` / `Enum` | Par traseiro wireless (up+side firing) |
| Formato de Áudio / Codec ativo | `DOLBY AUDIO` | `String` / `Enum` | Exibido abaixo do efeito sonoro; varia conforme fonte (`DOLBY ATMOS`, `DTS:X`, `PCM`, etc.) |

#### Controles Diretos
| Controle UI | Tipo | Faixa / Valores | Observações |
| :--- | :--- | :--- | :--- |
| Energia (Power) | `Toggle / Action` | `ON` / `OFF` | Botão circular superior direito |
| Volume | `Int` + `-` / `+` + Slider | `0` .. `100` (observado: `18`) | Confirmar teto exato (`100` ou `40`) na sonda |
| Mudo (Mute) | `Boolean` | `true` / `false` | Ícone de alto-falante à esquerda do slider |
| Controle remoto da TV | `Action / Subtela` | — | Integração LG TV / compartilhamento de controle |
| Funções (Entrada de áudio) | `Enum` | `Wi-Fi`, `Bluetooth`, `USB`, `Optical/HDMI ARC` (+ seta `>` para entradas adicionais como `HDMI 1` / `HDMI 2`) | Seleção rápida em 4 botões circulares |
| Modo noturno | `Boolean` | `ON` / `OFF` | *"Reduz a intensidade do som durante a madrugada."* |
| Room Calibration | `Action / Fluxo` | — | *"Otimiza o som para se adequar ao espaço."* |
| Amazon Alexa | `Status / Auth` | Botão `Sair` | Vinculação de assistente |
| Manual do usuário | `Link externo` | — | Não prioritário no nosso APK |

---

### 2. Efeitos Sonoros (`03_sound_effects.jpg`)

Seleção exclusiva (`Enum`, 8 opções):

| # | Nome na UI | Descrição no App | Chave Provável (Protocolo) |
| :-: | :--- | :--- | :--- |
| 1 | `AI Sound Pro` | Otimiza automaticamente o som em tempo real com base no conteúdo | `AI_SOUND_PRO` |
| 2 | `Standard` | O som padrão funciona para todo o conteúdo | `STANDARD` |
| 3 | `Cinema` *(selecionado)* | Curta filmes com som surround envolvente | `CINEMA` / `MOVIE` |
| 4 | `Clear Voice Pro` | As vozes ficam mais claras e distintas | `CLEAR_VOICE_PRO` / `CLEAR_VOICE` |
| 5 | `Sports` | Som otimizado para eventos esportivos (estádio) | `SPORTS` |
| 6 | `Music` | Som otimizado para música | `MUSIC` |
| 7 | `Game` | Efeitos sonoros vívidos sincronizados com o jogo | `GAME` |
| 8 | `Bass Blast` | Graves aprimorados com ressonância mais profunda | `BASS_BLAST` / `BASS_BLAST_PLUS` |

---

### 3. Configurações do Som — Aba 1: Nível do Alto-falante (`04_speaker_levels.jpg`)

Todos os 7 canais são controlados por sliders inteiros em passos de `1 dB`:

| # | Canal na UI | ID Interno Sugerido | Mín | Máx | Unidade | Padrão |
| :-: | :--- | :--- | :-: | :-: | :-: | :-: |
| 1 | Nível do subwoofer | `woofer_level` | `-15` | `+6` | `dB` | `0 dB` |
| 2 | Nível do alto-falante central | `center_level` | `-6` | `+6` | `dB` | `0 dB` |
| 3 | Nível do alto-falante superior | `overhead_level` / `top_level` | `-6` | `+6` | `dB` | `0 dB` |
| 4 | Nível de alto-falante lateral | `side_level` | `-6` | `+6` | `dB` | `0 dB` |
| 5 | Nível do alto-falante traseiro | `rear_level` | `-6` | `+6` | `dB` | `0 dB` |
| 6 | Nível do alto-falante superior traseiro | `rear_top_level` | `-6` | `+6` | `dB` | `0 dB` |
| 7 | Nível do alto-falante lateral traseiro | `rear_side_level` | `-6` | `+6` | `dB` | `0 dB` |

> **Insight de Engenharia Reversa**: A S95TR possui **7 canais de trim independentes** (incluindo `Lateral` e `Lateral traseiro`, ausentes em modelos 5.1.2 ou 7.1.4 mais antigos). Isso confirma que o modelo precisa de mapeamento específico para a família **9.1.5**.

---

### 4. Configurações do Som — Aba 2: Saída de Som (`05_sound_output.jpg`)

| # | Controle na UI | Tipo | Faixa / Valores | Regra Condicional Observada |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `Dynamic Range Control(DRC)` | `Boolean` | `ON` / `OFF` | Funciona com áudio **Dolby Digital** (reduz sons altos e amplifica baixos) |
| 2 | `Neural:X` | `Boolean` | `ON` / `OFF` | Funciona com áudio **DTS** (define canal ideal automaticamente) |
| 3 | `Dialog Control` | `Int` (Slider) | `0` .. `6` | **Desabilitado no print** — disponível apenas quando o sinal de entrada for **DTS:X** compatível |
| 4 | `Ativação/Desativação automática do volume` | `Boolean` | `ON` / `OFF` | Auto Volume — evita picos repentinos de volume |
| 5 | `AV Sync` | `Int` (Slider) | `0` .. `300` ms | Atrasa o áudio para sincronizar com o vídeo (verificar passo: 10 ms ou 1 ms) |
| 6 | `Configuração do som surround` | `Boolean` | `ON` / `OFF` | Surround Sound — emite som em todos os alto-falantes conectados (upmix) |

---

### 5. Configurações de Tom (`06_tone_settings.jpg`)

Nota exibida no topo: *"O valor da configuração é aplicado ao efeito sonoro geral."*

| # | Banda na UI | ID Interno Sugerido | Mín | Máx | Unidade | Padrão |
| :-: | :--- | :--- | :-: | :-: | :-: | :-: |
| 1 | `Agudos` | `treble` | `-6` | `+6` | `dB` | `0 dB` |
| 2 | `Médio` | `mid` | `-6` | `+6` | `dB` | `0 dB` |
| 3 | `Grave` | `bass` | `-6` | `+6` | `dB` | `0 dB` |

---

### 6. Configurações Gerais do Dispositivo (`07_device_settings.jpg`)

Itens administrativos (baixa frequência de uso — podem ficar em tela secundária ou opcionais na v1):
- `Editar apelido` (`LG S95TR Soundbar`)
- `Localização` (`Minha Casa-Sala de estar`)
- `Spotify Connect`
- `Configurações do Google Cast`
- `Configurações de compartilhamento do controle remoto da TV`
- `Conecte o LG WOWCAST` (`Automático (recomendado)`)
- `Outros ajustes` *(vale inspecionar futuramente se há Auto Power, Display Brightness/Dimmer ou Tone/Firmware aqui)*
- `Alterar rede` (`L1_IoT`)
- `Informação de dispositivo` *(MAC, IP, versão de firmware)*
- `Inicialização das configurações` (Reset)
- `Excluir dispositivo`

---

## Oportunidades de Melhoria para o Nosso App

1. **Redução drástica de cliques**: No LG ThinQ, ajustar o subwoofer + central + modo noturno exige abrir 2 telas diferentes e rolar listas longas. No nosso app, um layout de **Abas / Cards compactos** deixa Volume, Efeito Sonoro, Modo Noturno e Sliders essenciais acessíveis imediatamente.
2. **Presets (Macros) locais com 1 toque**: O LG ThinQ não permite salvar combinações de níveis de alto-falante + EQ + DRC + Efeito Sonoro. Nosso app pode armazenar perfis locais (ex.: *Filme Atmos*, *Madrugada*, *Música Estéreo*, *Jogos*) e aplicar todos os parâmetros em sequência.
3. **Respeito visual às regras condicionais**: Exibir claramente o codec atual (`DOLBY AUDIO`, `DTS:X`, `PCM`) e habilitar/destacar `Dialog Control`, `DRC` e `Neural:X` de acordo com o sinal ativo.
4. **Botão "Zerar todos os canais (0 dB)"**: Atalho de 1 toque para resetar o mixer de 7 canais ou o EQ de 3 bandas.
