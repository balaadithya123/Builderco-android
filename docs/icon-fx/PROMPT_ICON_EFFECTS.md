# Builderco: add animated service icons in liquid glass or satin matte (icons only)

The Builderco app already exists and is built from an older version of the design. **Do not redo the redesign and do not touch anything except the service icon tiles** ("Electrician", "Plumber", "Cleaning", "Painting", "Carpenter", "Mason", "AC repair", "All services") and, optionally, the two small illustrations listed in step 8. Same layout, same copy, same data, same routes, same colours everywhere else. If you think something else needs to change, write it in the report and leave it alone.

Goal: the icons get (1) idle animations with small extra moving parts, (2) a depth effect on touch, and (3) a choice of two premium surface styles: **liquid glass** and **satin matte**. Both must feel rich and calm, never shiny-cheap or noisy.

## 0. What you have (folder `icon-effects-handoff/`)

| Path | What it is |
|---|---|
| `css/icon-effects.css` | **The implementation.** Drop-in, scoped, no dependencies. Copy it, do not rewrite or "improve" the values. |
| `demo.html` | Live reference. Open it in a browser, switch Glass / Matte / Off, hover, focus, press. Your result must behave and look the same. |
| `tokens/icon-fx-tokens.json` | Per-trade colour variables, tile and glyph sizes, animation timings. |
| `html/fx-defs.html` | A hidden inline SVG with the glyph gradients used by the glass style. Insert it **once** near the top of `<body>`. |
| `js/fx-pause.js` | Pauses the idle animations of tiles that are off-screen. |
| `reference/icons-glass-board@2x.png`, `icons-matte-board@2x.png` | Full reference renders: the 8 tiles, touch states (rest / hover / pressed), and idle-motion frames for Electrician and Plumber. |
| `reference/icons-glass-grid@2x.png`, `icons-matte-grid@2x.png` | Close crops of the 4 x 2 tile grid in each style. |

The PNGs are the visual truth. `css/icon-effects.css` is the exact code that produced them.

## 1. What it looks like

**Liquid glass.** Inspired by Apple's Liquid Glass but built from static gradients only. Each tile is a translucent-looking body in the trade colour with two coloured blobs glowing behind the surface (a strong one lower right, a hue-shifted one upper left, so it looks iridescent, not flat), a soft top lens highlight that fades out smoothly (no hard gloss band), a bright coloured caustic along the bottom edge, and a thin **specular rim** that is brightest at the top-left and bottom-right and nearly transparent at the sides. A hairline outline keeps it defined on the cream page, with a contact shadow and a long coloured ambient shadow. The glyph is a gradient "jewel" (pale top to vivid bottom) with a dark outline, a crisp light lip under it and a soft coloured shadow. On hover / focus a light sweep crosses the tile once; at rest a quiet glint passes every 10 seconds per tile, staggered so tiles never glint together. "All services" is dark glass with an orange and magenta glow and a white glyph.

**Satin matte.** Soft-touch ceramic. Two-tone satin body with a wide, edge-free light falloff from the top-left (no highlight with a visible edge, no shine), a faint trade-coloured bloom bottom right and a hint of a second hue top left, one crisp 1px top lip, soft inner shading, an inset plate line 4px inside the edge, and a trade-coloured ambient shadow. The glyph looks carved in (light lip under it). On press the tile sinks in. "All services" is a dark soft-touch tile. There is no grain texture on purpose: it made the tiles look noisy.

**Depth (both).** The glyph floats 14px above the tile (`translateZ`). On hover / keyboard focus the tile tilts (`rotateX(8deg) rotateY(-8deg)` glass, `5deg` matte) and lifts, so the glyph visibly shifts against the tile. On press it scales to .95 and the shadow shrinks (glass) or the tile sinks in (matte). Glass also brightens its rim light on hover. Hover tilt only applies on devices with a real pointer; on phones there is no sticky hover.

**Motion (idle, calm).** Each icon moves only during about 15 to 35% of its own cycle and rests the rest of the time; cycles differ so only one or two tiles move at once:

| Tile | Movement | Extra moving parts (new) |
|---|---|---|
| Electrician | bolt flickers (opacity + scale), 5.2s | **3 sparks** fly out of the bolt while it flickers |
| Plumber | wrench turns a bolt, 5.6s | **a water drop** forms at the wrench and falls after the turn |
| Cleaning | sparkle twinkles, 3.4s | **2 tiny stars** pop around it |
| Painting | roller dab, 6s | none |
| Carpenter | hammer swing, 6.4s | none |
| Mason | gentle bob, 4.8s | none |
| AC repair | air drifts, 3.8s | none |

All of this is already in `css/icon-effects.css`. You wire it up; you do not redesign it.

## 2. Do it in this order

1. **Find the tiles.** Search the repo for where the service tiles are rendered (grep for "Electrician", "Plumber", the service icon names, a services grid). List the files in your report. Do not change the tile's click target, label, `href`/route, or layout size.
2. **Add the CSS.** Copy `css/icon-effects.css` into the app's global styles (or import it once at the root). If the app uses CSS modules or Tailwind, keep this file as plain global CSS; do not convert class names. All class names are prefixed `fx-`, so there are no clashes.
3. **Restructure each tile's markup** to exactly this shape (see `demo.html` for all 8 trades):
   ```html
   <button type="button" class="fx-svc">                       <!-- the existing clickable element; keep its label, route and handlers -->
     <span class="fx-tile" aria-hidden="true" style="--tint:#FBEFC9;--deep:#7A5200;--vivid:#F5B700;--vivid2:#FF8A1F;--hi:#FFF7DC;--lo:#F1D689;--orb:rgba(245,183,0,.6);--orb0:rgba(245,183,0,0);--orb2:rgba(255,138,31,.36);--orb20:rgba(255,138,31,0);--caustic:rgba(250,212,92,.8);--gf:url(#fx-g-elec);--shadow:rgba(122,82,0,.42);--soft:rgba(122,82,0,.26);--lo-a:rgba(122,82,0,.16);--gd:2s">
       <span class="fx-sheen" aria-hidden="true"></span>      <!-- glass only uses it; harmless in matte -->
       <span class="fx-ico-wrap">
         <svg class="fx-ico fx-ico--bolt fx-fill" ...>…</svg>   <!-- fx-fill = shaped glyph that gets the gradient jewel fill in glass -->
         <span class="fx-spark fx-s1" style="--r:35deg"></span>
         <span class="fx-spark fx-s2" style="--r:82deg"></span>
         <span class="fx-spark fx-s3" style="--r:-62deg"></span>
       </span>
     </span>
     Electrician                                                <!-- the visible label stays outside the tile -->
   </button>
   ```
   - The 7 trade variable sets and the dark "All services" set are in `tokens/icon-fx-tokens.json`. Generate the inline variables from that JSON in your component (a small `tradeStyle(trade)` helper), do not hand-copy. `--gd` (glint delay, seconds) is `1.3 * tileIndex + 2`.
   - **Insert `html/fx-defs.html` once** near the top of `<body>` (or the app root template). The glass glyph fill (`--gf: url(#fx-g-<trade>)`) points at those gradients. Elements that get the fill have the class `fx-fill`: the bolt, wrench and sparkle `<svg>` elements, the two roller rectangles and the brick-wall rectangle (see `demo.html`). Line-only glyphs (hammer, wind, grid) are left without it.
   - The glyph SVG gets `class="fx-ico fx-ico--<name>"` where name is `bolt`, `wrench`, `twinkle`, `roll`, `hammer`, `bricks`, `wind` (Electrician, Plumber, Cleaning, Painting, Carpenter, Mason, AC repair). "All services" uses plain `fx-ico` with no animation modifier and the `fx-dark` class on the tile.
   - Plumber extra: `<span class="fx-drip"></span>` after the svg. Cleaning extras: two `<svg class="fx-tw fx-tw1">` / `fx-tw2` four-point stars (copy from `demo.html`).
   - Icons: use the exact SVG paths from `demo.html`. They are the same as Lucide (`zap`, `wrench`, `sparkles`, `paint-roller`, `hammer`, `brick-wall`, `wind`, `layout-grid`), so if the app already uses Lucide you may use its components, but the stroke width must be 1.8, size 28 and `fill="currentColor" fill-opacity=".2"` on the shaped glyphs plus the `fx-fill` class, as in `demo.html`.
   - Size: the effects are tuned for a **64px tile, 22px radius, 28px glyph**. If the existing tile is a different size, first try to make it 64px without breaking the grid. If that is impossible, scale the tile with `zoom: <size>/64` on `.fx-tile` (and keep the label outside) and note it in the report. Do not edit the effect values to fit.
   - Give the `<button>` a visible focus ring that is **not** clipped by the 3D tilt: `outline: 3px solid #1A1411; outline-offset: 2px` on `.fx-svc:focus-visible` (the outline is on the button, the tilt is on the inner tile).
   - The tile and glyph stay `aria-hidden`; the button's text label remains the accessible name.
4. **Variant switch.** The look is chosen by one attribute on `<html>`: `data-icon-fx="glass"` or `"matte"`. With no attribute the tiles fall back to the plain flat tile (this is the safe "off" state).
   - Default: `glass`.
   - Add a setting "Icon style: Glossy / Matte / Flat" in the app's existing settings or "More" screen (use the app's existing control style). Persist in `localStorage` key `bc.iconFx` (values `glass`, `matte`, `off`).
   - Set the attribute **before first paint** (small inline script in `<head>` or the framework's equivalent) so there is no flash of the wrong style.
   - Optional automatic fallback: if `navigator.deviceMemory <= 2` or `navigator.hardwareConcurrency <= 4` and the user has not chosen anything, default to `matte`.
5. **Pause when off-screen.** Include `js/fx-pause.js` (or port it into your framework with the same behaviour). It sets `data-fx-paused` on tiles outside the viewport and when the tab is hidden; the CSS pauses the animations for those tiles.
6. **Reduced motion.** Already handled in the CSS: with `prefers-reduced-motion: reduce` no loop, tilt or sweep runs; the surface style (glass / matte) stays. Do not add JavaScript animation. Do not remove that block.
7. **Light and dark.** The tiles are designed for the cream (#F5EEE6) page. If the existing app has a dark theme, do not invent a dark variant: keep the tile colours as they are and report how they look.
8. **Optional (small):** the banner hard-hat illustration and the pro-card cover watermark may use `class="fx-float"` (gentle 4px float, 5 to 6s, handled by the same CSS file). Skip if those elements do not exist in the app.

## 3. Hard rules (these keep the app smooth)

- Only `transform` and `opacity` are animated in loops. Never animate `box-shadow`, `filter`, `width/height`, `top/left` or `blur`. The hover shadow change is a one-off transition and is allowed.
- No `backdrop-filter`, no blur filters, no SVG filters, no canvas or WebGL. The liquid-glass look is pure gradients (about 4 static layers plus one masked rim per tile, painted once), so it is cheap. Do not "improve" it with a live blur.
- The matte colour bloom uses `color-mix()` inside an `@supports` block; browsers without it fall back to the plain satin body. Keep it that way.
- `will-change: transform` is only on the 7 glyph SVGs (already in the CSS). Do not add it anywhere else.
- Do not add a JS animation library (no GSAP, no Framer Motion, no Lottie) for this. CSS only.
- Do not change colours, sizes or timings in `icon-effects.css`. If something looks wrong, report it with a screenshot.
- Do not add photos, emoji or new icon sets.
- If the icons look janky on a low-end phone, degrade in this order and report it: (1) set `[data-icon-fx] .fx-ico{filter:none}`, (2) remove the `.fx-sheen` elements, (3) default to `matte`, (4) stop `fx-spark`/`fx-drip`/`fx-tw` extras, (5) remove the glass rim (`.fx-tile::before`).

## 4. Verify (show the evidence)

1. **Look.** Open the app at 390px width and `demo.html` side by side. Take screenshots of the services grid in glass and in matte and save them to `docs/icon-fx/`. Compare with `reference/icons-*-grid@2x.png`. The tiles must match in shape, gloss/stipple, glyph colour and shadow. (A pixel diff is only valid if the page background is the same #F5EEE6; otherwise compare by eye and with test 2.)
2. **Computed styles match the demo.** Add a Playwright test that loads `demo.html` and the app's Home page, and for each of the 8 tiles asserts that `background-image`, `box-shadow`, `border-radius`, `animation-name` of `.fx-tile` / `.fx-ico` are equal in both, in each variant. Example:
   ```js
   const pick = el => { const s = getComputedStyle(el); return [s.backgroundImage, s.boxShadow, s.borderRadius]; };
   ```
3. **Only cheap properties animate.** In a Playwright test, for every element in `.fx-svc` call `el.getAnimations()` and assert each keyframe's properties are a subset of `{transform, opacity, offset, easing, composite}`.
4. **Reduced motion.** With `reducedMotion: 'reduce'`, assert `getComputedStyle(.fx-ico).animationName === 'none'` for the 7 animated glyphs.
5. **Variant switch.** Test that toggling the setting changes `data-icon-fx`, persists after reload and has no flash (first paint already has the attribute).
6. **Performance.** In Chrome DevTools with 4x CPU throttle: record 10s on Home with the services grid visible. Idle animation, including the rare glass glint, must show no dropped frames and no paint flashing on the tiles (Rendering > Paint flashing stays quiet). Scroll the page: tiles that leave the screen must get `data-fx-paused`. Put the numbers in the report. The effect's CSS should add under 4 KB gzipped.
7. **Accessibility.** Keyboard: Tab to a tile, the focus ring is visible and not clipped, the tile tilts. Screen reader: it still reads only the trade name once. Contrast of the glyph outline against the tile behind it is at least 3:1 in both styles (measured: lowest is 3.3:1, Mason in glass; matte is at least 4.5:1); do not lighten the glyph colours or the outline.

## 5. Report (`docs/icon-fx-report.md`)

Include: files you changed; the two screenshots (glass, matte) next to the references; output of the tests above; the perf numbers; the default variant and the setting's location; anything you could not do and why. Do not claim it matches unless the screenshots and tests prove it.
