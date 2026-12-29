# MetroPlay upstream synchronization — 2026-12-29

## Source and resulting history

- Upstream: `MetrolistGroup/Metrolist`
- Upstream branch: `main`
- Upstream commit imported: `e727bd74a62d572225a7cfbf05f482ce285a0902`
- MetroPlay base before sync: `7156aa461e7ce3de3deac69c0ca86db6d8ee95d6`
- Merge commit: `e5e4790ac6b177932c61eba103bde06814e8ebc4`
- Backup branch: `backup/main-before-upstream-sync-2026-12-29`

The sync branch contains the upstream main history and retains the MetroPlay main history as a merge parent. It is not a force-push to `main`.

## MetroPlay-specific changes retained

- Repository and Android app branding remains MetroPlay.
- Store listing title and descriptions remain MetroPlay-branded.
- CI jobs use GitHub-hosted Ubuntu runners instead of Blacksmith runners.
- The upstream in-app updater is disabled until MetroPlay's own signed release feed is ready.

## Validation gate before merge

1. Run upstream CI and Android debug build.
2. Review package/application ID and release signing certificate continuity.
3. Review Android manifest, release workflow, and playback-service changes.
4. Confirm the MetroPlay update mechanism does not conflict with the disabled upstream updater.
5. Check the GPL-3.0 obligations for redistributed source and binaries.

Do not merge this synchronization PR until the checks above are complete.
