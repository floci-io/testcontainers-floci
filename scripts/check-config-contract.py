#!/usr/bin/env python3
"""Check the pinned core identity-alias contract, without network access or dependencies."""

from __future__ import annotations

import hashlib
import json
import sys
from pathlib import Path


def validate(contract: dict[str, object], source: bytes) -> None:
    if hashlib.sha256(source).hexdigest() != contract["inventorySha256"]:
        raise ValueError(
            "pinned core inventory hash changed; refresh its source ref and review aliases"
        )
    expected: dict[str, str] = {}
    for line in source.decode().splitlines():
        columns = [column.strip().strip("`") for column in line.strip("|").split("|")]
        if len(columns) != 6 or columns[3] not in {
            "docker.network",
            "docker.host-override",
            "tls.https-port",
        }:
            continue
        if columns[5] != "NONE":
            raise ValueError("identity alias unexpectedly requires unit conversion")
        expected[columns[4]] = columns[2]
    if not expected or contract["aliases"] != expected:
        raise ValueError("client aliases differ from the pinned core inventory")


def main() -> None:
    root = Path(__file__).resolve().parents[1]
    contract = json.loads((root / "contract/configuration-aliases.json").read_text())
    source = (root / "contract/core-legacy-keys.md").read_bytes()
    validate(contract, source)
    if "--self-test" in sys.argv:
        for mutation in ("prefix", "missing", "conversion"):
            bad = json.loads(json.dumps(contract))
            if mutation == "prefix":
                value = bad["aliases"].pop("FLOCI_DOCKER_NETWORK")
                bad["aliases"]["FLOCI_WRONG_DOCKER_NETWORK"] = value
            elif mutation == "missing":
                bad["aliases"].pop("FLOCI_AZ_DOCKER_HOST_OVERRIDE")
            else:
                bad["aliases"]["FLOCI_DOCKER_API_TIMEOUT"] = "FLOCI_DOCKER_API_TIMEOUT_SECONDS"
            try:
                validate(bad, source)
            except ValueError:
                continue
            raise AssertionError(f"guard accepted {mutation} drift")
    print("Pinned core identity-alias contract verified")


if __name__ == "__main__":
    main()
