#!/usr/bin/env python3
"""Create tools/fixtures/.venv and install the pinned requirements (stdlib only).

Works on hosts without ensurepip/pip (e.g. Debian/Ubuntu without python3-venv):
the venv is created with --without-pip and pip is bootstrapped from a pinned,
sha256-verified wheel downloaded from PyPI.

Idempotent: a stamp file records the hash of requirements.txt; nothing is done
when the stamp matches.
"""

from __future__ import annotations

import hashlib
import os
import subprocess
import sys
import tempfile
import urllib.request
import venv
from pathlib import Path

HERE = Path(__file__).resolve().parent
VENV_DIR = HERE / ".venv"
REQUIREMENTS = HERE / "requirements.txt"
STAMP = VENV_DIR / ".requirements.sha256"

# Pinned pip used only when the interpreter has no ensurepip.
PIP_WHEEL_URL = (
    "https://files.pythonhosted.org/packages/81/58/267b69da183283de67d6f1567dca30b7725f556a5a96451a096e426097e4/"
    "pip-26.3.1-py3-none-any.whl"
)
PIP_WHEEL_SHA256 = "5a08f47025d7d2502ca1434017098ba9ad26ab253cbfde8065aa4accc0d22afb"


def venv_python() -> Path:
    if os.name == "nt":
        return VENV_DIR / "Scripts" / "python.exe"
    return VENV_DIR / "bin" / "python"


def requirements_hash() -> str:
    return hashlib.sha256(REQUIREMENTS.read_bytes()).hexdigest()


def has_pip(python: Path) -> bool:
    return subprocess.run([str(python), "-m", "pip", "--version"], capture_output=True).returncode == 0


def bootstrap_pip(python: Path) -> None:
    print(f"Bootstrapping pip from {PIP_WHEEL_URL}")
    with tempfile.TemporaryDirectory() as tmp:
        wheel = Path(tmp) / PIP_WHEEL_URL.rsplit("/", 1)[1]
        with urllib.request.urlopen(PIP_WHEEL_URL) as response:  # noqa: S310 - pinned https URL
            data = response.read()
        digest = hashlib.sha256(data).hexdigest()
        if digest != PIP_WHEEL_SHA256:
            sys.exit(f"pip wheel checksum mismatch: {digest}")
        wheel.write_bytes(data)
        # A pip wheel can run itself: python pip.whl/pip install pip.whl
        subprocess.run([str(python), str(wheel / "pip"), "install", "--no-index", str(wheel)], check=True)


def main() -> None:
    python = venv_python()
    if python.exists() and STAMP.exists() and STAMP.read_text().strip() == requirements_hash():
        print(f"Fixture venv up to date: {VENV_DIR}")
        return
    if not python.exists():
        print(f"Creating venv at {VENV_DIR}")
        try:
            import ensurepip  # noqa: F401

            with_pip = True
        except ImportError:
            with_pip = False
        try:
            venv.EnvBuilder(with_pip=with_pip, clear=True).create(VENV_DIR)
        except subprocess.CalledProcessError:
            # ensurepip module exists but is unusable (Debian without python3-venv).
            venv.EnvBuilder(with_pip=False, clear=True).create(VENV_DIR)
    if not has_pip(python):
        bootstrap_pip(python)
    subprocess.run(
        [str(python), "-m", "pip", "install", "--disable-pip-version-check", "-q", "-r", str(REQUIREMENTS)],
        check=True,
    )
    STAMP.write_text(requirements_hash() + "\n")
    print(f"Fixture venv ready: {VENV_DIR}")


if __name__ == "__main__":
    main()
