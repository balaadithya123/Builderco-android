# Android ↔ Web data parity

This document tracks which parts of the native Android app talk to the same
backend as the web app, and which parts are still device-local. It is a working
checklist, not a guarantee — anything marked **verify** must be exercised against
the live project with a real account before release.

## Shared backend

The native app uses the exact same production systems as the web app:

| Config | Value | Source |
| --- | --- | --- |
| Supabase URL | `https://mjwuksdnbewdayhssacc.supabase.co` | `app/build.gradle.kts` (`SUPABASE_URL`) |
| Supabase publishable key | `sb_publishable__ULoko…Nu3w` | `app/build.gradle.kts` (`SUPABASE_PUBLISHABLE_KEY`) |
| Vercel API | `https://builderco.vercel.app` | `app/build.gradle.kts` (`VERCEL_BASE_URL`) |

The web app resolves the same values in `client/lib/supabase.ts`.

### How the native app talks to them

- **Auth** — direct Supabase GoTrue (`SupabaseAuthClient.kt`): password sign-in,
  sign-up, token refresh, sign-out.
- **Reads** — direct PostgREST (`SupabaseRecordClient.kt`): `workers`,
  `agencies`, `/auth/v1/user`.
- **Realtime** — Supabase Realtime over `postgres_changes`
  (`SupabaseRealtimeSocket.kt`).
- **Mutations that need service-role** — the Vercel API
  (`VercelApiClient.kt`), which holds the server-only keys. The publishable key
  on device can never bypass RLS.

## Feature parity matrix

| Feature | Native entry point | Backend used | Status |
| --- | --- | --- | --- |
| Customer / worker / agency auth | `LoginScreen`, `AuthGateScreen` | Supabase GoTrue (direct) | Wired |
| Worker directory / search | `HomeScreen`, `SearchScreen` | Vercel `/api/workers` + Supabase reads/realtime | Wired |
| Worker profile view | `WorkerProfileScreen` | Supabase PostgREST | Wired |
| Worker profile edit | `WorkerDashboardScreen` | Supabase save + reconcile (`SupabaseRepository`) | Wired |
| Agency dashboard | `AgencyDashboardScreen` | Vercel `/api/agencies/dashboard` | Wired |
| Agency team / projects | `AgencyTeamAndProjectsScreens` | Vercel `/api/agencies/*` | Wired |
| Worker availability | `WorkerDashboardScreen` | Vercel `/api/workers/availability` | Wired |
| Worker registration / onboarding | `PortalsAndRegisterScreens`, `VoiceOnboardingScreen` | Supabase sign-up + Vercel register | Wired |
| Callback requests | `WorkerLeadsAndAccountScreens` | Local store + Vercel POST/PATCH/DELETE | Partial (see gaps) |
| AI concierge chat | `MessagesScreen` | Vercel `/api/chat` | Wired |
| Portfolio screening | `PortfolioScreenerScreen` | Vercel `/api/portfolio/screen`, `/api/workers/portfolio` | Wired |
| Work Passbook (worker view) | `WorkerPassbookScreen` | Vercel `/api/passbook/*` | Wired |
| Fair Rate Guide (worker rates) | `WorkerPassbookScreen` (rates tab) | Vercel `/api/passbook/rates` | Wired |
| Saved workers | `SavedWorkersScreen` | Local DataStore only | **Local** |
| Home reminders | `MainActivity` → `AppViewModel` | Supabase `home_items` (direct) with local cache | Wired |
| Customer job slips / bookings | `BookingsScreen` | Local DataStore only | **Local** |
| Materials & suppliers | `MaterialsScreen`, `SupplierProfileScreen` | Local seed + DataStore | **Local** |
| Supplier workspace (dashboard/catalogue/quotes/profile) | `SupplierScreens` | Local DataStore only | **Local** (see gaps) |
| Service history | `AppViewModel` | Local DataStore only | **Local** |

## Known gaps

These are persisted only on the device today, so two phones signed into the same
account will not see each other's data:

1. **Saved workers** — web keeps these in `localStorage` (`client/lib/favorites.ts`),
   so device-local is consistent with web behaviour. No server table exists.
2. **Reminders / service history** — the web app stores reminders in Supabase
   `home_items` (`client/lib/home-items.ts`, migration
   `20260921_home_reminders.sql`), and the native app now reads/writes the same
   table through `HomeItemsClient`. Service history is still device-local.
3. **Customer job slips** — the web app persists these through the Vercel
   passbook API (`/api/passbook/*`, `job_records`). The native worker passbook is
   wired, but the customer `BookingsScreen` still reads the local store.
4. **Materials & suppliers** — web reads a Supabase-backed supplier directory
   (migration `20261013000000_materials_suppliers.sql`); native still uses the
   seeded local list.
5. **Supplier workspace** — supplier rows, products, prices and profile edits are
   written only to the device DataStore. There is no `auth.users` link yet, so
   `suppliers.owner_user_id` scoping and remote catalogue sync are still to do.
   The web parity prompt defines the server contract.

## Security notes

- Because the device holds only the publishable key, **RLS is the entire
  security boundary** for direct PostgREST/Realtime access.
- `job_records` and `worker_rates` are intentionally RLS-enabled with **no
  policies** — they are only reachable through the service-role Vercel API.
  Do not add client policies for them.
- `home_items` and `maintenance_catalog` have per-user / public-read policies;
  native wiring must send the user's access token so `auth.uid()` resolves.

## How to verify

1. Create a test customer and a test worker account in the live project.
2. Sign in on the Android build and confirm directory load, profile save,
   dashboard load, availability toggle, passbook load and callback creation.
3. With the customer token, attempt to read another user's `home_items` row via
   PostgREST — it must return empty, not the row.
4. Repeat the same flow on the web app and confirm the edits appear in both.

## Follow-ups

- Reminders now sync through `home_items` (phase 3). Remaining: wire customer job
  slips to `/api/passbook/*` and materials to the `suppliers` table so they match web.
- Decide whether saved workers and materials need server tables; today web does
  not sync saved workers, so device-local is acceptable until that changes.
