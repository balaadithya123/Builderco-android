# Development

## Requirements

- JDK 21 (CI uses Temurin 21; the app targets Java 17 bytecode)
- Android SDK platform 36 and build-tools 36.0.0
- Windows PowerShell 5.1, macOS or Linux shell
- A connected device or emulator for installs

## First-time setup

1. Clone the repository.
2. Create `local.properties` in the project root:

```properties
sdk.dir=C\:\\path\\to\\Android\\Sdk
```

3. Confirm the Gradle wrapper is executable. On Windows use `gradlew.bat`.

`local.properties`, keystores, `.env` files and build outputs are ignored.

## Commands

```powershell
# Compile only (fast feedback)
.\gradlew.bat compileDebugKotlin

# Unit tests
.\gradlew.bat testDebugUnitTest

# Debug APK
.\gradlew.bat assembleDebug

# Install on the connected device
.\gradlew.bat installDebug

# Everything CI runs
.\gradlew.bat testDebugUnitTest assembleDebug
```

The debug APK path is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Working with the codebase

- Put pure rules in `data/domain` and add a JUnit test under
  `app/src/test/.../data/domain`.
- Keep screen state inside the screen; put shared state in `AppViewModel`.
- Use `AppRoute` for navigation; do not pass unstable objects through routes.
- Reuse `ui/components` and `ui/theme`; do not introduce a parallel design system.
- When adding user-visible text, update the `AppStrings` interface and every
  language pack together.
- Do not add network calls directly in composables.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| `SDK location not found` | `local.properties` points at the SDK |
| Gradle daemon memory errors | `gradle.properties` heap settings |
| Build succeeds but PowerShell exits 1 | Check the log for `BUILD SUCCESSFUL`; some wrappers map banners to exit 1 |
| Device not listed | `adb devices`; accept the USB debugging prompt |
| Stale Compose preview | Re-run `compileDebugKotlin` |

## Branching and commits

- Branch from the latest `main`: `task/<short-name>`.
- Keep commits small and descriptive.
- Open a pull request; do not push to `main`.
- See [`../CONTRIBUTING.md`](../CONTRIBUTING.md).
