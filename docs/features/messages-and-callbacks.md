# Messages and callbacks

## Tabs

`MessagesScreen` is a two-tab surface:

| Index | Tab | Purpose |
| --- | --- | --- |
| 0 | Concierge | AI-assisted chat that matches workers and answers service questions |
| 1 | Callbacks | Customer callback requests and their status |

The screen uses a segmented control and keeps both tabs in one scroll surface.
Callback counts appear as a badge on the relevant tabs.

## Post a Need removed

The old **Post a Need** broadcast flow was removed entirely:

- no third tab;
- no need composer state;
- no need guard around callbacks;
- `postNeedTab` and its translations were deleted from `AppStrings`,
  `AppStringsSouthPack` and `AppStringsHindiKnPack`.

The customer path is now concierge chat or a callback request, not a broadcast
need.

## Concierge

- Messages are held in `AppUiState.chatMessages`.
- The local matcher is deterministic and works offline.
- When the remote assistant is available, the view model calls the Builderco
  chat API; failures fall back to the local matcher with a visible notice.

## Callbacks

- Created from the customer surface and stored locally, then synced through the
  Builderco callback API when a session exists.
- Statuses are updated from the customer and agency/worker sides.
- `CallbackRequest` is the shared model.

## Voice

The concierge can be driven by the voice assistant (`voice/`). Voice actions
reuse the same navigation routes and callback creation path.

## Tests

Manual matrix:

1. Open Messages — only Concierge and Callbacks are present.
2. Send a concierge message with no network — local fallback reply appears.
3. Create a callback — it appears in the Callbacks tab and survives relaunch.
4. Update a callback status — the change persists.
