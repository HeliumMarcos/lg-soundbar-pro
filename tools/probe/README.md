# Sonda de Descoberta — LG S95TR (`s95tr_probe.py`)

Utilitário leve em Python (sem dependências externas obrigatórias) para executar a **Fase 1 — Descoberta de Protocolo** na sua soundbar **LG S95TR**.

## O que esta sonda verifica

1. **Descoberta SSDP/UPnP na rede local (`--discover`)**: ajuda a localizar dispositivos na rede Wi-Fi caso você ainda não saiba o IP da soundbar.
2. **Scan de portas TCP na S95TR (`--ip <IP>`)**: testa portas relevantes de soundbars LG:
   - `9741`: Protocolo local LG Temescal (`python-temescal` / `lgsb.js`)
   - `8008` / `8009`: Google Cast
   - `7000` / `7100`: AirPlay
   - `80` / `443` / `8080` / `8443` / `49152` / `49153`: Interfaces HTTP / UPnP / SOAP
3. **Consulta à API oficial LG ThinQ Connect (`--thinq-pat <TOKEN>`)**:
   - Lista os dispositivos vinculados à sua conta LG (`GET /devices`).
   - Baixa automaticamente o **Device Profile JSON** (`GET /devices/{id}/profile`) e o **Estado Atual** (`GET /devices/{id}/state`) de cada soundbar/dispositivo encontrado e salva em `docs/captures/`.

---

## Exemplos de Uso (PowerShell / Terminal)

### 1. Testar portas locais da S95TR
```powershell
python tools/probe/s95tr_probe.py --ip 192.168.1.100
```

### 2. Descobrir dispositivos UPnP/SSDP na rede atual
```powershell
python tools/probe/s95tr_probe.py --discover
```

### 3. Consultar API oficial LG ThinQ Connect e salvar Device Profile
```powershell
python tools/probe/s95tr_probe.py --thinq-pat "SEU_PAT_AQUI" --country BR
```

### 4. Executar tudo de uma vez (lendo `.env` na raiz do projeto)
Copie `.env.example` para `.env`, preencha `S95TR_IP` e/ou `THINQ_PAT`, e execute:
```powershell
python tools/probe/s95tr_probe.py --use-env
```
