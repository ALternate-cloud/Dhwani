# Library sync implementation plan

> Required workflow: superpowers:subagent-driven-development for independent components, with integration and review in this session.

Goal: Optional Google sign-in and automatic library backup/merge restore.
Architecture: Firebase Auth supplies UID identity. CloudLibrarySync owns account-partitioned persistence, merge, pending operations and Firestore. Existing repositories retain their UI entry points. Settings connects Credential Manager sign-in to Firebase Auth.
Tech stack: Existing Kotlin/Compose, Firebase Auth/Firestore, Android Credential Manager.
Spec: docs/superpowers/specs/2026-11-22-library-sync-design.md

## Constraints and review focus

Retain minSdk24, current playback and signing certificate. Preserve legacy files on failure. Never confuse hydration failure or a cloud error with an empty library. Account switching must not leak writes. Stale edits must not resurrect deletions. Cloud playlist revisions must be atomically visible. Local-only and downloaded files stay on device.

## Task 1 — Account-aware library persistence and sync

- [ ] Add failing deterministic tests for merge, stale deletion, replay, and account separation.
- [ ] Implement data/cloud/CloudLibrarySync.kt with StateFlow<CloudBackupState>, retry(), and getInstance(Context). CloudBackupState exposes message:String, syncing:Boolean, error:Boolean. Observe FirebaseAuth identity changes internally.
- [ ] Modify PlaylistRepository and UserPreferencesManager so hydration has explicit completion/error state and account-scoped library snapshots can be applied durably without creating sync feedback loops. Preserve existing public UI APIs.
- [ ] Use users/{uid} paths, bounded immutable revision chunks and a published manifest, deletion markers and operation IDs. Strip device paths and expiring URLs from cloud payloads. Persist pending state before network writes. Retry on reopen/reconnection while authenticated.
- [ ] Run targeted tests and review against spec.

## Task 2 — Google sign-in, dependencies, Settings and privacy

- [ ] Register Google services plugin and Firebase BoM, Auth, Firestore, coroutines Task integration, Credential Manager and Google ID libraries.
- [ ] Implement data/cloud/GoogleAccountManager.kt using Credential Manager, GoogleIdTokenCredential and FirebaseAuth. Cancellation preserves local library. Expose StateFlow<AccountState> and suspend signIn(Activity), signOut(Activity).
- [ ] Add cloud account section to Settings, active account and sync/error status, retry and sign-out. Initialize sync from MainScreenViewModel so restored sessions sync on launch. Update About privacy text.
- [ ] Add version 1.2/code3 for the new installable update.

## Task 3 — Verification and review

- [ ] Run deterministic tests, debug build, and lint after final integration.
- [ ] Independently review identity changes, callbacks, atomic writes, document limits, failures and existing callers.
- [ ] Fix findings and rerun affected checks. Report live Google login and reinstall tests as pending until actually exercised on a device.

Execution is authorized by the user's request to implement the approved behavior. Use the current checkout to preserve existing uncommitted work. Keep changes local until verification completes.

## Verification record — 2026-11-22

- Firestore Emulator rules tests: 4 passed, including owner access, signed-out denial, cross-account denial, and denial outside user paths.
- Deterministic Android unit tests: 145 discovered, 144 passed, 1 skipped, 0 failures/errors. All 27 cloud profile, session, and merge tests passed. The network-dependent catalog acceptance script was excluded from this library-sync check.
- Final Android lint after upgrading the transitive Fragment dependency: 0 errors and 0 warnings.
- Independent sync review findings were fixed and reviewed again: explicit guest re-likes respect observed tombstone revisions; same-device local tracks preserve playable paths during guest playlist merging.
- Device: Spotifly 1.2 installed over 1.1 using `adb install -r`; startup and the Settings backup section checked. The user selected their Google account and confirmed the status “Library backed up.”
- Final APK after lint fixes: `:app:assembleDebug` succeeded; original signing certificate retained. Installed again with `adb install -r`; the phone reports version 1.2/code 3 and `am start -W` returned `Status: ok`.
- Reinstall-and-restore has not been tested on the phone; no uninstall or data clearing was performed. Public GitHub release remains 1.1.
