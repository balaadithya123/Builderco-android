# Location directory

The app ships a curated, offline place list so typeahead and the service-radius
filter work without a network call or API key.

## Places

`LocationDirectory` contains:

- Tamil Nadu cities: Chennai, Coimbatore, Cuddalore, Chidambaram, Madurai,
  Tiruchirappalli, Salem, Erode, Vellore, Kanchipuram, Thanjavur, Tirunelveli,
  Kanyakumari.
- Puducherry.
- Karnataka: Bangalore, Mysore, Mangalore.
- Chennai localities: Adyar, Anna Nagar, T. Nagar, Velachery, Vadapalani,
  Mylapore.
- Bangalore localities: Indiranagar, Koramangala, HSR Layout, Whitefield,
  Jayanagar.

Each place has `name`, `region`, `lat`, `lng`.

## Typeahead

`search(query)`:

- normalizes case and removes spaces;
- matches **prefix only** against `name + region`;
- deduplicates by name;
- returns at most 8 results.

Typing `v` must not return Thanjavur or Tirunelveli. Locality entries carry the
parent city in `region`, so `Adyar` is found without typing Chennai.

## Resolution

- `resolve("T. Nagar, Chennai")` prefers the city token, then locality aliases.
- `coordinatesOf(label)` prefers a known locality over its parent city so two
  listings in one city do not collapse to 0 km.

## Radius filter

`LocationFilter`:

- `SERVICE_RADIUS_KM = 60`.
- Filters workers/agencies to the radius, computes real distance and sorts
  ascending.
- Falls back to a case-insensitive locality token match when coordinates are
  unknown, so the list is never empty just because a place was typed manually.

## Distance labels

`formatDistance(km)`:

| Input | Label |
| --- | --- |
| `NaN` or `<= 0` | `Nearby` |
| `< 1` | `<1 km` |
| otherwise | one decimal + ` km` |

## Tests

- `LocationDirectoryTest` — prefix-only search, aliasing, coordinate choice.
- `LocationFilterTest` — haversine, radius inclusion/exclusion, sorting and
  fallback matching.
