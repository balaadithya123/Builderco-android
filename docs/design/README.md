# Builderco OpenCode package v2

Give OpenCode the whole folder (or the zip). Paste `01_PROMPT_FOR_OPENCODE.md` as the task.

| File | What it is |
|---|---|
| `01_PROMPT_FOR_OPENCODE.md` | The task prompt to paste into OpenCode |
| `02_SPEC_STRICT.md` | Binding rules and the acceptance checklist |
| `03_GOOGLE_OAUTH_SETUP.md` | Google sign-in setup (console steps, code, backend, flag) |
| `design-tokens.json` | Exact colours, type, spacing, radii, motion, icon map |
| `screens.json` | Structure and behaviour of Home, Sign in, Verify code |
| `assets/reference/` | Target screenshots (390 and 320 wide) |
| `assets/reference-html/` | The HTML source of those screenshots (exact CSS values) |
| `assets/icons/android/` | 120 Phosphor vector drawables (ph_<name>_<weight>.xml) |
| `assets/icons/svg/` | Same icons as SVG |
| `assets/fonts/` | Plus Jakarta Sans TTFs (500, 600, 700, 800) |
| `assets/LICENSES.md` | Icon and font licences |

Known limits: the reference images are HTML renders, not Compose output. Animations, taps, the live backdrop blur and Google sign-in were not tested on a device. The sign-in and verify screens assume email + 6-digit code; the backend for that may not exist yet (spec section 9).
