# Auth contract (email code + Google sign-in)

Status: **the backend does not implement these endpoints yet.** This document lists the
three endpoints the backend must build (spec section 9.3) so the Sign in and Verify code
screens can move off the debug fake.

## Current app-side state

- `AuthRepository` (`app/src/main/java/com/balaadithya123/app1/ui/design/auth/AuthRepository.kt`)
  declares exactly three calls:
  - `startEmailLogin(email)` -> `POST /auth/email/start`
  - `verifyEmailCode(email, code)` -> `POST /auth/email/verify`
  - `signInWithGoogleIdToken(idToken, nonce)` -> `POST /auth/google`
- `AuthResult` is `Success` (signed in), `Sent` (code accepted for delivery) or
  `Failure(message)` (diagnostics only; the UI always shows fixed copy from `strings.xml`).
- `FakeAuthRepository` is **debug-only** (`BuildConfig.DEBUG` checked in its constructor and
  in every call). It accepts code `123456` for any valid email and simulates 600 ms of
  latency. It must never ship in a release build and must never be used to fake success.
- `rememberAuthRepository()` returns the fake only when `BuildConfig.DEBUG` is true and
  `null` in release builds. Until a real `HttpAuthRepository` exists, release builds show
  the generic failure copy ("We could not send the code..." / "That code did not work...").

## 1. POST /auth/email/start

Request body:

```json
{ "email": "priya@example.com" }
```

Response: **204 No Content**.

Rules:

- **Rate limited** (per email and per IP). Suggested budget: 5 requests per email per
  15 minutes and 20 per IP per hour; return 429 when exceeded without revealing whether
  the account exists.
- **Same response whether or not an account exists** (always 204, no account
  enumeration, no different body or message).
- Invalid email format -> 400. The client does trim + lowercase and a simple format check
  for UX only; the server is the authority and must normalise the same way.
- Sends a 6-digit numeric code by email. The code expires in **10 minutes**, allows
  **5 attempts max**, and is **single use**.
- Resend: enforce a minimum 30 second gap between sends per email on the server. The app
  shows a 30 second countdown before enabling "Resend code" and calls this endpoint again
  when it finishes.

## 2. POST /auth/email/verify

Request body:

```json
{ "email": "priya@example.com", "code": "123456" }
```

Response 200:

```json
{
  "accessToken": "<opaque or JWT access token>",
  "refreshToken": "<opaque refresh token>",
  "expiresIn": 3600,
  "user": { "id": "...", "email": "priya@example.com" }
}
```

Rules:

- `code` is exactly 6 digits.
- Expires after 10 minutes from the last `/auth/email/start` for that email.
- **5 attempts max** per code; after the fifth wrong attempt the code is invalidated and
  a new one must be requested.
- **Single use**: a successful verify consumes the code.
- Wrong, expired or exhausted code -> 4xx (for example 401/410/429). The app treats any
  non-2xx as `Failure` and shows "That code did not work. Try again." after clearing the
  six boxes.
- The exact `user` fields are owned by the backend; the app only needs enough to identify
  the signed-in user. Do not put secrets in `user`.

## 3. POST /auth/google

Request body:

```json
{ "idToken": "<Google ID token>", "nonce": "<nonce sent by the app>" }
```

Response 200: **the same token response shape as `POST /auth/email/verify`**
(`accessToken`, `refreshToken`, `expiresIn`, `user`).

Backend checks (from `03_GOOGLE_OAUTH_SETUP.md` section 5):

1. Verify the ID token with Google's official library for the backend language. Do not
   parse JWTs by hand.
2. Required checks: valid Google signature; `iss` is `accounts.google.com` or
   `https://accounts.google.com`; `aud` equals the **Web client ID**; `exp` has not
   passed; `nonce` equals the nonce sent in this request; `email_verified` is true.
3. Identify the user by the Google `sub` claim (stable), not by email alone. Link to an
   existing email account only when `email_verified` is true.
4. Issue Builderco's own session tokens. Never trust or forward Google's token as the
   session token.

App flag behaviour (per `03_GOOGLE_OAUTH_SETUP.md` section 6):

- Google not configured (`googleEnabled == false`) + debug build: the button is shown and
  tapping it shows the snackbar "Google sign-in is not set up yet." and does nothing else.
- Google not configured + release build: the button **and** the "or" divider are hidden.
- Google configured: the app runs Credential Manager (Sign in with Google) and sends
  `idToken` + `nonce` to this endpoint.

## Token storage (must be done before release)

The repository that stores tokens does not exist yet. Before any release build it MUST:

- Store `accessToken` and `refreshToken` **encrypted at rest** using one of:
  `EncryptedSharedPreferences`, or DataStore + Tink, or encryption backed by the Android
  Keystore. Plain SharedPreferences / DataStore / files are not acceptable.
- **Never log** tokens, codes, Google ID tokens or emails at info level or above.
- Never send tokens to analytics or crash reporting.
- Never print or persist the Google ID token.
- **Clear all tokens** from storage on sign out.
- Use HTTPS only for all three endpoints. Authenticated calls send the access token as
  `Authorization: Bearer <accessToken>`; refresh handling is owned by the real repository.

## Error handling contract for the client

- Any 2xx: `start` -> `Sent`; `verify` / `google` -> `Success`.
- Any 4xx/5xx/network/timeout: `Failure`. The screens never show backend-supplied error
  text; they map `Failure` to the fixed strings `send_failed` / `wrong_code`.
- The client never logs request bodies or responses.
