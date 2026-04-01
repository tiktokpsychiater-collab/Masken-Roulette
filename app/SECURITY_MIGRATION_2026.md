# Security Migration 2026

## Zielbild
- Hybrid Session Keys: X25519 + ML-KEM Placeholder, HKDF-SHA256
- DM payloads via AES-256-GCM with room/timestamp AAD
- TLS 1.3 only clients with certificate pinning
- SQLCipher passphrase derivation with PBKDF2-HMAC-SHA256 (1,000,000 iterations)

## Rollout Plan
1. Release the bootstrap with providers and network hardening behind feature flags.
2. Enable DM E2EE envelope generation for 10% users.
3. Enforce pinned host list after pin validation in production telemetry.
4. Move Room DB to SQLCipher factory in a staged schema migration.
5. Activate passkey and biometric hard requirements for privileged actions.
6. Add live SDP signature verification gate.

## Status Delta (2026-04-01)
- Done: DM send pipeline stores E2EE envelope fields (cipherTextB64/ivB64/aadB64/algorithm) in repository and Firestore sync.
- Done: DM UI decrypt path is active and falls back to a guarded error label on failure.
- Done: Zero-trust network client now reads host and pins from BuildConfig (API_HOST, TLS_PIN_PRIMARY, TLS_PIN_BACKUP).
- Done: Optional mTLS scaffold added (PKCS12 client cert path), disabled by default until enrollment is ready.
- Pending: Replace placeholder pins in network security XML and Gradle properties for production values.

## Compatibility
- Android 8+ supported.
- Legacy clients keep plaintext fallback only for old thread history.
- New messages should be envelope-only once rollout reaches 100%.

## Ops Checklist
- Replace placeholder certificate pins in [app/src/main/res/xml/network_security_config.xml](app/src/main/res/xml/network_security_config.xml).
- Wire custom token signer endpoint for Dilithium-compatible server signatures.
- Add mTLS client cert enrollment before enforcing on all APIs.

## Mandatory Release Security Properties
- `API_HOST` must be set to production API domain.
- `TLS_PIN_PRIMARY` and `TLS_PIN_BACKUP` must be real SHA-256 SPKI pins (`sha256/...`).
- Release startup now hard-fails if placeholder or invalid pin values are detected.
- Debug builds keep safe placeholders for local development.
