# Builderco premium UI - strict spec

Words: **MUST / NEVER** are binding. Values live in `design-tokens.json` (exact) and per-screen structure in `screens.json`. Pictures in `assets/reference` are the visual truth. If the picture and a number disagree, the JSON wins and you tell me.

## 1. Scope
1. Change the visual layer only. Keep ViewModels, repositories, DI, navigation routes, API clients and DB untouched, except where section 9 says to add auth wiring.
2. MUST NOT delete existing features. MUST NOT rename public classes used elsewhere without updating every usage.
3. Where the new design has no equivalent for an existing element, keep the element and style it with the tokens.
4. Delivered screens in this task: Home, Sign in, Verify code. Phase 5 restyles all others using the same components.

## 2. Stack rules
1. Jetpack Compose + Material 3 as the base. Wrap everything in `BuilderTheme`. Do not use Material default colours, shapes or typography anywhere visible.
2. Kotlin only for new code. Immutable UI state (`@Immutable`/`@Stable` data classes), unidirectional data flow, state hoisting.
3. New dependencies allowed: `dev.chrisbanes.haze` (backdrop blur, check the current stable version), `androidx.credentials` + `credentials-play-services-auth` + `googleid`. Anything else requires asking me.
4. Theme objects are the ONLY place raw colours, sizes and font sizes appear. Composables read from `BuilderTheme`. A hard-coded `Color(0x...)`, `.dp` literal for a token value, or `fontSize` literal outside the theme files is a FAIL.

## 3. Visual system
1. Colours exactly as `design-tokens.json > color`. Orange `#CF4510` is the only accent. Green is allowed ONLY for availability dot, verified badge and the WhatsApp glyph. Nothing else may be coloured: no per-trade colours, no blue, mint, yellow or pink.
2. Text on the cream background that is smaller than 18.66dp bold or 24dp regular MUST use `ink`, `ink2` or `accentText (#B23A0B)`. NEVER use `#CF4510` for small text on cream (3.94:1, fails). Contrast values I measured are in the JSON.
3. Typography: Plus Jakarta Sans only, weights 500/600/700/800. Map the styles in the JSON to a `BuilderTypography` object. Prices, ETA and timers use tabular figures (`fontFeatureSettings = "tnum"`). The rupee sign MUST render in this font (it does).
4. Icons: Phosphor vector drawables from `assets/icons/android`. Tint with `LocalContentColor`/explicit tint; duotone drawables keep their 20% layer. NEVER mix in Material Icons, emojis or another icon set. A drawable missing from the pack: ask me.
5. Spacing from the scale only (4, 8, 12, 16, 20, 24, 32). Screen gutter 20. Section gap 32. All left edges of titles, cards and the first carousel item align at the 20 gutter.
6. Copy: use the strings in `screens.json` exactly; put every string in `strings.xml` (no hard-coded text).

## 4. Tile system (the core component)
`BuilderTile(icon, size = 64.dp | 52.dp, selected = false)`.
1. Shape: rounded rect, radius = 34% of size (64 gives 22, 52 gives 18). Glyph = 47% of size.
2. Surface (not selected): vertical-ish gradient 160 degrees `#FFFFFF` to `#F2E9DE`; inner top highlight (radial white 70% fading by 60% height); 1dp inset white top line; inner bottom shade `rgba(120,80,50,.18)` over the lowest 6dp; 1dp outer stroke `line`; soft drop shadow from the JSON. Glyph colour `ink`, duotone weight.
3. Selected: gradient `#3A2A21` to `#1A1411`, glyph `fill` weight white, ring = 2dp white then 2dp ink outside it. The label under it becomes weight 800 with a 28x3dp accent underline.
4. Press: scale 0.95 with the standard easing (180ms). No colour change on press.
5. ONE tile design for every category, material and decorative use. No per-category colour, ever.
6. Build the surface with a cached `Brush` per size (`remember`), drawn with `drawBehind`. No `Modifier.blur`, no nested Boxes per layer beyond what is needed.

## 5. Glass
1. `GlassSurface` (cards, header buttons, sheet): gradient fill (alpha .90 to .55, angle 155) + 1dp top inner highlight + 1dp white 60% inner stroke + 1dp outer `line` stroke + soft shadow from the JSON. NO blur on these.
2. `GlassNavBar` is the ONLY blurred element: real backdrop blur about 26dp with saturation about 1.9 (Haze `hazeEffect` over a `hazeSource` wrapping the scrolling content) on API 31 and above; below API 31, or when the device has blur disabled, use white at 88% alpha. The fill gradient is `navGlass` from the JSON, so the content behind MUST be visible through it. Add the bottom content padding described in `screens.json`.
3. The sign-in sheet is gradient glass without blur.
4. If Haze causes any measurable jank on a mid-range device, drop to the fallback on that device class and tell me.

## 6. Layout: the "svh" rules (nothing may fall off the screen)
1. Edge-to-edge (`enableEdgeToEdge()`), then pad with `WindowInsets.safeDrawing` / statusBars / navigationBars. Bottom bar sits at `12dp + navigationBars inset`.
2. Screens fill the available height (`fillMaxSize`) and scroll when content is taller. Sign in and Verify code use a weighted spacer so the form sits at the bottom and nothing is cut off at 320x568dp.
3. Never use fixed screen widths. Sizes come from `fillMaxWidth()`, `weight()`, `fillMaxWidth(fraction)`, or `BoxWithConstraints` (carousel card width = `min(312.dp, maxWidth * 0.82f)`; material card = `maxWidth * 0.40f` coerced to 132..152).
4. Centre the content column with `widthIn(max = 480.dp)` on wide screens (tablets, foldables, landscape).
5. Text containers use `heightIn(min)`, never fixed `height`. Names ellipsize on one line (`maxLines = 1`, `Ellipsis`). Wordmark and prices never wrap.
6. Narrow rule: below 340dp the header hides the city text and keeps the pin and caret.
7. Test matrix, must all pass with no clipping or horizontal overflow: 320dp, 360dp, 411dp, 600dp; fontScale 1.0 and 1.3; portrait and landscape.
8. Keyboard: `imePadding()` on sign in and verify screens so the focused field and the main button stay visible.

## 7. Performance (fixes the "slow and stuttery" complaint)
1. Lists: `LazyRow/LazyColumn` with stable `key` and `contentType`. NEVER put a horizontally scrolling `Row` with `horizontalScroll` for lists.
2. No allocations in draw or composition hot paths: `remember` brushes, shapes and paths; hoist lambdas; use `derivedStateOf` for scroll-driven values; pass stable types.
3. Animate only with `graphicsLayer { alpha / translationX/Y / scaleX/Y / rotationZ }` read inside the lambda (so animation does not recompose). Never animate layout size, padding, shadows or blur radius.
4. Infinite animations (floating tiles, CTA shine, caret) MUST stop when the screen is not visible (lifecycle-aware) and when reduced motion is on.
5. Images: there are none in this design. Do not add photos. Existing network images use Coil with size-bound requests, crossfade off on lists.
6. Provide a Baseline Profile covering cold start, Home scroll and the sign-in flow if the project already has the macrobenchmark module; otherwise tell me and skip.
7. Skeleton loading: before data arrives, draw skeleton shapes with the same dimensions as the final cards, animate only alpha (0.5 to 1, 1.2s). No layout shift when data arrives. Do not block first frame on network.
8. Report: cold start time and Home scroll jank (frame stats) before and after.

## 8. Motion
Values in `design-tokens.json > motion`.
1. Entrance: alpha 0 to 1 and translationY 16dp to 0, 550ms, `CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)`, staggered as listed in `screens.json > signIn > animation`. Home does a lighter version: stagger only the first four blocks, 40ms apart.
2. Press feedback on every tappable tile/card/button (scale .95 tiles and cards, .97 buttons).
3. FloatingTiles (sign in hero): 6 decorative tiles at the positions in the reference, each loops translationY 0 to -9dp and back over 6s with ease-in-out and its own start offset and base rotation from the JSON. Hidden from accessibility (`clearAndSetSemantics {}`).
4. CTA shine: a 40%-wide white 35% gradient band skewed -18 degrees sweeps across the primary button every 5s, starting 1.2s after the screen appears.
5. Focus ring on text fields animates 200ms. OTP digits pop (scale .6 to 1, 300ms). Caret blinks 1s (hard on/off).
6. Reduced motion: if `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` show final states with no loops.
7. NEVER add other animations, parallax, bounces or confetti.

## 9. Authentication wiring
1. First inspect the existing auth code and API. NEVER invent endpoints or response shapes.
2. Create `AuthRepository` interface: `startEmailLogin(email)`, `verifyEmailCode(email, code)`, `signInWithGoogleIdToken(idToken, nonce)`. If the backend already offers equivalents, implement against them.
3. If the backend does NOT yet offer email-code login, implement a `FakeAuthRepository` for debug builds only (accepts code `123456` for any email, never compiled into release), and write `docs/AUTH_CONTRACT.md` listing the endpoints I must build:
   - `POST /auth/email/start` body `{email}` -> 204. Rate limited, same response whether or not the account exists.
   - `POST /auth/email/verify` body `{email, code}` -> `{accessToken, refreshToken, expiresIn, user}`. Code: 6 digits, expires in 10 minutes, 5 attempts max, single use.
   - `POST /auth/google` body `{idToken, nonce}` -> same token response. Backend checks in `03_GOOGLE_OAUTH_SETUP.md` section 5.
4. Token storage: encrypted (`EncryptedSharedPreferences` or DataStore + Tink or Android Keystore). NEVER log tokens, codes or emails at info level or above. No tokens in analytics. Clear all on sign out.
5. Email validation: client-side format check only for UX; the server is the authority. Trim and lowercase the email. Disable the button while sending. Resend is allowed after the 30s countdown the UI shows (use 30s unless the backend says otherwise, the picture shows 0:24 mid-countdown).
6. Google: per `03_GOOGLE_OAUTH_SETUP.md`, with the flag behaviour in its section 6.
7. Booking section on Home: show only when the existing booking source reports an active booking. NEVER show placeholder booking data in release builds.

## 10. Accessibility
1. Touch targets at least 48x48dp (visual size may stay 44dp, enlarge the clickable area).
2. Every icon-only button has `contentDescription` from `strings.xml` (Search, Location: Chennai, Save <name>, Voice search, Back). Decorative icons get `null`.
3. Category tiles: `Role.Tab`, `selected` state. Nav items: `Role.Tab`, `selected`, badge dot announced ("New updates"). Heart: toggle semantics.
4. Contrast: see section 3.2. Focus order follows visual order. Keyboard focus rings visible (3dp ink).
5. Verified badge has a description "Verified". Price reads as "900 rupees per day".
6. Support fontScale 1.3 and display size large. Support dark mode: NOT in scope; force the light theme for now and note it (do not ship a half-dark UI).
7. TalkBack walkthrough notes for Home and Sign in are part of the report.

## 11. Acceptance checklist (reply with PASS/FAIL and file + line for each)
- [ ] Phase 1-6 commits exist, one per phase.
- [ ] No raw colour, dp token value or font size outside the theme files.
- [ ] Only Plus Jakarta Sans and Phosphor icons are used.
- [ ] All tiles use the single neutral tile; no per-category colours remain anywhere.
- [ ] Home matches `home_390.png` / `home_320.png`; with an active booking matches `home_with_booking_390.png`; with no booking the section and its gap are absent.
- [ ] Sign in matches `signin_*.png`; Verify code matches `verify_code_*.png`.
- [ ] Bottom bar is real glass with content visible through it on API 31+, correct fallback below; last list item is not hidden behind it.
- [ ] No clipping or horizontal overflow at 320, 360, 411, 600dp, fontScale 1.3, landscape.
- [ ] Only graphicsLayer-based animations; reduced motion honoured; infinite animations lifecycle-aware.
- [ ] Cold start and Home scroll not worse than before (numbers attached).
- [ ] Email login and (flagged) Google login wired per section 9; `AUTH_CONTRACT.md` written if needed.
- [ ] No secrets, keystores or `local.properties` in git.
- [ ] Accessibility items in section 10 done; TalkBack notes included.
- [ ] A list of every deviation from this spec with the reason.

## 12. NEVER (removed from the old design)
Hamburger/side menu, "Post a job" pill, the EN language pill in the header, per-trade coloured tiles and gradients, Bricolage Grotesque, Inter, popup/floating ads, photos, blue/mint/yellow/pink accents, green WhatsApp outline (outline is ink, only the glyph is green), duplicate "More" entries (More lives only in the bottom bar).
