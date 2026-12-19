# Configuration compatibility contract

`core-legacy-keys.md` is a verbatim copy of the core inventory at the immutable source ref in
`configuration-aliases.json`. Its SHA-256 guards accidental edits. Run
`python3 scripts/check-config-contract.py --self-test` to compare the client fixture with that
inventory. CI runs this check, and language unit tests compare emitted environment maps with
the fixture. Prefix drift, missing aliases and treating a duration conversion as an identity
alias are rejected. This guard covers shared network, Docker-host override and AWS TLS-port
settings; it does not claim service-configuration coverage.

Generated settings emit both the canonical name and its accepted legacy name with the same
value. This keeps older images usable without interpreting custom image tags. Explicit caller
settings take precedence over generated configuration through either spelling. In an explicit
map containing both spellings, the canonical name wins. Sequential explicit setter calls use
the latest value where the API preserves call order. Service-specific settings such as GKE's
Docker network remain separate. Existing HTTP fallbacks and cleanup defaults are unchanged.

When updating emulator support, retrieve the inventory from the reviewed immutable core ref,
check the associated emulator source pins and compatibility image tests, refresh the fixture
and hash, then update the language mappings and emitted-map tests together. The inventory's
full alias table also includes duration conversions; these are not simple renames. The current
migration adds no duration API and must not send seconds/milliseconds unchanged to duration
keys. The inventory describes newer core names; keeping the legacy names is necessary for
published emulator images that still embed earlier core versions.

The guard parses every inventory row. Deliberate identity exclusions are only AWS
`ecr-base-uri` and `max-request-size`, which belong to cloud-specific configuration. Known
duration aliases are excluded only after their conversion types are validated. A new identity
alias or unknown conversion fails the check until the fixture/runtime mappings or documented
exclusions are reviewed. Self-tests update the simulated source hash before mutating conversion
rows, so they exercise conversion validation rather than only integrity checks.

Dedicated-network helpers reject conflicting explicit network settings, including late writes,
before joining an inconsistent network. Matching values and repeated selection remain valid.
