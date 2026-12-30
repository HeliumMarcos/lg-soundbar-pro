# 02 — Análise de Protocolos & Estratégia de Engenharia Reversa

Para controlar a **LG S95TR** a partir do nosso APK Android, precisamos primeiro descobrir **qual canal de comunicação real** a soundbar aceita. Modelos LG mais novos integrados ao ThinQ podem suportar um ou mais dos 3 caminhos abaixo.

---

## Os 3 Caminhos Técnicos Possíveis

### Caminho A — Protocolo Local Temescal (TCP Porta `9741`)
- **Referências Open Source**: `google/python-temescal`, `msloth/lgsb.js`, integração `lg_soundbar` do Home Assistant.
- **Como funciona**:
  - Socket TCP persistente direto para `<IP_DA_S95TR>:9741` na rede local (`L1_IoT`).
  - Payloads JSON encapsulados com cabeçalho binário (byte `0x10` + tamanho de 4 bytes big-endian) e criptografados com **AES-256-CBC** usando chave/IV estáticos conhecidos da comunidade.
  - Mensagens típicas:
    - `SPK_LIST_VIEW_INFO` (status geral, volume, mudo, conexão)
    - `FUNC_VIEW_INFO` (entrada/função ativa)
    - `EQ_VIEW_INFO` (efeito sonoro, bass/mid/treble)
    - `SETTING_VIEW_INFO` (modo noturno, DRC, Neural:X, AV Sync, Auto Volume, Surround, níveis de alto-falantes)
    - `PLAY_INFO` (codec/formato de áudio)
- **Prós**: Latência `< 50 ms`, 100% offline, sem conta/token LG, sem risco de expiração de sessão.
- **Risco na S95TR**: Modelos da linha 2023/2024+ migrados exclusivamente para o ecossistema ThinQ frequentemente **fecham a porta `9741`** ou limitam comandos locais. Precisamos testar primeiro!

---

### Caminho B — API Oficial LG ThinQ Connect (REST + MQTT)
- **Referências Open Source**: `thinq-connect/pythinqconnect`, `thinqconnect-mcp`.
- **Como funciona**:
  - Autenticação via **PAT (Personal Access Token)** gerado no [Portal LG Smart Solution Developer](https://smartsolution.developer.lge.com/).
  - Endpoints REST principais:
    - `GET /devices` — lista dispositivos vinculados à conta LG.
    - `GET /devices/{deviceId}/profile` — retorna o **Device Profile JSON** dinâmico com todos os comandos, enums e faixas aceitos pelo modelo exato.
    - `GET /devices/{deviceId}/state` — retorna o estado atual.
    - `POST /devices/{deviceId}/control` — envia comandos JSON.
  - Eventos em tempo real via MQTT (AWS IoT Core).
- **Prós**: Oficial, documentada, funciona no Wi-Fi e no 4G, não quebra com updates do app.
- **Risco na S95TR**: Nem todos os dispositivos de áudio/soundbars expõem **100% dos controles avançados** (como os 7 níveis individuais de alto-falantes ou AV Sync) na API pública ThinQ Connect — alguns expõem apenas volume/power/input ou não aparecem na lista de tipos suportados. Testaremos isso diretamente na Fase 1.

---

### Caminho C — Protocolo Interno ThinQ2 (Engenharia Reversa do App v5.2.18330)
- **Referências Open Source**: `ollo69/ha-smartthinq-sensors`, `anszom/rethink`, `3735943886/rusthinq`.
- **Como funciona**:
  - É exatamente o protocolo que o app **LG ThinQ v5.2.18330** (dos seus prints) utiliza para conversar com a S95TR — via gateway REST/MQTT da LG ThinQ2 (ou ponte local descoberta via mDNS).
  - Contém **com certeza absoluta** todos os controles visíveis nos 7 prints (os 7 sliders de alto-falante, DRC, Neural:X, Dialog Control, AV Sync, Surround, EQ de 3 bandas, Modo Noturno e codec ativo).
- **Como investigar caso os Caminhos A e B sejam insuficientes**:
  1. **Análise estática do modelo JSON** (inspecionando o esquema/payloads de `DEVICE_SOUNDBAR` / `S95TR` já mapeados pela comunidade ou extraídos do próprio aparelho via API de conta).
  2. **Captura de tráfego em ambiente controlado** (no seu próprio celular/rede de testes) para mapear o JSON exato enviado ao mover cada slider (ex.: mover Subwoofer de `0` para `+1` e registrar a chave JSON exata).

---

## Matriz de Decisão da Fase 1

Vamos executar a sondagem na ordem de menor atrito e melhor performance:

```mermaid
flowchart TD
    A["Iniciar Sonda na S95TR (tools/probe/s95tr_probe.py)"] --> B{"Porta TCP 9741 aberta na LAN?"}
    B -- Sim --> C["Testar handshake Temescal AES-256-CBC"]
    C --> D{"Expõe os 7 canais + EQ + Saída?"}
    D -- Sim --> E["Transporte Primário: Local TCP 9741 (<50ms)"]
    D -- Parcial --> F["Modo Híbrido: Local 9741 + ThinQ API"]
    B -- Não --> G{"ThinQ Connect PAT lista a S95TR?"}
    G -- Sim --> H["Salvar Device Profile JSON em docs/captures/"]
    H --> I{"Expõe todos os controles?"}
    I -- Sim --> J["Transporte Primário: ThinQ Connect Oficial"]
    I -- Parcial --> K["Mapear comandos extras via protocolo ThinQ2"]
    G -- Não --> K
```

---

## Próximos Passos de Validação (Fase 1)

1. Descobrir o **IP local da S95TR** na rede `L1_IoT` (pelo roteador ou pelo menu *Configurações → Informação de dispositivo* no LG ThinQ).
2. Rodar `python tools/probe/s95tr_probe.py --ip <IP_DA_S95TR>` para mapear portas TCP abertas (`9741`, `8008`, `8009`, `8080`, `8443`, `554`, `7000`, `49152` etc.) e serviços SSDP/UPnP.
3. Opcionalmente, gerar um PAT no portal LG Smart Solution e rodar `python tools/probe/s95tr_probe.py --thinq-pat <SEU_PAT> --country BR` para salvar o `Device Profile` em `docs/captures/`.
4. Registrar os resultados reais neste documento e no `CHANGELOG.md` antes de iniciar o código Kotlin do protocolo.
