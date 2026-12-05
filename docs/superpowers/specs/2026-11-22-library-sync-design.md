# Spotifly library backup design

## Requested behavior

Add optional Google sign-in in Settings, automatic backup of playlists and liked
songs, and restore with merging when the same user signs in after reinstalling.
The configured Firebase project is spotifly-d3135. The Android application ID is
com.example.spotifly. The existing APK uses Android version code 2 and version 1.1.

## Approach

The user selected automatic sync after optional Google sign-in. Manual backup and
restore were considered in conversation. Automatic sync covers normal edits
without requiring a separate backup action. Use Firebase Authentication and Cloud
Firestore directly from the Android app, with Credential Manager for Google sign-in.
This reuses the Firebase project the user has configured and its per-user rules.

## Current implementation

PlaylistRepository persists playlists in playlists.json. UserPreferencesManager
persists full liked song records in favorites.json. Both hydrate asynchronously.
Playlist IDs are UUID-based. SettingsSheet is presented by MainScreen and wired
through MainScreenViewModel. Firebase configuration is in app/google-services.json.
The file matches the package, OAuth client, and existing APK signing fingerprint.

## Proposed experience and data behavior

- Settings shows Sign in with Google while signed out. It also explains which
  library data is backed up.
- After sign-in it shows the account, backup status, retry for failures, and sign-out.
- Local persistence remains the source for immediate UI updates and offline use.
- The first sign-in merges the existing guest library with the chosen account.
  Distinct playlist IDs are retained. Liked songs are deduplicated by song identity.
- Expose loading, ready, and error states for both local repositories. Migrate
  legacy files into the guest profile once, recording completion durably only
  after success. Preserve unreadable originals and surface recovery errors.
- Wait for local hydration and an authoritative cloud read before the initial merge.
  A failed read must never be treated as an empty cloud library.
- Changes made during restoration are retained and included in the merge.
- Deletes and unlikes are persisted with deletion markers so stale clients cannot
  recreate removed records. Edits carry their observed revision and a durable
  operation ID. A stale edit based on a pre-deletion revision is rejected. An
  explicit recreation or re-like based on the tombstone may create a newer record.
- For competing edits to a live item, the last successfully committed server change
  wins. Concurrent changes to different playlists or favorites are retained.
  Write immutable bounded playlist revision chunks first, then publish a manifest
  referencing the completed revision. Readers use only published revisions, so
  large playlists stay within Firestore limits and interrupted writes cannot
  expose partial membership or mixed ordering.
- Pending edits are written locally and replayed while signed in when network
  access returns, and when the app reopens. Duplicate delivery is idempotent.
- Backup success is displayed only after server acknowledgement. Offline edits
  awaiting sync can be lost if the app is uninstalled before they reach the server.
- Existing local data remains available if authentication is cancelled or fails.

## Account isolation (implementation proposal)

Use separate app-private local library profiles for the guest and each Firebase
UID. On sign-out, stop that account's listeners and pending work, retain its local
profile for that account, and show the guest profile. Switching accounts must not
upload the previously signed-in account's data into the next account. The initial
guest import marker records the target UID and imported guest revision only after
server acknowledgement, so failed imports are retried and an acknowledged guest
snapshot is not reintroduced after a cloud deletion.
Late callbacks and retries must check the active UID and session generation before
changing the displayed library or sending a queued edit.

## Cloud data and access

Store data only below users/{uid}, matching the Firestore rules the user published.
Back up playlist names, descriptions, membership and ordering, and liked-song
metadata and stable provider IDs. Store durable track identity so expiring stream
URLs can be freshly resolved during playback. Device-specific content URIs, local
file paths, downloaded audio bytes, and custom local cover images stay device-local.
Use reliable provider IDs to canonicalize songs and the existing Song.id as a
conservative fallback. Do not merge songs by title/artist text alone. Restore
local-only track metadata as unavailable placeholders, reconnecting only when the
original file can be safely identified on that device.
Rules must require request.auth.uid == uid. Treat google-services.json as client
configuration, and keep administrative credentials out of the APK and repository.
Update the About privacy text to describe optional Firebase storage and sign-in.

## Scope and delivery

Use the existing Kotlin, Compose, Media3 and repository structure. Maintain minSdk
24 and existing playback behavior. Firebase setup and sign-in errors must be
visible and recoverable. Preserve the existing APK signing certificate for updates.
A release version bump and publication are separate from initial integration.

## Verification

Add deterministic merge, tombstone, queue retry, hydration, and account-switch tests.
Use fake auth/cloud boundaries for failures and callbacks without a real account.
Test Firestore rules with unauthenticated, correct-UID, and different-UID requests.
Run Android compilation, lint, and the affected local test suite. Verify Google
sign-in and a backup/reinstall/restore cycle on a device before claiming live sync
works. Do not describe emulator or mock results as a successful live restore.

## Builder review

An independent read-only builder review identified stale edit resurrection,
partial playlist revisions, hydration/migration failure states, and track identity
ambiguity. The decisions above incorporate those corrections.

## Approval

The requested behavior is confirmed. Account isolation, conflict resolution,
backup scope, and offline status behavior above are proposed implementation choices
for review before product code changes.
