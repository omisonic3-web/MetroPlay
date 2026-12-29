# MetroPlay — clean Android and Android TV rebuild

## Goal

Build a new MetroPlay application experience for Android phones/tablets and Android TV, using InnerTubeX as the YouTube/YouTube Music API and stream-extraction layer.

InnerTubeX is a Kotlin Multiplatform library, not a ready-made music application. The MetroPlay project owns the application UI, navigation, playback service integration, persistence, settings, and platform-specific behavior.

## Repository strategy

- Work on the isolated branch `rewrite/metroplay-innertubex`.
- Do not modify or merge the existing mobile redesign or MetroPlay TV pull requests as part of this rewrite.
- Keep the existing `main` branch and current application builds intact until the replacement is validated.
- Build the replacement in a clean, separately scoped application module so it can be developed and tested without deleting the current app.

## Platforms and application IDs

- Android phone/tablet: `com.metrolist.music` to preserve the established package identity.
- Android TV: `com.metrolist.music.tv` so both applications can be installed side by side.
- TV UI must support D-pad navigation, visible focus states, remote-control playback, and Leanback launcher discovery.

## Architecture direction

- Kotlin and Jetpack Compose for the Android application UI.
- Shared domain/data layer around InnerTubeX.
- Android Media3/ExoPlayer integration for audio/video playback and media sessions.
- Separate phone and TV presentation/navigation layers, sharing repositories and playback logic.
- Explicit lifecycle, cancellation, error, and authentication handling.
- No secrets, cookies, SAPISID values, PO tokens, or signed media URLs in logs.

## Initial functional scope

1. Home/discovery shelves.
2. Search with songs, artists, albums, and playlists.
3. Artist, album, playlist, and podcast pages where supported by InnerTubeX.
4. Queue, playback controls, seek, repeat, shuffle, and background playback.
5. Library and saved content.
6. Lyrics where available.
7. Account/session support with secure storage and explicit user consent.
8. Android TV home, search, library, queue, and full-screen player optimized for remote use.

## Licensing

InnerTubeX is licensed under GNU GPL v3. The application must preserve required license notices and comply with GPL v3 obligations when distributed. Review all upstream dependency licenses before release.

## Validation gates

- Confirm dependency resolution and compatible Gradle/Kotlin/Android Gradle Plugin versions.
- Compile the clean Android app module.
- Run unit tests for repositories and playback state.
- Verify Android phone navigation and background playback.
- Verify Android TV launcher visibility and complete D-pad-only navigation.
- Produce separate APKs for phone and TV.
- Do not merge the rewrite into `main` until both builds and device tests pass.


## Updated implementation decision — 2026-12-29

The repository audit confirmed that the retained `:androidApp` and `:shared` modules already contain the complete Metrolist playback stack, Media3 `MusicService`, player connection/state, queue handling, library, navigation, and the original functional settings screens. Reimplementing those systems in the clean shell would duplicate mature code and risk losing existing behavior.

Therefore, the functional application baseline remains `:androidApp` + `:shared`. The MetroPlay visual redesign should be integrated into the existing shared player/navigation/settings presentation while preserving its existing view models, player session, service, repositories, and preference storage. The standalone `:metroplay-app` is currently a UI/InnerTubeX integration preview only; it is not the release application and must not be presented as feature-complete.

The dedicated MetroPlay workflow now compiles three targets: the phone preview, the TV preview, and `:androidApp:assembleStandardDebug` as the functional reference baseline. The original debug APK uses the `.debug` application ID suffix and is intended for side-by-side testing, not as an in-place update.

### Updated validation gates

- Build the preview phone and TV variants and the functional reference app.
- Integrate the MetroPlay visual system into the existing shared `PlayerScreen` and existing settings navigation without replacing playback logic.
- Verify real queue, seek, previous/next, shuffle/repeat, lyrics, sleep timer, media notification, and background playback.
- Validate portrait and landscape layouts on a device; verify TV D-pad focus separately.
- Preserve the original application ID and signing continuity for any eventual in-place update.
- Keep PR #7 draft and do not merge until the redesigned functional app—not only the preview shell—passes these gates.
