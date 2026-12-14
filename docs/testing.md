# Testing

## Automated

```powershell
.\gradlew.bat testDebugUnitTest
```

Tests live in `app/src/test/java/com/balaadithya123/app1/` and mirror the
production packages:

- `data/domain` — validation, location directory/filter, passbook and rate logic.
- `data/seed` — seeded directory invariants (city pincode prefixes).

Guidelines:

- Domain logic must be testable without Android or network access.
- Add a regression test with every bug fix.
- Prefer table-driven tests for formatting and validation rules.
- Keep tests deterministic; never use real customer data.

## CI

`.github/workflows/android-verify.yml` runs on pull requests and task branches:

1. JDK 21
2. Android SDK platform 36 / build-tools 36.0.0
3. `testDebugUnitTest`
4. `assembleDebug`

`.github/workflows/android-debug-build.yml` publishes a debug APK artifact for
`main`/`master`/`mobile-app`.

## Manual device matrix

Run on a phone and a tablet, portrait and landscape.

| Area | Steps | Expected |
| --- | --- | --- |
| Auth | Register and sign in as each role | Correct role shell opens; sign-out returns to the landing flow |
| Location | Type a prefix in the location field | Prefix-only suggestions, capped list, no mid-word matches |
| Search | Pick a locality | Results inside 60 km, sorted by distance, readable distance labels |
| Worker rates | Edit rates in Passbook | Public profile shows the range; quick action shows the count |
| Supplier | Register with 2+ products | Dashboard, catalogue and profile show the same data |
| Supplier prices | Edit a price | Fresh badge; backdate 15 days → stale badge |
| Supplier quotes | Open Quotes tab | Empty state is clear; no crash |
| Materials | Filter by category/pincode | Matching suppliers only |
| Messages | Open Messages | Concierge and Callbacks tabs; no Post a Need |
| Passbook | Create/settle a job slip | Amounts and statuses persist |
| Theme | Toggle light/dark | Both themes remain readable |
| Rotation | Rotate each main screen | No clipped controls or lost form state |

## Release smoke test

Before publishing a release bundle:

1. Install the signed build on a clean device.
2. Sign in with a real test account for each role.
3. Confirm directory load, profile save, rates save, passbook load and supplier
   catalogue edits.
4. Confirm no secrets or debug logs appear in release builds.
