# Local Worker Discovery (Builderco) — Android App

Native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Navigation Compose** (type-safe `@Serializable` routes), and **DataStore Preferences**.

## GitHub Setup (Keep Website & Mobile App Safe)

AI Studio's built-in GitHub sync pushes directly to the target repository's `main` branch. To avoid overwriting your existing website on `App_1` (`main`):

- **Option 1 (Recommended — New Repository):** Create a separate repository (e.g., `Builderco-Android`) and connect this AI Studio project to it. Pushing updates will trigger `.github/workflows/android-debug-build.yml` automatically and produce a downloadable `app-debug.apk` artifact.
- **Option 2 (Same Repository, Separate Branch):** Download this project as a ZIP from AI Studio and push it manually from your local machine to a dedicated branch:
  ```bash
  git init
  git checkout -b mobile-app
  git remote add origin https://github.com/balaadithya123/App_1.git
  git add .
  git commit -m "Add native Android app"
  git push -u origin mobile-app
  ```

## Features
- **Home Discovery**: Builderco brand monogram header, GPS/locality selector, floating search pill, 3x2 service category grid, featured nearby professionals with direct dialer call & availability indicators, and Trusted & Verified banner.
- **5-Tier Worker Ranking Engine (`RankingLogic`)**: Scores workers by trust status, category/query relevance, Bayesian rating, locality proximity, WhatsApp responsiveness, and confirmed Passbook jobs, with transparent exclusion reasons.
- **Bookings & Maintenance (`BookingsScreen`)**: Household maintenance reminder tracker with overdue/7-day alerts, service history log, and Work Passbook digital job slips & rate cards with WhatsApp slip sharing.
- **Messages & Concierge (`MessagesScreen`)**: Local Concierge matcher (deterministic fallback mode because Firebase AI Logic was declined), Post-a-Need broadcast matcher, and callback request tracker.
- **Materials & Rate Guide**: Construction material supplier directory with pincode matching, stale-price alerts, WhatsApp quote composer, and statistical 25th/50th/75th percentile Fair Rate Guide.
- **Trade Portals**: Voice Onboarding (`RECORD_AUDIO`), Portfolio Photo Screener (zero-permission `PickMultipleVisualMedia`), Saved Circle notes, Role registration (Worker/Agency/Supplier), and Worker & Agency dashboards.
