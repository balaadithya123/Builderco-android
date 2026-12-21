# PROMPT FOR OPENCODE (copy everything below the line into OpenCode)

---

You are restyling an EXISTING native Android app called **Builderco** (find trusted local professionals plus Materials & Suppliers, Chennai). Do NOT rebuild the app and do NOT change its data layer, navigation graph, networking or business logic. You are changing the visual layer, adding a premium sign-in, and wiring email and Google sign-in.

## 0. Read first, in this order
1. `02_SPEC_STRICT.md` - the binding rules. Every MUST and NEVER in it is a hard requirement.
2. `design-tokens.json` and `screens.json` - exact values. Never invent a colour, size, font or radius. If a value you need is missing, STOP and ask.
3. `assets/reference/*.png` - what each screen must look like. The `assets/reference-html/*.dc.html` files hold the exact CSS behind those pictures if a number is unclear.
4. `03_GOOGLE_OAUTH_SETUP.md` - Google sign-in (not configured yet; build it behind a flag).

## 1. Before you write code (report back in 10 lines max)
- Detect the UI toolkit (Jetpack Compose or XML Views), min/target SDK, `applicationId`, and the existing auth, booking, professional, supplier and navigation code.
- If the app is Compose: follow this prompt as written. If it is Views/XML: stop and tell me, because the glass and animation specs need a Compose mapping decision.
- Find out whether a booking model and an auth API already exist. Do not invent endpoints (see spec section 9).
- Run the app once and note existing startup time and any janky screen, so you can prove you did not make it worse.

## 2. Work in these phases. Commit after each phase with a clear message. Stop and show me a screenshot set after phase 3.
**Phase 1 - Foundations.** Add fonts (`assets/fonts` to `res/font`), icon vector drawables (`assets/icons/android` to `res/drawable`, copy only the ones used, listed in `design-tokens.json`), `BuilderTheme` (Color, Type, Shape, Dimens, Motion objects built ONLY from the tokens). Remove Bricolage Grotesque and Inter usage.
**Phase 2 - Components.** `BuilderTile` (+ small variant, selected state), `GlassSurface`, `GlassNavBar` (+ orb), `SectionHeader`, `CategoryTab`, `PrimaryButton`, `OutlineButton`, `ProCard`, `MaterialCard`, `PromoCard`, `BookingCard`, `BuilderTextField`, `OtpField`, `FloatingTiles`. Add `@Preview`s at 320dp, 360dp, 411dp and fontScale 1.3 for each.
**Phase 3 - Home screen.** Rebuild Home from `screens.json > home` using existing data. Booking section MUST NOT exist when there is no active booking.
**Phase 4 - Sign in and Verify code.** `screens.json > signIn` and `verifyCode`, wired to the auth repository (spec section 9). Google flow per `03_GOOGLE_OAUTH_SETUP.md`, behind the flag.
**Phase 5 - Every other screen.** Apply the same tokens, tile, glass card, buttons, nav and fonts to Bookings, Chat, More, listing, profile and supplier screens WITHOUT changing their layout logic. Remove the old colourful per-trade tiles everywhere.
**Phase 6 - Performance and QA.** Spec sections 7 and 11. Deliver the acceptance report.

## 3. Absolute rules (short version; the spec has the full list)
- Fluid layouts only. Everything must work at 320dp wide and fontScale 1.3 with nothing clipped or off-screen. No fixed screen widths or heights.
- One font family (Plus Jakarta Sans). One icon set (Phosphor, supplied). One neutral tile system. One accent colour (#CF4510).
- Animate only alpha, translation, scale and rotation through `graphicsLayer`. Never animate size, padding, blur radius or shadows. Respect reduced motion.
- Backdrop blur ONLY on the bottom bar. Everything else is gradient glass (no blur) for speed.
- No new libraries except: Haze (backdrop blur), AndroidX Credentials + googleid (Google sign-in). Ask before adding anything else.
- Never commit secrets, client IDs from the console, keystores or `local.properties`.

## 4. Definition of done (you must prove each)
1. Screenshots (or Compose previews) of Home, Home-with-booking, Sign in, Verify code at 320dp, 360dp and 411dp, plus fontScale 1.3 at 360dp. Compare each against `assets/reference` and list every visible difference. Fix differences before reporting.
2. `./gradlew assembleDebug` passes with no new warnings from your code. Lint clean for your files.
3. Cold start and Home scroll no slower than before (report numbers or frame stats).
4. TalkBack walkthrough notes for Home and Sign in.
5. A table: each MUST in the spec with PASS or FAIL and where it is implemented.

If anything in this prompt conflicts with the existing code, do not guess: stop and ask me one specific question.
