# MetroPlay OTA updates

MetroPlay checks the public GitHub Release endpoint and offers the APK matching its device flavor:
- Phone: `MetroPlay-phone.apk`
- Android TV: `MetroPlay-tv.apk`

The app downloads the matching APK, verifies its SHA-256 sidecar, then opens Android's package installer. Android still requires the user to confirm installation; this is not silent installation.

## Publishing an update

1. Increase the release version by creating a new tag with the MetroPlay prefix, for example `metroplay-v0.1.1`.
2. Push the tag to GitHub: `git push origin metroplay-v0.1.1`.
3. The `MetroPlay Signed Releases` workflow builds both release variants and publishes the APKs plus SHA-256 files.
4. Installed apps detect the latest release on startup and from the Updates panel.

The workflow uses a monotonically increasing Android `versionCode` derived from the GitHub Actions run number (starting above the existing app's version code 156). The tag supplies `versionName`. The app compares `versionCode`, not the marketing version string, so it can also recognize an upgrade from the previous Metrolist-based installation.

## Required GitHub Actions secrets

In repository Settings → Secrets and variables → Actions, add:

- `KEYSTORE_PATH` (or legacy `KEYSTORE`): path to the release keystore or its base64-encoded contents.
- `KEYSTORE_PASSWORD`: keystore password.
- `KEY_ALIAS`: signing key alias.
- `KEY_PASSWORD`: signing key password.

These are the existing Android release-signing secret names used by the repository's original Android release workflow. The new MetroPlay release workflow reuses them so both app generations can be signed with the same certificate.

Create or export a keystore locally and encode it as base64. Keep the original keystore and passwords in a secure password manager; never commit them to Git. The same keystore must sign every update for a given application ID.

Example encoding commands:

PowerShell:
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("metroplay-release.jks")) | Set-Clipboard
```

Linux/macOS:
```sh
base64 -w 0 metroplay-release.jks
```

## Upgrade compatibility warning

Android permits an in-place update only when the installed package has the same application ID and is signed by the same signing certificate (or a valid signing-key rotation lineage). The phone flavor uses `com.metrolist.music`; the TV flavor uses `com.metrolist.music.tv`.

If a phone build already installed under `com.metrolist.music` was signed with a different certificate, this clean rewrite cannot update it in place. Do not publish a release or ask users to install over the existing app until the signing certificate has been checked. A different certificate requires a one-time migration/reinstall and may affect local app data.

## Security and behavior

- Release assets are fetched over HTTPS from the official repository.
- APK SHA-256 is checked before opening the installer.
- Android displays its own installation confirmation.
- The app does not download or install arbitrary branch artifacts or debug APKs.
- GitHub Releases must remain public for unauthenticated in-app update checks.
