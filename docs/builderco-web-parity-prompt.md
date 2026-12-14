# Prompt: bring `builderco-web` to parity with the Android app

Paste this whole file into the `builderco-web` session as the task brief.

---

## Role & goal

You are working in `C:\Users\gayat\dev\builderco-web` (React 18 + React Router 6 + TypeScript + Vite + Tailwind + Express + Supabase). The native Android app has just shipped a set of worker-rate, location, supplier-role and navigation changes. Your job is to make the web app match those behaviours, add the missing supplier workspace, and remove the flows the Android app has dropped.

**Hard rules**

- Phones and tablets are the primary target; desktop must still work.
- Do **not** redesign existing pages. Keep the current visual language, spacing, typography and component library. Add screens/rows in the same style.
- Reuse existing components (`client/components/ui/*`, `Bc`-style cards already present) instead of creating a parallel design system.
- Every new backend mutation must go through the existing Express server (`server/routes/*`) unless it is a straightforward RLS-protected owner read/write. Never ship a service-role key to the client.
- Keep TypeScript strict (`npm run typecheck`) and add Vitest coverage for pure logic and API handlers.
- Do not change the shape of existing public endpoints consumed by the Android app (`/api/passbook/*`, `/api/workers`, `/api/rate-guide`). Extend additively.

---

## Current-state audit (read before coding)

These already exist on web — **verify and reuse, do not rebuild**:

| Area | Existing web asset | State |
| --- | --- | --- |
| Worker rates table | `supabase/migrations/20261015000000_work_passbook.sql` → `worker_rates` | Exists |
| Rate API | `server/routes/passbook.ts` → `PUT /api/passbook/rates`, `GET /api/passbook/workers/:id`, `GET /api/rate-guide` | Exists |
| Rate editor UI | `client/pages/WorkerPassbook.tsx` ("My typical rates", max 10) | Exists |
| Rates on public profile | `client/components/WorkerPassbookSection.tsx` used by `WorkerProfile.tsx` | Exists |
| Supplier tables | `20261013000000_materials_suppliers.sql` (`suppliers`, `supplier_contacts`, `supplier_products`, `quote_requests`) | Exists |
| Supplier registration | `client/pages/SupplierRegister.tsx` (multi-product rows, anon insert) | Exists |
| Supplier directory/profile | `client/pages/Materials.tsx`, `SupplierProfile.tsx` | Exists |
| Supplier admin | `client/pages/AdminSuppliers.tsx` | Exists |

These are **missing or incomplete** and are the actual work:

1. Supplier authentication, role, owner linkage and a 4-tab supplier workspace.
2. Supplier catalogue/quote management after registration.
3. Worker-rate discoverability and display parity (routes exist; entry points and cross-surface display do not).
4. Curated offline location directory, prefix typeahead, 60 km radius filter, distance formatting.
5. Removing "Post a Need".
6. Server-backed customer reviews (currently `localStorage` only in `client/lib/ratings.ts`).
7. Dashboard/navigation parity and label alignment.
8. Tests for all of the above.

---

## 1. Supplier accounts & workspace (P0 — biggest gap)

### 1.1 Why

Today `SupplierRegister.tsx` inserts a `suppliers` row with the anon key and no auth user. The row has no owner, so a supplier cannot log back in, edit prices, or see quote requests. `suppliers` also has no `owner_user_id`. Android now has a `SUPPLIER` role and a supplier workspace; web must own the real auth version.

Android currently uses a **local-only supplier session stub** (supplier row id doubles as session user id) because there is no web auth contract yet. Implement the real one here, then Android can switch to it. Do not copy the stub.

### 1.2 Database migration (new file, e.g. `20261210_supplier_accounts.sql`)

- `alter table public.suppliers add column if not exists owner_user_id uuid references auth.users(id) on delete set null;`
- `create unique index if not exists suppliers_owner_idx on public.suppliers(owner_user_id) where owner_user_id is not null;`
- Add `status text not null default 'pending' check (status in ('pending','verified','suspended','rejected'))` **or** keep `is_verified` and treat `pending` as `is_verified = false`; pick one and document it. Prefer keeping `is_verified` to avoid breaking `AdminSuppliers.tsx` and the public policy, and add `verified_at timestamptz`.
- Backfill existing verified rows; leave `owner_user_id` null for legacy rows and let admin claim them later.
- Replace the 1-hour `supplier_is_pending()` policies with owner-based policies:
  - `select`/`update`: `owner_user_id = auth.uid()` **or** `is_verified = true` for public reads.
  - `insert`: `owner_user_id = auth.uid()` and `is_verified = false`.
  - `supplier_products` / `supplier_contacts`: owner of parent supplier can CRUD; public can read children of verified suppliers.
  - `quote_requests`: supplier owner can read/update their own rows; customers can insert (keep current insert policy, add `customer_user_id uuid references auth.users(id)`).
- Add quote lifecycle columns: `status text not null default 'new' check (status in ('new','quoted','accepted','declined','closed'))`, `seller_note text`, `quoted_price numeric`, `responded_at timestamptz`, `customer_name text`, `customer_phone text`.

### 1.3 Auth / role

- Add `"supplier"` to the role union everywhere (`worker | agency | supplier | customer`).
- `SupplierRegister.tsx`:
  - Collect email + password (same pattern as `Register.tsx`).
  - `supabase.auth.signUp({ email, password, options: { data: { role: "supplier", name, phone } } })`.
  - After the session exists, insert the `suppliers` row with `owner_user_id = user.id` and `is_verified = false`, then insert contacts/products in one transaction-like sequence with clear error handling and rollback/cleanup on failure.
  - Keep the existing 3-step flow and multi-product rows; only add the account step.
- `Login.tsx`:
  - Redirect `role === "supplier"` to `/supplier/dashboard`.
  - Add a visible "Join as Supplier" link next to "Join as Worker"/"Join as Agency" (same visual weight).
- `RootRoute` in `App.tsx`: handle `role === "supplier"` redirect.
- Add a route guard component (e.g. `RequireRole role="supplier"`) used by every `/supplier/*` route; unauthenticated users go to `/login` with a return path.

### 1.4 Supplier workspace: 4 tabs, exact parity with Android

Routes (mirror these names):

| Route | Tab label | Purpose |
| --- | --- | --- |
| `/supplier/dashboard` | Dashboard | KPIs, quote requests, price board, profile completeness |
| `/supplier/catalogue` | Catalogue | Product CRUD, prices, stale warnings |
| `/supplier/quotes` | Quotes | Quote request inbox + status updates |
| `/supplier/profile` | Profile | Business details + verification status |

A persistent phone/tablet bottom nav with these 4 items (use the existing floating nav island style). Test hooks mirroring Android: `supplier_nav_dashboard`, `supplier_nav_catalogue`, `supplier_nav_quotes`, `supplier_nav_profile`.

**Dashboard**

- Header: business name, category · area · city, verified badge driven by `is_verified`.
- KPI row: quote requests count, product count, stale price count, service pincode count.
- "Quote requests" section: latest 3 with status chips and "View all".
- "Price board": each product with name, unit, formatted price, and a FRESH/STALE chip.
- **Stale rule:** `price_updated_at` older than 14 days (or null) is stale. Use the same rule on catalogue and dashboard.
- Profile completeness card: business name, category, area & city, delivery pincodes, contact phone (10+ digits), at least one product. Action → `/supplier/profile`.

**Catalogue**

- List products with name, unit, `₹` price, last updated date, stale chip.
- Add product (FAB/button), edit price, delete. Add/edit dialog fields: name, unit (bag/tonne/cubic ft/…), price.
- On save, set `price_updated_at = today`. Enforce non-empty name/unit, numeric price ≥ 0.
- Reuse the exact `SupplierProduct` contract (below).

**Quotes**

- List `quote_requests` for this supplier, newest first, with product name, quantity, pincode, customer name/phone (if present), created date.
- Actions: mark `quoted`, `accepted`, `declined`, `closed`; free-text seller note; optional quoted price.
- Empty state: "No quote requests yet".
- Optional (only if already available elsewhere): call/WhatsApp links using the existing contact helpers.

**Profile**

- Editable: business name, category, area, city, service pincodes (comma-separated), contact person, 10-digit phone (digits only, no +91), delivery radius km, description.
- Save writes the supplier row and its primary contact (`supplier_contacts`), keeping the existing contact row if present.
- Verification panel shows `is_verified` with the current copy from `AdminSuppliers.tsx`; pending suppliers see "Pending verification".

### 1.5 Supplier API additions

Add to `server/routes/` (e.g. `suppliers.ts`) and register in `server/index.ts`:

- `GET /api/supplier/me` → supplier row + products + quote counts (auth: supplier owner).
- `PUT /api/supplier/profile` → update supplier fields + primary contact.
- `POST /api/supplier/products` → create product.
- `PUT /api/supplier/products/:id` → update product.
- `DELETE /api/supplier/products/:id` → delete product.
- `GET /api/supplier/quotes` → owner's quote requests.
- `PUT /api/supplier/quotes/:id` → status/note/quoted price.
- All handlers must resolve the caller from the bearer token and scope every query by `owner_user_id`; never trust a supplier id from the body.
- Return 401/403/404 with `{ code, message }` consistent with `passbook.ts`.

**Supplier model contract** (match Android exactly):

```ts
type SupplierProduct = {
  id: string;
  name: string;
  unit: string;
  indicativePrice: number | null;   // DB: indicative_price
  priceUpdatedAt: string | null;    // ISO date, DB: price_updated_at
};

type Supplier = {
  id: string;
  name: string;
  category: string;
  description: string;
  area: string;
  city: string;
  deliveryRadiusKm: number;
  servicePincodes: string[];
  contactName: string;
  phone: string;
  rating: number;
  products: SupplierProduct[];
  isVerified: boolean;
  ownerUserId?: string;
};
```

---

## 2. Worker per-service rates (P1 — routes exist, parity does not)

### What already exists

- `worker_rates` table with `service_label`, `rate_min`, `rate_max`, `rate_unit` (`job | day | hour`), `updated_at`.
- `PUT /api/passbook/rates` replaces the caller's whole rate set (max 10), validates ranges.
- `GET /api/passbook/workers/:id` returns `rates` plus public job history.
- `WorkerPassbook.tsx` already has an inline rate editor.
- `WorkerPassbookSection.tsx` already renders "Typical rates (set by the worker)" on `WorkerProfile.tsx`.

### What is missing

1. **Discoverability.** Rates are buried in `/worker-passbook`. Add:
   - A "Rates (n)" quick-action button on `WorkerDashboard.tsx`, linking to `/worker-passbook#rates` (or `?tab=rates`).
   - A "Set your rates" row in the worker profile/account area (`Profile.tsx` or the worker settings menu).
   - On mobile, the button must be reachable without opening a overflow menu.
2. **Range display everywhere a worker is shown.** Use one formatter:
   - `₹1,200 – ₹1,800 per day` when min ≠ max.
   - `₹1,200 per job` when min = max.
   - `From ₹800 per hour` on compact cards.
   - Never render `₹0`, `0 - 0`, or a raw enum.
   - Apply to `SearchResults.tsx` worker cards, `SavedWorkers.tsx`, `RecentlyViewed.tsx`, `TrustStripWorkerCard.tsx` and `WorkerProfile.tsx`.
3. **Legacy fallback.** If `worker_rates` is empty, fall back to the legacy `workers.daily_rate` with label "per day"; do not show an empty rates block on the public profile.
4. **Editor parity.** Match Android's `WorkerPassbookScreen` rules:
   - max 10 rates;
   - `rate_unit` is one of `job | day | hour`, displayed as "per job / per day / per hour";
   - `rate_min > 0`, `rate_max >= rate_min`;
   - saving replaces the full set atomically (current API already does this);
   - clear success/error toast.
5. **Public exposure.** Ensure `GET /api/passbook/workers/:id` is called from `WorkerProfile.tsx` for every worker, not only when a "passbook" panel is expanded. Cache policy stays `public, max-age=60`.

### Tests

- Server: invalid unit, min ≤ 0, max < min, > 10 rates, replace behaviour (old rows deleted only after insert), unauthorized call.
- Client: formatter unit tests (`₹` grouping, en-dash, "From", "per day"), stale rate fallback.

---

## 3. Location setup (P1)

Android now has a **curated offline place directory** for typeahead and a hard 60 km service radius. Web currently relies on Google Places plus a `POPULAR_PLACES` list in `GoogleLocationInput.tsx` and does not show distances.

Implement a shared `client/lib/location-directory.ts` (pure, no network) that mirrors Android `LocationDirectory.kt` / `LocationFilter.kt`:

- `Place { name, region, lat, lng }`.
- Seed at minimum the Android set:
  - Tamil Nadu: Chennai, Coimbatore, Cuddalore, Chidambaram, Madurai, Tiruchirappalli, Salem, Erode, Vellore, Kanchipuram, Thanjavur, Tirunelveli, Kanyakumari; Puducherry.
  - Karnataka: Bangalore, Mysore, Mangalore.
  - Chennai localities: Adyar, Anna Nagar, T. Nagar, Velachery, Vadapalani, Mylapore.
  - Bangalore localities: Indiranagar, Koramangala, HSR Layout, Whitefield, Jayanagar.
- `search(query)`: **prefix-only** on normalized `name + region` (spaces removed, lowercase), dedupe by name, cap 8. Typing `v` must not return `Thanjavur`.
- `resolve(label)`: prefer the city token from `"Locality, City"`, then locality alias → city, then direct name.
- `coordinatesOf(label)`: prefer the locality token over the city so two listings in one city don't collapse to 0 km.
- `SERVICE_RADIUS_KM = 60`.
- `filterWorkers` / `filterAgencies`: inside radius → include with computed km, sorted ascending; unknown selected place → case-insensitive locality token fallback so the list is never empty.
- `formatDistance(km)`: `Nearby` for NaN/≤0, `<1 km` under 1, otherwise one decimal + ` km`.

Then:

- Use the directory as the local suggestion source in `GoogleLocationInput.tsx` (local results first, API suggestions after; no API key required for basic typeahead).
- Apply `filterWorkers` to `SearchResults.tsx` and `filterAgencies` to the agency directory/search, replacing any fixed `distance_km: 1.2 / 4.8` placeholders.
- Show distance chips on worker/agency cards using `formatDistance`.
- Apply the same 60 km filter to `Materials.tsx` supplier results using supplier area/city coordinates where available.
- Use the directory in `Register.tsx`, `AgencyRegister.tsx`, `SupplierRegister.tsx` location fields.
- Add `location-directory.spec.ts` covering: prefix-only search, locality alias, coordinates preference, haversine known pair, radius inclusion/exclusion, distance formatting.

---

## 4. Remove "Post a Need" (P0)

Android removed the entire Post a Need flow; the customer messages surface is now a **2-tab Concierge / Callbacks** view. Web still ships it. Remove it end to end:

- Delete `client/components/PostNeedModal.tsx`.
- `client/pages/Index.tsx`: remove import, `postNeedOpen` / `postNeedInitialCategory` state, the `openPostNeed` navigation-state handler, `<TopBar onPostNeed=...>` prop, and the `<PostNeedModal>` render.
- `client/components/TopBar.tsx`: remove the `onPostNeed` prop and both header CTA branches.
- `client/components/MobileMenu.tsx`: remove `onPostNeed`, `handlePostNeedClick`, and the menu item.
- `client/components/VoiceAssistantCall.tsx`: remove the `openPostNeed` action and its "Opened Post a Need" badge.
- `client/lib/i18n.tsx`: remove `nav.postNeed` and any Post-a-Need strings from every language pack.
- `client/pages/SupplierProfile.tsx` / any other references: remove dead references.
- `server/routes/post-a-need.ts` and its `server/index.ts` registration: delete if nothing else consumes it. Keep the callback-request flow.
- Replace the customer entry point with the existing concierge/chat + callback flow.
- Add/adjust a Vitest or Playwright assertion that `/home` renders no "Post a Need" text.

---

## 5. Server-backed customer reviews (P1)

Today `client/lib/ratings.ts` stores ratings in `localStorage` and posts a free-text note to `/api/track-record`. That is device-local and unmoderated.

Add a real table + API + UI:

- Migration `worker_reviews`:
  - `id uuid pk`, `worker_id text not null`, `customer_user_id uuid references auth.users(id)`,
  - `rating int not null check (rating between 1 and 5)`,
  - `comment text check (char_length(comment) <= 1000)`,
  - `job_id uuid references job_records(id) on delete set null`,
  - `created_at timestamptz default now()`,
  - unique `(worker_id, customer_user_id, job_id)` to stop duplicates; if `job_id` is null, enforce one review per customer/worker in the handler.
  - RLS: public select; insert only `customer_user_id = auth.uid()`; no client update/delete.
- `GET /api/workers/:id/reviews` (public, paginated) and `POST /api/workers/:id/reviews` (auth, must have a confirmed `job_record` for that worker).
- After insert, recompute `workers.avg_rating` and `workers.reviews_count` (add columns if missing) so ranking (`client/lib/search.ts`, `worker_quality`) uses real data.
- UI:
  - `WorkerProfile.tsx`: review list with reviewer first name, stars, date, comment; "Write a review" only for signed-in customers with a confirmed job.
  - Post-job prompt in `JobSlip.tsx` / `Bookings` after confirmation.
  - Replace `getComputedWorkerRating` localStorage path with server data; keep a read-through cache only.
- Moderation: add a report action that writes to the existing reports system.

---

## 6. Dashboard & navigation parity (P1)

Align labels and structure with Android; do not restyle.

**Customer bottom nav:** Home · Bookings · Messages · More.

**Worker:** Dashboard · Leads · Passbook · Profile.
- Dashboard quick actions: availability toggle, "Rates (n)", leads, profile completeness.
- "Leads" = callback requests + confirmed jobs.

**Agency:** Overview · Team · Projects · Leads (callbacks).
- Overview KPIs: team size, active projects, new callbacks, profile completeness.

**Supplier:** Dashboard · Catalogue · Quotes · Profile (section 1).

Also:
- Remove any nav item that points to a removed flow (Post a Need).
- Make login/register links role-explicit: "Join as Worker", "Join as Agency", "Join as Supplier".
- Update `i18n.tsx` keys and every language pack together; add a test that no language pack is missing a key used by the nav.

---

## 7. Verification (must all pass)

- `npm run typecheck`
- `npm run test` (Vitest)
- `npm run build`
- Manual phone-size flow:
  1. Register supplier with 2+ products → land on supplier dashboard → edit a price → dashboard shows FRESH.
  2. Backdate `price_updated_at` 15 days → dashboard/catalogue show STALE.
  3. Sign out → sign in as supplier → land on `/supplier/dashboard`, data intact.
  4. Cannot open another supplier's catalogue or quotes by changing an id in the URL/body.
  5. Worker edits rates → public profile shows the range; search cards show "From …".
  6. Type "v" in location → no Thanjavur/Tirunelveli suggestions; select Adyar → results within 60 km with distance chips.
  7. `/home` has no "Post a Need"; customer messages show Concierge and Callbacks tabs.
  8. Submit a review with a confirmed job → appears on the profile and updates the rating count.

---

## Reference: Android implementation to mirror

| Concern | Android file |
| --- | --- |
| `Supplier`, `SupplierProduct`, `WorkerRate`, `RateUnit` models | `app/src/main/java/com/balaadithya123/app1/data/model/Models.kt` |
| Supplier dashboard/catalogue/quotes/profile UI | `.../ui/screens/supplier/SupplierScreens.kt` |
| Supplier shell + 4-tab nav | `.../ui/navigation/RoleAppShells.kt`, `.../ui/components/BrandComponents.kt` |
| Supplier registration (multi-product) | `.../ui/screens/shared/PortalsAndRegisterScreens.kt` |
| Supplier product/profile mutations | `.../ui/AppViewModel.kt` (`registerSupplierAccount`, `saveSupplierProfile`, `saveSupplierProduct`, `deleteSupplierProduct`) |
| Worker rates editor | `.../ui/screens/worker/WorkerPassbookScreen.kt` |
| Rates quick actions | `.../ui/screens/worker/WorkerDashboardScreen.kt`, `WorkerLeadsAndAccountScreens.kt` |
| 2-tab messages (Post a Need removed) | `.../ui/screens/customer/MessagesScreen.kt` |
| Offline location directory + filter | `.../data/domain/LocationDirectory.kt`, `.../data/domain/LocationFilter.kt` |
| Location tests to port | `app/src/test/.../data/domain/LocationDirectoryTest.kt`, `LocationFilterTest.kt` |
| Existing parity doc | `docs/android-db-parity.md` |

## Definition of done

- A supplier can register, sign in, manage multiple products and prices, read and answer quote requests, and edit their business profile from a 4-tab workspace.
- Worker rates are editable from at least two discoverable entry points and rendered consistently across profile, search and saved lists.
- Location typeahead is prefix-based offline-first, results are hard-filtered to 60 km, and distances are human-formatted.
- Post a Need is gone from code, nav, i18n and server.
- Reviews persist in Supabase and update worker aggregates.
- All typecheck/tests/build pass, with new tests for supplier auth scoping, rate validation, location logic and review eligibility.
