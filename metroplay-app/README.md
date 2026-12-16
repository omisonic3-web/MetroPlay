# MetroPlay Android application

This is the clean application module for the MetroPlay rewrite. It is intentionally
separate from the existing upstream-derived `:androidApp` module while the new
experience is being built and validated.

## Build variants

- `:metroplay-app:assemblePhoneDebug` — `com.metrolist.music`
- `:metroplay-app:assembleTvDebug` — `com.metrolist.music.tv`

The TV variant declares Leanback support and a Leanback launcher entry point.
The phone and TV variants share the same application code and data layer.

## Data layer

InnerTubeX v0.14.0 is integrated as a pinned JitPack dependency. The
`InnerTubeProvider` owns its Ktor OkHttp transport and InnerTube client.
The next implementation step is to add typed repositories for home, search,
album, artist, playlist, queue, and stream extraction, then connect Media3
playback and persistent library storage.

This module is a starting shell, not a finished music player. The first screen
is deliberately marked as a preview until live data and playback are wired.
