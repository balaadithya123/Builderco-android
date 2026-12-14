# Release

## Debug builds

```powershell
.\gradlew.bat assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

CI publishes the debug APK as a workflow artifact from
`.github/workflows/android-debug-build.yml`.

## Signed release bundle

`.github/workflows/android-release.yml` runs on `v*` tags and manual dispatch.
It requires these repository secrets:

| Secret | Purpose |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded upload keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Key alias |
| `ANDROID_KEY_PASSWORD` | Key password |

The workflow decodes the keystore into `upload.keystore`, runs
`testDebugUnitTest`, then builds `bundleRelease` and uploads the AAB artifact.

## Versioning

- `versionCode` / `versionName` live in `app/build.gradle.kts`.
- Increment `versionCode` for every upload.
- Tag releases as `v<major>.<minor>.<patch>`.

## Rules

- Never commit keystores, passwords or `.env` files.
- Never publish an AAB built from an uncommitted working tree.
- Record user-visible changes in [`../CHANGELOG.md`](../CHANGELOG.md).
- Keep the debug and release application IDs aligned unless a separate beta
  channel is explicitly required.
