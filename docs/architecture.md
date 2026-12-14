# Architecture

## Goals

- Keep UI, domain rules and backend access separate so each can be tested alone.
- Keep one role-specific workspace per account type without duplicating shared UI.
- Treat the device as untrusted: the publishable Supabase key can never bypass RLS.

## Layers

```text
MainActivity
  └── role app shell (customer | worker | agency | supplier)
        └── screens (Compose)
              └── AppViewModel / AppViewModelPortal
                    ├── data/domain   pure rules
                    ├── data/local    DataStore cache
                    └── data/remote   Supabase + Vercel clients
                          └── data/model  shared serializable models
```

### `data/model`

Serializable models and enums used by every layer: `Worker`, `WorkerRate`,
`RateUnit`, `Supplier`, `SupplierProduct`, `Agency`, `AuthSession`, `UserRole`,
`PersistedAppData` and the dashboard/chat payloads.

### `data/domain`

Pure, unit-testable logic with no Android or network dependencies:

- `PassbookLogic` — rate stats, fair-rate guide, rupee formatting.
- `MaterialsLogic` — categories, pincode matching, supplier filtering.
- `HomeRemindersLogic` — overdue/due-soon calculations.
- `Validation.kt` (`ContactValidation`) — phone/email/pincode validation.
- `LocationDirectory` — curated places with coordinates and prefix search.
- `LocationFilter` — 60 km haversine filter and distance calculation.
- Ranking/quality rules used by the directory.

### `data/local`

`LocalStoreRepository` wraps DataStore and exposes `PersistedAppData` as a flow.
It is the source of truth for device-local features and a cache for remote data.

### `data/remote`

- `SupabaseAuthClient` — sign-up, sign-in, refresh, sign-out.
- `SupabaseRecordClient` — PostgREST reads for workers, agencies and metadata.
- `SupabaseRealtimeSocket` — `postgres_changes` subscriptions.
- `SupabaseRepository` — reconciles remote rows into the local store.
- `VercelApiClient` — service-role mutations (workers, agencies, passbook,
  portfolio, callbacks, voice, home items).
- `HomeItemsClient`, `AiRepository`, `HttpClientProvider` — supporting clients.

Never put a service-role key in the app. Mutations that need it go through the
Builderco API.

### `data/seed`

Bundled sample directory used for first-run and offline demos.

## UI

- `ui/navigation/NavRoutes.kt` defines type-safe `AppRoute` destinations.
- `ui/navigation/RoleAppShells.kt` owns the four role shells and their bottom
  navigation islands.
- `ui/screens/<role>` contains screens owned by that role. Public profile screens
  live with the role they describe.
- `ui/screens/shared` contains auth, registration, materials and rate-guide
  screens used by more than one role.
- `ui/components` contains reusable UI. `ui/components/design` holds the design
  system primitives.
- `ui/i18n` holds the string interface and language packs.
- `ui/theme` holds the dark-first palette and typography.

## State flow

1. `MainActivity` creates `LocalStoreRepository`, `SupabaseRepository` and
   `AppViewModel`.
2. `AppViewModel` exposes `AppUiState` (persisted data + transient UI state).
3. A signed-in session sets `activeRolePreference`, which selects the role shell.
4. Screens call view-model methods; methods update DataStore first for instant UI,
   then sync to Supabase/Vercel and reconcile the response.
5. Realtime events update the local store, which recomposes affected screens.

## Security boundary

- Device access uses the Supabase **publishable** key, so RLS is the boundary.
- `job_records` and `worker_rates` are service-role-only; the app reaches them
  through `/api/passbook/*`.
- `home_items` is per-user; requests must include the user token so `auth.uid()`
  resolves.
- Supplier ownership is intended to be enforced by
  `suppliers.owner_user_id = auth.uid()`; see the web parity prompt for the
  server-side contract.

## Known local-only areas

Saved workers, customer job slips and the materials directory are still device
local. See [`android-db-parity.md`](android-db-parity.md) for the current parity
matrix and follow-ups.
