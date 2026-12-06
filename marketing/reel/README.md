# Builderco — 30s Android reel

A vertical motion-graphics ad for **Builderco for Android**, built as a deterministic HTML timeline and rendered to MP4.

**Output:** `out/Builderco-Android-Reel-30s.mp4` — 1080×1920, 30fps, 30s, H.264 + AAC, fast-start.
**Poster:** `out/poster.jpg`

## Design

- Warm alabaster + coral + sage + amber, all in the app's actual brand palette.
- Space Grotesk / Plus Jakarta Sans (the app's own fonts) paired with Instrument Serif italic for classic emphasis.
- 3D phone mockups, an extruded app-icon logo, glass panels, blueprint grid, paper grain, ruler ticks.
- Scene changes are camera cuts through a warm light bloom: a soft coral flash, a light sweep and a shock ring hide the cut, while the next scene flies in from depth and settles. No hard geometry crosses the copy. Every transition lands on the generated sound bed.
- Hero objects (phone, trust stamp, ranking rows, rate cards, chat bubbles) arrive from negative Z so they read as elevated above the page, then keep floating.
- A thin coral progress rail fills across the 30s.
- Copy is short and sound-off readable, inside Reels/TikTok safe zones (top 120px and bottom 240px kept free of critical content).

## Storyboard

| Time | Scene | Copy |
|---|---|---|
| 0–5s | Hook | **GOOD WORKERS. NO GAMBLE.** — verified local pros, ranked by trust |
| 5–10s | Discover | **THE GOOD ONES, NEAR YOU.** — real people, real reviews |
| 10–15s | Ranking | **RANKED BY TRUST.** — 5-tier trust score, not paid placement |
| 15–20s | Connect | **TALK DIRECT.** — call or WhatsApp the worker, no runaround |
| 20–25s | Records | **FAIR RATES. PROOF OF WORK.** — rate guide, passbook, reminders |
| 25–30s | End card | **BUILT ON TRUST.** — Get it for Android |

Worker names, reviews, rates and job slips are taken from the app's seed directory (`SeedDirectory.kt`), so the UI in the reel matches the product.

## Preview

Open `index.html` in a browser. It loops with the soundtrack available via the **Sound** button.

Static frame: `index.html?t=12.5&paused=1` (seconds).
Clean frame for screenshots: `index.html?t=12.5&paused=1&render=1`.

## Rebuild

Requirements: Node 20+, Microsoft Edge (or edit the executable path in `render.mjs`).

```bash
npm install
npm run audio     # writes out/builderco-bed.wav
npm run render    # writes out/Builderco-Android-Reel-30s.mp4
npm run verify    # layout / safe-zone / dead-frame QA → out/qa.json
```

Render a quick slice:

```powershell
$env:FRAMES="90"; npm run render
```

`npm run check` writes 6 QA stills to `out/stills/` and prints layout bounds.

## Customise

- **Copy / CTA:** edit the six `<section class="scene">` blocks in `index.html`. The end-card CTA is the `.cta` line in scene 6.
- **Timing:** each animation uses an absolute `--d` / `animation-delay` in seconds. Scenes start at 0/5/10/15/20/25s; the light cut blooms from 4.70 + n·5 and peaks on the cut. If you change the duration, update the scene starts, bloom times, audio cues and the 30s seek limit.
- **Audio:** `audio.mjs` synthesises an original bed (warm pads, soft pulse, whooshes, UI ticks, end chime) — no samples or licensing. Swap in a trending track in an editor if you prefer; the MP4 is already muxed.
- **CTA:** the app is private/not on Google Play yet, so the end card says **Get it for Android** instead of a fake Play badge. When it ships, add the official badge, store link and a QR code.

## Files

```
index.html          the whole animation (one file, no runtime dependencies)
audio.mjs           procedural 30s soundtrack → out/builderco-bed.wav
render.mjs          headless Edge → JPEG frames → ffmpeg → MP4
check.mjs           layout/overflow QA + stills
verify.mjs          safe-zone / scene / dead-frame QA (writes out/qa.json)
assets/fonts/       Space Grotesk, Plus Jakarta (from the app) + Instrument Serif (OFL)
out/                final MP4, poster, soundtrack
```
