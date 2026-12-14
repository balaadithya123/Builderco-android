# Materials and suppliers

## Customer directory

`MaterialsScreen` (shared) lists construction-material suppliers.

- Filters: material category, place, pincode.
- `MaterialsLogic` owns the category list, pincode validation and supplier
  filtering.
- Each supplier shows name, category, area/city, products, indicative prices and
  contact actions.
- `SupplierProfileScreen` shows the full catalogue and opens WhatsApp/dialer
  contact.

## Adding a supplier

The Materials screen has an **+ Supplier** action with a dialog for:

- depot name and category;
- area, city and service pincodes;
- contact person and 10-digit phone;
- one primary product (name, unit, price).

The dialog writes one `SupplierProduct`; suppliers registering through the
Supplier role can add multiple products. Both paths call `AppViewModel` and
store the row locally.

## Seed data

`data/seed/SeedDirectory.kt` provides first-run suppliers, workers and agencies.
`SeedSupplierPincodeTest` checks that seeded suppliers use the right city pincode
prefixes (Chennai `600`, Bangalore `560`).

## Persistence

- Native: local DataStore (`PersistedAppData.suppliers`).
- Web: Supabase `suppliers`, `supplier_contacts`, `supplier_products`,
  `quote_requests`.

Native remote sync is not wired yet. The parity prompt covers the Supabase
contract, supplier ownership and quote lifecycle.

## Rules

- A pincode must be 6 digits and start with a valid Indian prefix.
- Phone numbers are 10 digits, digits only.
- Prices are indicative; the final quote happens over WhatsApp.
- Stale prices (>14 days) are flagged in the supplier workspace.
