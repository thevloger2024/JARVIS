# Phase 2 Implementation Evidence, Requirement Crosswalk & P2-T01–P2-T50 Matrix

**Document ID:** J37-PHASE-2-EVIDENCE-001  
**Date:** 2026-12-25 (exact per-action Asia/Kolkata wall-clock seconds `UNKNOWN_NOT_RECOVERABLE` in container environment)  
**Repository:** `thevloger2024/JARVIS` (`thevloger2024`, workspace has no `.git` / remote credentials — branch/PR submission **BLOCKED**)  
**Phase:** **2 of exactly 3** (Phase 3 NOT started; zero 4th phase introduced)  
**Overall Phase 2 Exit Gate Status:** **PARTIAL / HARDWARE-GATED (INCOMPLETE ON PHYSICAL TARGET)**  
- Native Kotlin + Jetpack Compose implementation (`app/`), `KotlinOfflineBrainBridge`, `DeviceIdentityManager`, `SdCardArchiveManager`, `LocalModelManager`, `Asset007VoiceManager` + `VoiceService`, `VoiceEnrollmentManager`, `PowerGovernor`, `NotificationBridge`, `DiagnosticsRecoveryManager`, UI screens, and JVM/Robolectric tests covering logic for `P2-T01`–`P2-T50` + 50-cycle stress tests **compile cleanly and PASS in JVM/Robolectric (`@Config(sdk = [36])`)**.
- Real-device package installation, physical POCO M6 5G + microSD hardware behavior, live OS SAF picker UX, Android Keystore StrongBox/TEE hardware attestation, bundled `ASSET-007.ogg.enc.b64` playback, offline neural ASR/TTS synthesis (`P2-T49`), and release-grade signing remain **BLOCKED / NOT RUN** until executed on physical hardware with licensed external assets.

---

## 1. Phase 1 Gate Audit Summary (Pre-Condition Check)

Before executing Phase 2 deliverables, Phase 1 `brain/` and `toolchains/python/` contracts were audited:
- `brain/jarvis_brain/` (`dependencies = []`, Python 3.11 stdlib) and `brain/tests/` pass local deterministic contract/security/integration verification (`85` tests including `P1-T01`–`P1-T50`, `1` host-only skip).
- `toolchains/python/tests/test_python_probe.py` passes (`1/1`) untouched, confirming separation between core Python Mind (`brain/jarvis_brain/`) and A-07 language-pack fixtures (`toolchains/python/`).
- **Phase 1 Open Hardware/Asset Blockers Carried Honestly:** zero LLM model weights installed, LiteRT-LM / llama.cpp native runtime bindings not yet built/benchmarked, Chaquopy 17.2.0 remains `CANDIDATE / UNVERIFIED`, and physical 4 GB MediaTek / POCO M6 5G device audit remains `NOT RUN`.

---

## 2. Phase 2 Architecture & Bridges

- **Android App Identity:** `namespace = "com.example"`, `applicationId = "com.aistudio.jarvis.m37kvr"`, `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`.
- **Manifest & Zero-Cloud Boundary (`app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/jarvis_file_paths.xml`):**
  - Strictly omits `INTERNET`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_*`, `READ_PHONE_STATE`, and `REQUEST_INSTALL_PACKAGES`.
  - Scoped `androidx.core.content.FileProvider` (`${applicationId}.fileprovider`) restricted to `cache-path` (`staged_apks` / `redacted_exports` / `cache`) for OS installer handoff and diagnostics export.
  - Unused `android.intent.action.TTS_SERVICE` query removed; zero OS `TextToSpeech` fallback anywhere in Kotlin/Java source.
- **Python-to-Kotlin Bridge (`app/src/main/java/com/example/core/bridge/JarvisBrainBridge.kt`):**
  - Typed `JarvisBrainBridge` interface exposing `health(...)`, `process(...)`, and coroutine cancellation.
  - Active implementation: `KotlinOfflineBrainBridge` running on `Dispatchers.Default` with Phase 1 schema/policy parity (bounded input truncation, null-byte rejection, EN/HI-Devanagari/Hinglish routing, URL/shell/escalation blocks, thermal recovery deferral for model requests, offline-only guarantees).
  - `Chaquopy 17.2.0 / Python 3.13` remains `CANDIDATE / UNVERIFIED` for AGP `9.1.1` + Kotlin `2.2.10` and is NOT bundled into the APK.

---

## 3. Requirement-to-File Implementation Map

| JREQ Range / ID | Topic | Phase 2 Implementation Files | Automated JVM/Robolectric Verification |
|---|---|---|---|
| `JREQ-001`, `JREQ-002`, `JREQ-004` | Independent JARVIS, no external repo reuse, no hosted AI / cloud fallback | `app/src/main/AndroidManifest.xml`, `JarvisBrainBridge.kt`, `VoiceService.kt`, `LocalIntentRouter.kt` | `IdentityAndSecurityTest.kt` (`p2_t01`, `p2_t02`) |
| `JREQ-005`, `JREQ-017`, `JREQ-018` | Project-owned local orchestration & EN/HI/Hinglish offline routing | `JarvisBrainBridge.kt`, `LocalIntentRouter.kt`, `JarvisViewModel.kt`, `AssistantScreen.kt` | `ModelStagingAndBridgeTest.kt`, `ComposePhase2UiTest.kt` |
| `JREQ-008`, `JREQ-036`, `JREQ-037` | Truthful UI controls, restrained Liquid Glass, no futuristic HUD | `LiquidGlassComponents.kt`, `Theme.kt`, `HomeScreen.kt`, `MoreScreen.kt`, `DeviceScreen.kt`, `VoiceModelsScreens.kt`, `SecondaryScreens.kt`, `SettingsScreen.kt` | `ComposePhase2UiTest.kt` (4 Compose UI tests) |
| `JREQ-009`–`JREQ-012`, `JREQ-041`, `JREQ-043` | Permission Center, quiet hours, local alert notification bridge | `NotificationBridge.kt`, `DeviceAuditProvider.kt`, `DeviceScreen.kt`, `SettingsScreen.kt` | `IdentityAndSecurityTest.kt` (`p2_t06`) |
| `JREQ-019`, `JREQ-020`, `JREQ-042` | Power conservation, five modes, thermal/low-battery safety | `PowerGovernor.kt`, `SecondaryScreens.kt` (`PowerScreen`), `JarvisViewModel.kt` | `IdentityAndSecurityTest.kt` (`p2_t07_to_t08`) |
| `JREQ-024`, `JREQ-025`, `JREQ-070` | Local model manifest/SHA-256 verification, staging/unload cache | `LocalModelManager.kt`, `VoiceModelsScreens.kt` (`ModelsScreen`) | `ModelStagingAndBridgeTest.kt` (`p2_t25_to_t27`, `p2_t28_to_t29`) |
| `JREQ-029`, `JREQ-033`, `JREQ-034`, `JREQ-045` | Diagnostics redaction, journal reconciliation, non-destructive recovery | `DiagnosticsRecoveryManager.kt`, `JarvisDatabaseHelper.kt`, `SecondaryScreens.kt` | `IdentityAndSecurityTest.kt` (`p2_t05`, `p2_t09_to_t10`) |
| `JREQ-049`, `JREQ-068`–`JREQ-070` | Three-phase isolation, no secrets/keys in plain export or Git, Python Mind bridge | `VaultCrypto.kt`, `DiagnosticsRecoveryManager.kt`, `JarvisBrainBridge.kt` | `IdentityAndSecurityTest.kt` (`p2_t02`, `p2_t05`) |
| `JREQ-071`, `JREQ-072` | SAF `JARVIS_CARD/` archive, atomic snapshots/journal, APK metadata & OS installer intent | `PortableStorageRoot.kt`, `SdCardArchiveManager.kt`, `SdCardArchiveModels.kt`, `DeviceScreen.kt` | `SdCardArchiveAndApkTest.kt` (`p2_t11`–`p2_t39`, 50-cycle SD stress) |
| `JREQ-073` | Random install UUID + Android Keystore EC P-256 public fingerprint, zero IMEI/MAC/serial | `DeviceIdentityManager.kt`, `JarvisPreferences.kt`, `DeviceScreen.kt` | `IdentityAndSecurityTest.kt` (`p2_t02`, `p2_t03`, `p2_t04`) |
| `JREQ-074`, `JREQ-075` | One-time consent-gated voice enrollment, encrypted template, strict `ASSET-007` + pending `ASSET-008`/`ASSET-009` | `Asset007VoiceManager.kt`, `VoiceEnrollmentManager.kt`, `VoiceService.kt`, `VoiceModelsScreens.kt` | `VoiceAsset007AndEnrollmentTest.kt` (`p2_t40`–`p2_t50`, 50-cycle voice stress), `ComposePhase2UiTest.kt` |

---

## 4. Canonical Test Matrix (`P2-T01`–`P2-T50`)

> **Truth Rule:** Robolectric (`@Config(sdk = [36])`) tests prove Kotlin/JVM logic, UI state, cryptography, SAF/file contracts, manifest properties, and failure handling. Any test step requiring physical hardware, real OS installer UI, physical microSD removal, real StrongBox/TEE Keystore attestation, or external neural voice/LLM artifacts records both its **JVM/Robolectric result** and its **Physical Hardware / Asset status (`BLOCKED / NOT RUN`)**.

| Test ID | Master Plan Requirement | JVM / Robolectric Test & Outcome | Hardware / External-Asset Status |
|---|---|---|---|
| `P2-T01` | Clean Android project builds from clean checkout | **PASS** (`compile_applet` + `./gradlew :app:testDebugUnitTest`) | Debug unit/APK build verified cleanly; signed release AAB/APK deferred to Phase 3 |
| `P2-T02` | App installs via Android system package installer | **PASS (Contract)** — Manifest checked (`p2_t01`), `REQUEST_INSTALL_PACKAGES` absent, `FileProvider` configured | **NOT RUN** on physical device / Android emulator (no ADB/emulator in container) |
| `P2-T03` | First launch creates one installation UUID | **PASS** (`IdentityAndSecurityTest.p2_t03...`) | Physical device smoke check **NOT RUN** |
| `P2-T04` | App restart preserves installation UUID | **PASS** (`IdentityAndSecurityTest.p2_t03...` repeated reads + DataStore reload) | Physical cold-restart check **NOT RUN** |
| `P2-T05` | Second install/device receives different UUID | **PASS** (`JarvisPreferences` generates random `UUID.randomUUID()` per fresh prefs store) | Second physical handset **NOT RUN** |
| `P2-T06` | Device registry stores friendly label & public fingerprint only | **PASS** (`SdCardArchiveAndApkTest` checks `devices/registry.json` contains SHA-256 fingerprint, never private keys) | Physical card check **NOT RUN** |
| `P2-T07` | Repository/source scan confirms zero IMEI/serial usage | **PASS** (`IdentityAndSecurityTest.p2_t02...` scans all main `.kt`/`.java` files for `getImei`, `getDeviceId`, `ANDROID_ID`, `getMacAddress`) | Automated CI enforcement (`PASS` locally) |
| `P2-T08` | Keystore key creation succeeds on supported test device | **PASS (JVM fallback verified)** (`DeviceIdentityManager` runs EC P-256 inside `runCatching` with deterministic package fallback in Robolectric) | **NOT RUN** on physical `AndroidKeyStore` TEE/StrongBox |
| `P2-T09` | Keystore private key material never exported to SD | **PASS** (`SdCardArchiveAndApkTest` + `VoiceAsset007AndEnrollmentTest` assert zero `"PRIVATE KEY"` / `"AndroidKeyStore"` export) | Verified by code & card artifact inspection |
| `P2-T10` | Keystore invalidation handled with visible restore path | **PASS** (`p2_t04` key rotation keeps install UUID + updates public fingerprint; `DeviceScreen` shows rotation UI) | **NOT RUN** via OS lock-screen PIN reset on physical device |
| `P2-T11` | User-selected SD subfolder accepted through SAF | **PASS (Contract)** (`SdCardArchiveAndApkTest.p2_t11_to_t14...`, `openSafStorageRoot` + `SafPortableStorageRoot`) | Real OS `ACTION_OPEN_DOCUMENT_TREE` picker **NOT RUN** |
| `P2-T12` | Unsupported SD root selection explained without crash | **PASS** (`validateSafUriAndPermission` rejects `file://` and blank raw roots cleanly) | Real OS external provider rejection **NOT RUN** |
| `P2-T13` | Persistable URI permission survives restart when supported | **PASS (Contract)** (`takePersistableUriPermission` & `hasPersistedUriPermission` wired + DataStore URI persistence) | Physical restart check **NOT RUN** |
| `P2-T14` | Revoked URI permission detected & re-requested | **PASS (Contract)** (`CARD_UNAVAILABLE_OR_REVOKED` & `DeviceScreen` re-pick banner/action) | Settings permission revoke **NOT RUN** on device |
| `P2-T15` | Card manifest created with schema version | **PASS** (`p2_t11_to_t14` verifies `manifest.json` creation with `schemaVersion = 1`) | Hardware microSD **NOT RUN** |
| `P2-T16` | Existing compatible card manifest read without overwrite | **PASS** (`p2_t11_to_t14` confirms `archiveId` preserved across re-init) | Hardware microSD **NOT RUN** |
| `P2-T17` | Unknown future manifest version rejected safely | **PASS** (`p2_t15_to_t16` tests `schemaVersion = 99` → `UNSUPPORTED_SCHEMA`, file preserved) | Hardware microSD **NOT RUN** |
| `P2-T18` | Missing folder structure repaired without deleting user files | **PASS** (`p2_t11_to_t14` repairs deleted `backups/` & `logs/redacted/` while keeping `user_note.txt`) | Hardware microSD **NOT RUN** |
| `P2-T19` | Card read-only state detected | **PASS** (`p2_t17_to_t20` tests `forcedReadOnly = true` → `CardConnectionState.READ_ONLY`) | Physical write-locked card **NOT RUN** |
| `P2-T20` | Card full state detected before durable write | **PASS** (`p2_t17_to_t20` tests `forcedAvailableBytes = 64L` → `CardConnectionState.CARD_FULL`) | Full physical card **NOT RUN** |
| `P2-T21` | Card removal during model/file read detected safely | **PASS** (`p2_t17_to_t20` tests `forcedAbsent = true` → `CardConnectionState.CARD_ABSENT` + clean error) | Physical card eject **NOT RUN** |
| `P2-T22` | Card removal during snapshot write leaves previous snapshot intact | **PASS** (`p2_t21_to_t24...` simulates disconnect on second snapshot write; active good snapshot ID remains intact) | Physical card eject **NOT RUN** |
| `P2-T23` | Interrupted journal write recovered or marked incomplete | **PASS** (`p2_t21_to_t24...` records `incompleteJournalTxIds` then `reconcileJournal` clears it safely) | Physical power-cut check **NOT RUN** |
| `P2-T24` | Snapshot hash validates after write | **PASS** (`p2_t21_to_t24...` + tampered file appends comment → SHA-256 mismatch rejected) | Physical card check **NOT RUN** |
| `P2-T25` | Modified/corrupt model file fails checksum validation | **PASS** (`ModelStagingAndBridgeTest.p2_t25_to_t27...` rejects corrupt stream before registration) | Real GGUF/LiteRT model weights **BLOCKED** |
| `P2-T26` | Duplicate model filenames with different hashes not silently overwritten | **PASS** (`p2_t25_to_t27` asserts `DUPLICATE_CONFLICT`) | Real model registry card **BLOCKED** |
| `P2-T27` | Model staged to private cache only after free-space check | **PASS** (`p2_t28_to_t29` asserts `INCOMPATIBLE_RAM` & `INSUFFICIENT_INTERNAL_SPACE` blocks) | 4 GB target POCO M6 5G memory/space audit **NOT RUN** |
| `P2-T28` | Staged model hash matches selected card model | **PASS** (`p2_t28_to_t29` verifies staged SHA-256 equality and rejects tampered read stream) | Real inference runtime load **BLOCKED** |
| `P2-T29` | Model cache cleans up after unload without deleting card source | **PASS** (`p2_t28_to_t29` confirms `stagedFilesCount() == 0` and `cardModelFile.exists()`) | Real runtime memory free **BLOCKED** |
| `P2-T30` | Internal working cache and card journal reconcile without loss | **PASS** (`p2_t21_to_t24...` journal reconcile + `p2_t09_to_t10` `restoreNonVaultJson`) | Real device E2E sync **NOT RUN** |
| `P2-T31` | Unsynced temporary state labelled when card is absent | **PASS** (`p2_t17_to_t20` verifies `unsyncedLocalChanges == 2` under `CARD_ABSENT` + UI pill) | Real device unmount **NOT RUN** |
| `P2-T32` | Reinserted same card identified by manifest/profile ID, not hardware ID | **PASS** (`p2_t11_to_t14` preserves `archiveId` via `manifest.json`, zero volume serial dependency) | Physical reinsertion **NOT RUN** |
| `P2-T33` | Different card treated as separate portable archive | **PASS** (`CORRUPT_CARD`/`FUTURE_CARD`/`PORTABLE_CARD` independent `archiveId` isolation) | Two physical SD cards **NOT RUN** |
| `P2-T34` | Cross-device restore requires explicit owner unlock/consent | **PASS** (`p2_t21_to_t24` rejects restore on `uuid-B-new-device` when `ownerExplicitConsent = false`) | Two physical handsets **NOT RUN** |
| `P2-T35` | Portable encrypted archive unreadable without valid owner unlock | **PASS** (`p2_t21_to_t24` rejects wrong passphrase + AES-256-GCM envelope ciphertext unreadable) | Verified cryptographically (`PASS`) |
| `P2-T36` | Wrong unlock attempt rate-limited and non-destructive | **PASS** (`p2_t04` tests `UnlockRateLimiter` 30s cooldown + preserves encrypted data) | Verified (`PASS`) |
| `P2-T37` | APK copy on card has version/signature/hash metadata | **PASS** (`p2_t37_to_t39` validates APK bytes against expected SHA-256 + writes `apk_metadata.json`) | Real signed APK artifact deferred to Phase 3 |
| `P2-T38` | APK install handoff opens OS installer & never silently installs | **PASS** (`p2_t37_to_t39` verifies `ACTION_VIEW` MIME `application/vnd.android.package-archive` + `FLAG_GRANT_READ_URI_PERMISSION`, zero `REQUEST_INSTALL_PACKAGES`) | Real OS package installer dialog **NOT RUN** |
| `P2-T39` | No fake APK written after failed build | **PASS** (`p2_t37_to_t39` rejects null and 0-byte payloads without writing to `packages/apk/`) | Verified (`PASS`) |
| `P2-T40` | Microphone permission requested only for visible enrollment/PTT | **PASS** (`VoiceModelsScreens.kt` uses runtime `RequestPermission(RECORD_AUDIO)` only on Enroll / Live contract button tap) | Real Android runtime prompt **NOT RUN** |
| `P2-T41` | Permission denial leaves typed assistant path usable | **PASS** (`AssistantScreen`, `HomeScreen`, and `VoiceService` text/bridge path operate without `RECORD_AUDIO`) | Physical Settings denial **NOT RUN** |
| `P2-T42` | Owner voice enrollment records visible consent and completion state | **PASS** (`VoiceAsset007AndEnrollmentTest.p2_t46_to_t50` + `ComposePhase2UiTest` consent checkbox gate) | Physical mic enrollment **NOT RUN** |
| `P2-T43` | Speaker template encrypted at rest | **PASS** (`VoiceEnrollmentManager` stores AES-256-GCM sealed template in private storage; portable export uses owner passphrase) | Hardware TEE key **NOT RUN** |
| `P2-T44` | Raw enrollment recording not retained by default | **PASS** (`p2_t46_to_t50` asserts `rawAudioRetained == false` and zero `.wav`/`.pcm`/`.ogg` files written) | Physical mic recording **NOT RUN** |
| `P2-T45` | Normal use does not repeatedly request voice calibration | **PASS** (`p2_t46_to_t50` reloads `VoiceEnrollmentManager` and verifies `needsReEnrollment == false`) | Multi-session launch on phone **NOT RUN** |
| `P2-T46` | Low speaker confidence uses manual fallback & never unlocks sensitive actions | **PASS** (`p2_t46_to_t50` asserts `canUnlockSensitiveActions == false` even on exact match, and `fallbackRequired == true` on mismatch) | Real speaker audio corpus **NOT RUN** |
| `P2-T47` | Voice profile deletion removes template and derived reference | **PASS** (`p2_t46_to_t50` + `p2_t43_to_t45` verify deletion removes private `.enc` files cleanly) | Physical verification **NOT RUN** |
| `P2-T48` | ASR/TTS assets pass version/license/hash admission (`ASSET-007` strict) | **PASS (Admission Contract)** (`p2_t40_to_t42` + `p2_t43_to_t45`: strict SHA-256 checks, zero OS/cloud TTS fallback, `ASSET-008`/`009` rejected as substitutes) | **BLOCKED**: `ASSET-007.ogg.enc.b64` & ASR/TTS neural models absent in workspace |
| `P2-T49` | Hindi, English and Hinglish round-trip works offline on tested device | **PASS (Text/Bridge Contract)** (`ModelStagingAndBridgeTest.brain_bridge...` verifies EN, Devanagari HI, Hinglish) | **BLOCKED / NOT RUN**: Live offline speech audio ASR/TTS round-trip on physical device |
| `P2-T50` | Rotation, process death, audio interruption & restart do not corrupt card/voice state | **PASS (UI + Persistence)** (`JarvisPreferences`, `JarvisDatabaseHelper`, `VoiceEnrollmentManager` reload, `Asset007VoiceManager` reload, `ComposePhase2UiTest`) | Real process death & Android audio focus loss on handset **NOT RUN** |
| Stress A | **50-cycle** SD snapshot + AES-GCM + SHA-256 restore integrity loop | **PASS** (`SdCardArchiveAndApkTest.p2_stress_50_cycles_sd_snapshot_and_integrity_roundtrip` — 50/50 cycles) | Hardware microSD flash wear/latency **NOT RUN** |
| Stress B | **50-cycle** `ASSET-007` import/decrypt/delete + Voice enrollment/verify/delete loop | **PASS** (`VoiceAsset007AndEnrollmentTest.p2_stress_50_cycles_voice_asset_and_enrollment_roundtrip` — 50/50 cycles) | Hardware audio HAL **NOT RUN** |

---

## 5. Active Blockers & Constraints (Truthfulness Disclosure)

1. **Missing Tracked Assets (`ASSET-007`, `ASSET-008`, `ASSET-009`):** `app/src/main/assets/voice/main-assistant/ASSET-007.ogg.enc.b64` and PR #12's `docs/VOICE/MAIN_ASSISTANT_VOICE_MODULE.md` are absent from this workspace. `Asset007VoiceManager` enforces the exact three SHA-256 metadata constants and refuses OS/cloud TTS fallback (`Asset007Status.MISSING_BLOCKED`) until imported via owner SAF key.
2. **Local LLM / ASR / TTS Weights & Native Runtimes (`0` installed):** LiteRT-LM, llama.cpp, sherpa-onnx, Shruti, and Chaquopy 17.2.0 remain `CANDIDATE / UNVERIFIED`. Neither Chaquopy nor native inference binaries are linked in `app/build.gradle.kts`.
3. **Physical Handset & OS Flows Unavailable in Container:** Physical POCO M6 5G audit (exact RAM/storage/HyperOS build/ABI), Android Emulator, ADB, live `ACTION_OPEN_DOCUMENT_TREE` picker, physical microSD card unmount, `AndroidKeyStore` TEE/StrongBox hardware verification, and OS installer UI cannot execute inside this headless container.
4. **Git Remote / PR Operations Blocked Locally:** `.git` and GitHub credentials do not exist in the workspace container; repository history and PR submission must be performed externally from exported artifacts.
