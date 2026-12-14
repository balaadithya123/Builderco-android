# Builderco Android

Native Android client for Builderco: a local-services marketplace for customers,
workers, agencies and construction-material suppliers. Phones and tablets are the
primary target.

## Stack

- Kotlin + Jetpack Compose + Material 3
- Navigation Compose with type-safe `@Serializable` routes
- DataStore Preferences for local persistence
- Supabase (GoTrue auth, PostgREST reads, Realtime) via the publishable key
- Builderco Vercel API for service-role mutations
- JUnit 4 unit tests under `app/src/test`

## Repository map

```text
app/src/main/java/com/balaadithya123/app1/
  data/
    model/      # Serializable models and enums
    domain/     # Pure logic: ranking, rates, validation, locations
    local/      # DataStore persistence
    remote/     # Supabase and Vercel clients
    seed/       # Bundled sample directory
  ui/
    components/ # Shared Compose components and design system
    screens/
      customer/ # Home, search, bookings, messages, saved, more
      worker/   # Dashboard, leads, passbook, profile, portfolio
      agency/   # Dashboard, team/projects, account
      supplier/ # Dashboard, catalogue, quotes, profile
      shared/   # Auth, registration, materials, rate guide
    navigation/ # Routes and role app shells
    i18n/       # English + South/Hindi-Kannada string packs
    theme/      # Colors, typography, theme
  voice/        # Voice assistant engine and reply templates
  MainActivity.kt
app/src/test/   # Unit tests mirroring data/domain and data/seed
docs/           # Architecture, development, testing, release, feature notes
.github/        # CI workflows, PR and issue templates
```

## Non-app folders

These live in the repository but are not part of the Android build:

- `marketing/reel/` — standalone Node script that renders a promo reel. Run it
  from that folder; it has its own `package.json`.
- `public/assets/aistudio/` — reference screenshot kept from the original
  project setup.
- `docs/` — architecture, development, testing, release and feature notes.

The Android app only needs `app/`, `gradle/`, `build.gradle.kts`,
`settings.gradle.kts` and `gradle.properties`.

## Roles

| Role | Workspace |
| --- | --- |
| Customer | Home, search, bookings, messages, saved circle |
| Worker | Dashboard, leads, passbook + typical rates, profile |
| Agency | Overview, team, projects, callbacks |
| Supplier | Dashboard, catalogue, quote requests, business profile |

## Quick start

1. Install JDK 21 and Android SDK platform 36 / build-tools 36.0.0.
2. Create `local.properties` with `sdk.dir=<Android SDK path>`.
3. Build:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Release bundles require the keystore secrets described in
[`docs/release.md`](docs/release.md).

## Documentation

- [`docs/README.md`](docs/README.md) — documentation index
- [`docs/architecture.md`](docs/architecture.md) — package boundaries and data flow
- [`docs/development.md`](docs/development.md) — local setup and commands
- [`docs/testing.md`](docs/testing.md) — test layers and manual matrix
- [`docs/release.md`](docs/release.md) — signing and release process
- [`docs/features/`](docs/features/) — feature behaviour notes
- [`CHANGELOG.md`](CHANGELOG.md) — user-visible changes and fixes

## Branching

- `main` is protected; do not push to it directly.
- One branch per task: `task/<short-name>`.
- Open a pull request; CI must pass before review.
- See [`CONTRIBUTING.md`](CONTRIBUTING.md).

## Security

Never commit secrets, keystores or `.env` files. See [`SECURITY.md`](SECURITY.md).
