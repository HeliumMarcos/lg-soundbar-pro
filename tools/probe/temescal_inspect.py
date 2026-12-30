#!/usr/bin/env python3
"""
Inspetor Read-Only do Protocolo Local LG Temescal (TCP 9741) para a LG S95TR.

Envia apenas comandos de leitura ("cmd": "get") para descobrir exatamente quais
campos JSON a LG S95TR expõe localmente (volume, 7 canais de alto-falante, EQ,
DRC, Neural:X, AV Sync, Modo Noturno, codec ativo, etc.) e salva a captura em
docs/captures/.

Uso:
  python tools/probe/temescal_inspect.py --ip 192.168.31.95
"""

from __future__ import annotations

import argparse
import json
import socket
import struct
import sys
import time
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

from cryptography.hazmat.primitives import padding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

REPO_ROOT = Path(__file__).resolve().parents[2]
CAPTURES_DIR = REPO_ROOT / "docs" / "captures"

# Chave e IV públicos do protocolo LG Temescal (Apache-2.0, google/python-temescal)
TEMESCAL_IV = b"'%^Ur7gy$~t+f)%@"
TEMESCAL_KEY = b"T^&*J%^7tr~4^%^&I(o%^!jIJ__+a0 k"

READ_ONLY_VIEWS = [
    "SPK_LIST_VIEW_INFO",
    "EQ_VIEW_INFO",
    "FUNC_VIEW_INFO",
    "SETTING_VIEW_INFO",
    "PLAY_INFO",
    "PRODUCT_INFO",
    "MAC_INFO_DEV",
    "C4A_SETTING_INFO",
    "BUILD_INFO_DEV",
    "OPTION_INFO_DEV",
]


def encrypt_packet(payload: dict[str, Any]) -> bytes:
    raw = json.dumps(payload, separators=(",", ":")).encode("utf-8")
    padder = padding.PKCS7(128).padder()
    padded = padder.update(raw) + padder.finalize()
    cipher = Cipher(algorithms.AES(TEMESCAL_KEY), modes.CBC(TEMESCAL_IV))
    encryptor = cipher.encryptor()
    encrypted = encryptor.update(padded) + encryptor.finalize()
    return b"\x10" + struct.pack(">I", len(encrypted)) + encrypted


def decrypt_packet(ciphertext: bytes) -> dict[str, Any]:
    cipher = Cipher(algorithms.AES(TEMESCAL_KEY), modes.CBC(TEMESCAL_IV))
    decryptor = cipher.decryptor()
    padded = decryptor.update(ciphertext) + decryptor.finalize()
    unpadder = padding.PKCS7(128).unpadder()
    raw = unpadder.update(padded) + unpadder.finalize()
    return json.loads(raw.decode("utf-8", errors="replace"))


def recv_exact(sock: socket.socket, n: int) -> bytes:
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            raise ConnectionError("Conexão encerrada pela soundbar.")
        buf.extend(chunk)
    return bytes(buf)


def read_frames(sock: socket.socket, wait_seconds: float = 0.6) -> list[dict[str, Any]]:
    frames: list[dict[str, Any]] = []
    sock.settimeout(wait_seconds)
    deadline = time.monotonic() + wait_seconds
    while time.monotonic() < deadline:
        try:
            first = sock.recv(1)
        except socket.timeout:
            break
        if not first:
            break
        if first[0] == 0x10:
            length_bytes = recv_exact(sock, 4)
            length = struct.unpack(">I", length_bytes)[0]
            body = recv_exact(sock, length)
            if len(body) % 16 == 0:
                try:
                    frames.append(decrypt_packet(body))
                except Exception as exc:
                    frames.append({"_decrypt_error": str(exc), "_raw_len": len(body)})
    return frames


def inspect_soundbar(ip: str, port: int = 9741) -> dict[str, Any]:
    print(f"Conectando via Temescal TCP em {ip}:{port}...")
    results: dict[str, Any] = {
        "timestamp_utc": datetime.now(timezone.utc).isoformat(),
        "ip": ip,
        "port": port,
        "responses": {},
        "unsolicited": [],
    }

    with socket.create_connection((ip, port), timeout=5.0) as sock:
        print("  [OK] Socket TCP conectado!")
        initial = read_frames(sock, wait_seconds=0.4)
        if initial:
            results["unsolicited"].extend(initial)
            print(f"  [*] {len(initial)} frame(s) iniciais recebidos.")

        for view in READ_ONLY_VIEWS:
            req = {"cmd": "get", "msg": view}
            sock.sendall(encrypt_packet(req))
            frames = read_frames(sock, wait_seconds=0.6)
            results["responses"][view] = frames
            if frames:
                keys = []
                for f in frames:
                    if isinstance(f, dict) and isinstance(f.get("data"), dict):
                        keys.extend(list(f["data"].keys()))
                print(f"  [OK] {view:<20} -> {len(frames)} frame(s) | campos: {keys[:10]}")
            else:
                print(f"  [--] {view:<20} -> sem resposta")

    return results


def main() -> int:
    parser = argparse.ArgumentParser(description="Inspetor Temescal TCP 9741 (somente leitura).")
    parser.add_argument("--ip", required=True, help="IP local da LG S95TR (ex.: 192.168.31.95)")
    parser.add_argument("--port", type=int, default=9741, help="Porta TCP (padrão: 9741)")
    args = parser.parse_args()

    try:
        report = inspect_soundbar(args.ip, args.port)
    except Exception as exc:
        print(f"[ERRO] Falha ao comunicar via Temescal TCP {args.ip}:{args.port}: {exc}")
        return 1

    CAPTURES_DIR.mkdir(parents=True, exist_ok=True)
    ts = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")
    out_path = CAPTURES_DIR / f"temescal_{ts}.json"
    out_path.write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")
    print(f"\n[CONCLUÍDO] Dump completo salvo em: {out_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
