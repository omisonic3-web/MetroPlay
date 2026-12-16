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
