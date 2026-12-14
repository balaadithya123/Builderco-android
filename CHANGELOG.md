# Changelog

All notable, user-visible changes to the Android app. Format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Added

- Supplier role (`UserRole.SUPPLIER`) with a four-tab workspace: Dashboard,
  Catalogue, Quotes and Business profile.
- Multi-product supplier registration: add and remove product rows (name, unit,
  price) before submitting.
- Supplier dashboard KPIs, price board and profile-completeness card.
- Supplier catalogue with add/edit/delete product dialogs.
- Stale-price rule: prices older than 14 days are flagged `STALE`.
- Worker rates discoverability: `Rates (n)` quick action on the worker dashboard
  and a **Set Your Rates** row in the worker account.
- Curated offline location directory with prefix-only typeahead.
- 60 km service-radius filter with haversine distance and human-readable distance
  labels (`Nearby`, `<1 km`, `x.x km`).
- Unit tests for contact validation, location directory, location filtering,
  passbook logic and seeded supplier pincodes.
- `docs/` structure, CI verification, PR and issue templates.

### Changed

- Registration copy and entry points now mention Supplier alongside Worker and
  Agency.
- Worker rates remain in the existing Passbook **Typical Rates** editor; no
  duplicate editor was introduced.
- Kotlin packages reorganized: screens grouped by role, data grouped by layer.

### Removed

- **Post a Need** flow (tab, composer, guard, translations and state).
- Messages is now a two-tab Concierge / Callbacks surface.

### Fixed

- Supplier compilation break after the multi-product signature change.
- Missing `SUPPLIER` branches in role `when` expressions, preference labels,
  auth metadata parsing and repository reconciliation.
- Build break from the old 10-argument `registerSupplier` callback.
- Screen imports in the role shells after the package split.

## Baseline

- UI baseline preserved on tag `ui-baseline-2026-12-14` (commit `8eb843b`).
- A separate baseline clone and matching APK live outside the repository, per
  the local backup convention.
