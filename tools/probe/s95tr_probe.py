#!/usr/bin/env python3
"""
Sonda de Descoberta para LG S95TR Soundbar (Fase 1 - Engenharia Reversa).

Verifica:
  1. Portas TCP locais da soundbar (incluindo porta 9741 do protocolo Temescal).
  2. Descoberta SSDP/UPnP na rede local (opcional).
  3. Consulta à API oficial LG ThinQ Connect (GET /devices, /profile, /state)
     e gravação dos resultados JSON em docs/captures/.

Uso:
  python tools/probe/s95tr_probe.py --ip 192.168.1.100
  python tools/probe/s95tr_probe.py --discover
  python tools/probe/s95tr_probe.py --thinq-pat SEU_PAT --country BR
  python tools/probe/s95tr_probe.py --use-env
"""

from __future__ import annotations

import argparse
import json
import os
import socket
import sys
import time
import urllib.error
import urllib.request
import uuid
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

REPO_ROOT = Path(__file__).resolve().parents[2]
CAPTURES_DIR = REPO_ROOT / "docs" / "captures"
ENV_FILE = REPO_ROOT / ".env"

DEFAULT_THINQ_API_KEY = "v6GFvkweNo7DK7yD3ylIZ9w52aKBU0eJ7wLXkSR3"

# Portas de interesse para soundbars LG (Temescal, Cast, AirPlay, UPnP, HTTP)
TARGET_PORTS: list[tuple[int, str]] = [
    (9741, "LG Temescal (Protocolo Local Soundbar)"),
    (8008, "Google Cast HTTP (Eureka Info)"),
    (8009, "Google Cast TLS"),
    (7000, "AirPlay / RTSP"),
    (7100, "AirPlay 2"),
    (80, "HTTP"),
    (443, "HTTPS"),
    (8080, "HTTP Alt"),
    (8443, "HTTPS Alt"),
    (49152, "UPnP / DLNA"),
    (49153, "UPnP / DLNA Alt"),
]

# Base URLs da API oficial LG ThinQ Connect por região
THINQ_BASE_URLS = {
    "APAC": "https://api-kic.lgthinq.com",
    "EU": "https://api-eic.lgthinq.com",
    "AMERICAS": "https://api-aic.lgthinq.com",
}

AMERICAS_COUNTRIES = {"BR", "US", "CA", "MX", "AR", "CL", "CO", "PE"}
EU_COUNTRIES = {"DE", "FR", "GB", "UK", "IT", "ES", "PT", "NL", "PL", "SE"}


def load_dotenv(path: Path) -> dict[str, str]:
    values: dict[str, str] = {}
    if not path.exists():
        return values
    for raw_line in path.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, val = line.split("=", 1)
        values[key.strip()] = val.strip().strip('"').strip("'")
    return values


def probe_tcp_ports(ip: str, timeout: float = 1.5) -> dict[str, Any]:
    print(f"\n[1/3] Sondando portas TCP em {ip} (timeout={timeout}s)...")
    results: list[dict[str, Any]] = []

    for port, label in TARGET_PORTS:
        started = time.perf_counter()
        is_open = False
        err_msg = ""
        try:
            with socket.create_connection((ip, port), timeout=timeout):
                is_open = True
        except OSError as exc:
            err_msg = str(exc)
        elapsed_ms = round((time.perf_counter() - started) * 1000, 1)

        status = "ABERTA" if is_open else "fechada"
        marker = "[OK]" if is_open else "[--]"
        print(f"  {marker} TCP {port:<5} | {status:<7} | {elapsed_ms:>6} ms | {label}")
        results.append(
            {
                "port": port,
                "label": label,
                "open": is_open,
                "latency_ms": elapsed_ms,
                "error": "" if is_open else err_msg,
            }
        )

    cast_info = None
    if any(r["port"] == 8008 and r["open"] for r in results):
        cast_info = fetch_cast_eureka_info(ip)

    return {"ip": ip, "ports": results, "cast_eureka_info": cast_info}


def fetch_cast_eureka_info(ip: str) -> dict[str, Any] | None:
    url = f"http://{ip}:8008/setup/eureka_info"
    print(f"  [*] Porta 8008 aberta — consultando {url}...")
    try:
        req = urllib.request.Request(url, headers={"Accept": "application/json"})
        with urllib.request.urlopen(req, timeout=3) as resp:
            data = json.loads(resp.read().decode("utf-8", errors="replace"))
            name = data.get("name", "desconhecido")
            build = data.get("cast_build_revision", "desconhecido")
            print(f"      -> Nome Cast: {name} | Build: {build}")
            return {
                "name": name,
                "cast_build_revision": build,
                "device_model": data.get("detail", {}).get("model_name"),
                "manufacturer": data.get("detail", {}).get("manufacturer"),
            }
    except Exception as exc:
        print(f"      -> Não foi possível ler eureka_info: {exc}")
        return None


def discover_ssdp(timeout: float = 3.0) -> list[dict[str, str]]:
    print(f"\n[2/3] Enviando descoberta SSDP/UPnP na rede local ({timeout}s)...")
    msg = "\r\n".join(
        [
            "M-SEARCH * HTTP/1.1",
            "HOST: 239.255.255.250:1900",
            'MAN: "ssdp:discover"',
            "MX: 2",
            "ST: ssdp:all",
            "",
            "",
        ]
    ).encode("utf-8")

    found: dict[str, dict[str, str]] = {}
    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM, socket.IPPROTO_UDP)
    sock.settimeout(timeout)
    try:
        sock.sendto(msg, ("239.255.255.250", 1900))
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            try:
                data, addr = sock.recvfrom(4096)
            except socket.timeout:
                break
            text = data.decode("utf-8", errors="replace")
            headers: dict[str, str] = {"source_ip": addr[0]}
            for line in text.splitlines()[1:]:
                if ":" in line:
                    k, v = line.split(":", 1)
                    headers[k.strip().lower()] = v.strip()
            key = f"{addr[0]}|{headers.get('location', headers.get('usn', ''))}"
            if key not in found:
                found[key] = headers
    finally:
        sock.close()

    devices = list(found.values())
    print(f"  [*] {len(devices)} resposta(s) SSDP recebida(s).")
    for d in devices:
        server = d.get("server", "")
        loc = d.get("location", "")
        tag = " <-- PROVÁVEL LG" if "lg" in (server + loc).lower() else ""
        print(f"      - {d['source_ip']:<15} | {server[:50]} | {loc}{tag}")
    return devices


def get_thinq_base_url(country: str) -> str:
    c = country.upper()
    if c in AMERICAS_COUNTRIES:
        return THINQ_BASE_URLS["AMERICAS"]
    if c in EU_COUNTRIES:
        return THINQ_BASE_URLS["EU"]
    return THINQ_BASE_URLS["APAC"]


def thinq_request(
    base_url: str,
    path: str,
    pat: str,
    country: str,
    client_id: str,
    api_key: str,
) -> dict[str, Any]:
    url = f"{base_url}{path}"
    headers = {
        "Authorization": f"Bearer {pat}",
        "x-message-id": uuid.uuid4().hex[:22],
        "x-country": country.upper(),
        "x-client-id": client_id,
        "x-api-key": api_key,
        "Accept": "application/json",
    }
    req = urllib.request.Request(url, headers=headers, method="GET")
    with urllib.request.urlopen(req, timeout=15) as resp:
        return json.loads(resp.read().decode("utf-8"))


def probe_thinq_connect(pat: str, country: str, api_key: str) -> dict[str, Any]:
    base_url = get_thinq_base_url(country)
    client_id = f"s95tr-probe-{uuid.uuid4().hex[:12]}"
    print(f"\n[3/3] Consultando LG ThinQ Connect API ({base_url}, country={country})...")

    summary: dict[str, Any] = {
        "base_url": base_url,
        "country": country.upper(),
        "devices": [],
        "errors": [],
    }

    try:
        devices_resp = thinq_request(base_url, "/devices", pat, country, client_id, api_key)
    except urllib.error.HTTPError as exc:
        body = exc.read().decode("utf-8", errors="replace")
        msg = f"HTTP {exc.code} em /devices: {body}"
        print(f"  [ERRO] {msg}")
        summary["errors"].append(msg)
        return summary
    except Exception as exc:
        msg = f"Falha em /devices: {exc}"
        print(f"  [ERRO] {msg}")
        summary["errors"].append(msg)
        return summary

    raw_devices = devices_resp.get("response", [])
    print(f"  [OK] {len(raw_devices)} dispositivo(s) encontrado(s) na conta.")

    for dev in raw_devices:
        dev_id = dev.get("deviceId", "")
        info = dev.get("deviceInfo", {})
        alias = info.get("alias", "sem-nome")
        dev_type = info.get("deviceType", "desconhecido")
        model = info.get("modelName", "desconhecido")
        print(f"      - {alias} | tipo={dev_type} | modelo={model} | id={dev_id[:8]}...")

        entry: dict[str, Any] = {
            "deviceId": dev_id,
            "alias": alias,
            "deviceType": dev_type,
            "modelName": model,
            "profile": None,
            "state": None,
        }

        for endpoint_name, path in [
            ("profile", f"/devices/{dev_id}/profile"),
            ("state", f"/devices/{dev_id}/state"),
        ]:
            try:
                entry[endpoint_name] = thinq_request(
                    base_url, path, pat, country, client_id, api_key
                )
            except Exception as exc:
                entry[f"{endpoint_name}_error"] = str(exc)

        summary["devices"].append(entry)

    return summary


def save_report(report: dict[str, Any]) -> Path:
    CAPTURES_DIR.mkdir(parents=True, exist_ok=True)
    ts = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")
    out_path = CAPTURES_DIR / f"probe_{ts}.json"
    out_path.write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")
    return out_path


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Sonda de engenharia reversa para LG S95TR Soundbar (Rede Local + ThinQ Connect)."
    )
    parser.add_argument("--ip", help="IP local da LG S95TR (ex.: 192.168.1.100)")
    parser.add_argument("--discover", action="store_true", help="Executa descoberta SSDP/UPnP na LAN")
    parser.add_argument("--thinq-pat", help="Personal Access Token (PAT) da LG ThinQ Connect")
    parser.add_argument("--country", default="BR", help="Código do país ISO-2 (padrão: BR)")
    parser.add_argument("--api-key", default=DEFAULT_THINQ_API_KEY, help="x-api-key ThinQ Connect")
    parser.add_argument("--use-env", action="store_true", help="Carrega S95TR_IP e THINQ_PAT do arquivo .env")
    args = parser.parse_args()

    if args.use_env:
        env = load_dotenv(ENV_FILE)
        args.ip = args.ip or env.get("S95TR_IP") or None
        args.thinq_pat = args.thinq_pat or env.get("THINQ_PAT") or None
        args.country = env.get("THINQ_COUNTRY") or args.country
        args.api_key = env.get("THINQ_API_KEY") or args.api_key

    if not any([args.ip, args.discover, args.thinq_pat]):
        parser.print_help()
        print("\nInforme pelo menos --ip, --discover, --thinq-pat ou --use-env.")
        return 1

    report: dict[str, Any] = {
        "timestamp_utc": datetime.now(timezone.utc).isoformat(),
        "target_model": "LG S95TR",
        "local_probe": None,
        "ssdp_discovery": None,
        "thinq_connect": None,
    }

    if args.ip:
        report["local_probe"] = probe_tcp_ports(args.ip)

    if args.discover:
        report["ssdp_discovery"] = discover_ssdp()

    if args.thinq_pat:
        report["thinq_connect"] = probe_thinq_connect(args.thinq_pat, args.country, args.api_key)

    out_path = save_report(report)
    print(f"\n[CONCLUÍDO] Relatório salvo em: {out_path}")

    if report["local_probe"]:
        port_9741 = next((p for p in report["local_probe"]["ports"] if p["port"] == 9741), None)
        if port_9741 and port_9741["open"]:
            print("-> ÓTIMA NOTÍCIA: Porta TCP 9741 está ABERTA! Podemos testar o protocolo local Temescal.")
        else:
            print("-> Porta TCP 9741 está FECHADA. Vamos priorizar a API ThinQ Connect / ThinQ2.")

    return 0


if __name__ == "__main__":
    sys.exit(main())
