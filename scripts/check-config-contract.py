#!/usr/bin/env python3
"""Check a pinned core alias inventory without network access or dependencies."""

from __future__ import annotations

import hashlib
import json
import sys
from pathlib import Path

# These cloud-specific aliases are deliberately outside the shared compatibility layer.
EXCLUDED_IDENTITIES = {
    ("aws", "ecr-base-uri", "services.lambda.ecr-base-uri"),
    ("aws", "max-request-size", "protocols.max-request-size"),
}
DURATION_CONVERSIONS = {
    "docker.api-timeout": "SECONDS_TO_DURATION",
    "storage.hybrid.flush-interval": "MILLIS_TO_DURATION",
    "storage.services.*.flush-interval": "MILLIS_TO_DURATION",
}


def validate(contract: dict[str, object], source: bytes) -> None:
    if hashlib.sha256(source).hexdigest() != contract["inventorySha256"]:
        raise ValueError("pinned inventory hash changed; review its ref and aliases")
    expected: dict[str, str] = {}
    for line in source.decode().splitlines():
        if not line.startswith("|"):
            continue
        columns = [column.strip().strip("`") for column in line.strip("|").split("|")]
        if columns[0] in {"Emulator", "---"}:
            continue
        if len(columns) != 6 or columns[0] not in {"aws", "az", "gcp", "oci"}:
            raise ValueError("unrecognized core alias inventory row")
        cloud, legacy_key, legacy_env, canonical_key, canonical_env, conversion = columns
        if canonical_key in DURATION_CONVERSIONS:
            if conversion != DURATION_CONVERSIONS[canonical_key]:
                raise ValueError("incorrect duration conversion in core inventory")
            continue
        if conversion != "NONE":
            raise ValueError("identity alias unexpectedly requires unit conversion")
        if (cloud, legacy_key, canonical_key) in EXCLUDED_IDENTITIES:
            continue
        if canonical_env in expected:
            raise ValueError("multiple aliases need an explicit contract schema update")
        expected[canonical_env] = legacy_env
    if not expected or contract["aliases"] != expected:
        raise ValueError("client aliases differ from the pinned core inventory")


def assert_rejected(contract: dict[str, object], source: bytes, reason: str) -> None:
    try:
        validate(contract, source)
    except ValueError as error:
        if reason not in str(error):
            raise AssertionError(f"unexpected rejection: {error}") from error
        return
    raise AssertionError(f"guard accepted drift requiring rejection: {reason}")


def main() -> None:
    root = Path(__file__).resolve().parents[1]
    contract = json.loads((root / "contract/configuration-aliases.json").read_text())
    source = (root / "contract/core-legacy-keys.md").read_bytes()
    validate(contract, source)
    if "--self-test" in sys.argv:
        for mutation in ("prefix", "missing", "duration-in-identity-map", "extra"):
            bad = json.loads(json.dumps(contract))
            if mutation == "prefix":
                value = bad["aliases"].pop("FLOCI_DOCKER_NETWORK")
                bad["aliases"]["FLOCI_WRONG_DOCKER_NETWORK"] = value
            elif mutation == "missing":
                bad["aliases"].pop("FLOCI_AZ_DOCKER_HOST_OVERRIDE")
            elif mutation == "extra":
                bad["aliases"]["FLOCI_UNKNOWN"] = "FLOCI_LEGACY_UNKNOWN"
            else:
                bad["aliases"]["FLOCI_DOCKER_API_TIMEOUT"] = "FLOCI_DOCKER_API_TIMEOUT_SECONDS"
            assert_rejected(bad, source, "client aliases differ")
        mutations = [
            (
                source.replace(
                    b"`FLOCI_DOCKER_NETWORK` | NONE",
                    b"`FLOCI_DOCKER_NETWORK` | SECONDS_TO_DURATION",
                ),
                "unit conversion",
            ),
            (source.replace(b"| SECONDS_TO_DURATION |", b"| NONE |"), "duration conversion"),
            (
                source + b"\n| gcp | `legacy.new` | `FLOCI_GCP_LEGACY_NEW` "
                b"| `new.shared` | `FLOCI_GCP_NEW_SHARED` | NONE |\n",
                "client aliases differ",
            ),
        ]
        for changed_source, reason in mutations:
            assert changed_source != source
            bad = json.loads(json.dumps(contract))
            bad["inventorySha256"] = hashlib.sha256(changed_source).hexdigest()
            assert_rejected(bad, changed_source, reason)
    print("Pinned core identity-alias contract verified")


if __name__ == "__main__":
    main()
