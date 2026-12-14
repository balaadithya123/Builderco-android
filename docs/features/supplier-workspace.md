# Supplier workspace

Suppliers are a first-class role with a four-tab workspace.

## Registration

`RegisterRoleScreen` → **Supplier** collects:

- business name and material category;
- area, city and service pincodes;
- contact person and 10-digit phone;
- one or more products (name, unit, indicative price).

Products are entered as a list (`SupplierProductInput`) and converted to
`SupplierProduct` rows on submit. Registration creates the local supplier row
and enters the supplier shell. See
[`auth-and-roles.md`](auth-and-roles.md#supplier-auth-status) for the current
auth limitation.

## Tabs

| Tab | Screen | Contents |
| --- | --- | --- |
| Dashboard | `SupplierDashboardScreen` | KPIs, quote requests, price board, completeness |
| Catalogue | `SupplierCatalogueScreen` | Products, add/edit/delete, stale warnings |
| Quotes | `SupplierQuotesScreen` | Customer quote requests (empty until backend exists) |
| Profile | `SupplierBusinessProfileScreen` | Business details, pincode coverage, verification |

Bottom navigation tags: `supplier_nav_dashboard`, `supplier_nav_catalogue`,
`supplier_nav_quotes`, `supplier_nav_profile`.

## Models

```kotlin
data class SupplierProduct(
    val id: String,
    val name: String,
    val unit: String,
    val indicativePrice: Int?,
    val priceUpdatedAt: String?   // ISO date
)

data class Supplier(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val area: String,
    val city: String,
    val deliveryRadiusKm: Int,
    val servicePincodes: List<String>,
    val contactName: String,
    val phone: String,
    val rating: Double,
    val products: List<SupplierProduct>
)
```

## Stale price rule

A product is stale when `priceUpdatedAt` is missing, unparseable, or older than
14 days. The dashboard and catalogue show `STALE`; fresh rows show `FRESH`.
Saving a price sets `priceUpdatedAt` to today.

## Persistence today

Supplier rows, products and profile edits are written to the local DataStore
through `AppViewModel`:

- `registerSupplierAccount`
- `saveSupplierProfile`
- `saveSupplierProduct`
- `deleteSupplierProduct`

The web app has Supabase tables (`suppliers`, `supplier_products`,
`quote_requests`) but no owner linkage yet. The parity prompt specifies the
`owner_user_id` migration and the supplier API endpoints.

## Not built yet

- Supplier password auth and owner-scoped RLS.
- Remote catalogue persistence.
- Quote request inbox and status updates.
- Verification workflow driven by `is_verified`.
