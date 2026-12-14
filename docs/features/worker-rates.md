# Worker rates

Workers publish per-service indicative ranges. Rates are separate from the
legacy single `Worker.dailyRate` field.

## Model

```kotlin
enum class RateUnit { JOB, DAY, HOUR }          // "per job", "per day", "per hour"

data class WorkerRate(
    val id: String,
    val workerId: String,
    val category: String,
    val locality: String,
    val serviceLabel: String,
    val rateMin: Int,
    val rateMax: Int,
    val rateUnit: RateUnit
)
```

Rules:

- Up to 10 rates per worker.
- `rateMin > 0`.
- `rateMax >= rateMin`.
- One of the three units.
- Saving replaces the worker's full rate set.

## Editing

The editor is the existing **Typical Rates** section of the worker Passbook
(`WorkerPassbookScreen`). Entry points:

- Worker dashboard quick action: `Rates (n)` opens the Passbook.
- Worker account: **Set Your Rates** tool row.
- Worker Passbook: the rates tab and its add/edit dialog.

The flow was deliberately not rebuilt as a new screen; the existing editor is
reused so the visual design stays consistent.

## Display

`WorkerProfileScreen` renders each rate as a range:

```text
₹1,200 – ₹1,800 per day
```

`PassbookLogic.formatRupees` owns rupee formatting. If no rates exist, the
legacy `dailyRate` is shown as a single day rate instead of an empty block.

## Backend

| Endpoint | Purpose |
| --- | --- |
| `PUT /api/passbook/rates` | Replace the signed-in worker's rate set |
| `GET /api/passbook/mine` | Worker passbook: jobs + rates |
| `GET /api/passbook/workers/:id` | Public profile: confirmed jobs + rates |
| `GET /api/rate-guide` | Fair-rate percentiles for a trade/location |

All are implemented by the Builderco API; `worker_rates` has RLS enabled with no
client policies.

## Tests

- `PassbookLogicTest` covers percentile and formatting logic.
- Add route/validation tests when changing limits or units.
