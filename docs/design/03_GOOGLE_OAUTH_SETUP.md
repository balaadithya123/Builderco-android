# Google sign-in setup for Builderco (native Android)

Status: **not configured yet.** Build everything behind a flag so the app works without it (section 6). Follow this document exactly; do not use the deprecated `GoogleSignInClient` / `play-services-auth` sign-in API. Use **Credential Manager** with **Sign in with Google**.

Always check developer.android.com/identity/sign-in/credential-manager-siwg-implementation for the current dependency versions when you build. At the time this was written that page listed `androidx.credentials:credentials:1.7.0-alpha03` and `credentials-play-services-auth` at the same version; you may use the latest STABLE versions of both instead. The `googleid` library version comes from Google Maven (`com.google.android.libraries.identity.googleid:googleid`).

## 1. What you need from me (the owner)
You (OpenCode) cannot create these. Ask me for them, and tell me exactly which step I must do:
- A Google Cloud project.
- The **Web client ID** (looks like `1234567890-abc.apps.googleusercontent.com`).
- Confirmation that an **Android OAuth client** exists for each signing key (section 2.C).

## 2. Google Cloud Console steps (done by the owner)
**A. Project and consent screen** (Google Auth Platform)
1. console.cloud.google.com, create or choose a project.
2. Google Auth Platform > Branding: app name `Builderco`, user support email, app logo, developer contact email. (Brand verification is required for the app name to show on the consent screen.)
3. Audience: choose External. Keep it in Testing while developing and add every tester's Gmail as a Test user. Move to In production when ready to launch.
4. Data access: add ONLY the basic scopes `openid`, `email`, `profile`. These are non-sensitive; no extra Google review is needed for them.

**B. Web application client (server client ID)**
1. Google Auth Platform > Clients > Create client > Application type **Web application**, name `Builderco Web (server)`.
2. No redirect URI is required for ID-token verification. Copy the **Client ID**. This is `WEB_CLIENT_ID`. Do NOT use the client secret in the app. The secret stays on the backend if it is ever needed.

**C. Android client(s)** (needed so Google trusts the app; its ID is NOT put in the code)
1. Create client > Application type **Android**.
2. Package name = the app's `applicationId` (read it from `app/build.gradle(.kts)`; do not guess).
3. SHA-1 certificate fingerprint. You need ONE Android client per signing key:
   - Debug key: `keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android` (Windows: `%USERPROFILE%\.android\debug.keystore`), or run `./gradlew signingReport` and read the SHA1 for the `debug` variant.
   - Release / upload key: the same command on your release keystore.
   - Google Play App Signing key: Play Console > Your app > Test and release > App integrity > App signing > copy the SHA-1 of the **App signing key certificate**.
4. Changes can take a few minutes to start working.

## 3. App configuration (OpenCode does this)
1. Add to `local.properties` (never commit this file): `GOOGLE_WEB_CLIENT_ID=` (empty until the owner supplies it).
2. In `app/build.gradle.kts`: read it and expose `buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$value\"")` and `buildConfigField("boolean", "GOOGLE_SIGNIN_ENABLED", "${value.isNotBlank()}")`. Enable `buildFeatures { buildConfig = true }`.
3. Dependencies: `androidx.credentials:credentials`, `androidx.credentials:credentials-play-services-auth`, `com.google.android.libraries.identity.googleid:googleid` (versions per the note at the top).
4. Add an `AuthRepository` method `signInWithGoogleIdToken(idToken: String, nonce: String)`. Do not invent the backend URL; follow spec section 9.

## 4. Client code (use this shape; adapt names to the project)
```kotlin
// Create once per screen/Activity scope
private val credentialManager = CredentialManager.create(context)

fun generateSecureRandomNonce(byteLength: Int = 32): String {
    val bytes = ByteArray(byteLength)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
}

suspend fun signInWithGoogle(activityContext: Context): GoogleResult {
    val nonce = generateSecureRandomNonce()
    // Button flow: shows the account chooser even if no account was used before.
    val option = GetSignInWithGoogleOption.Builder(serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID)
        .setNonce(nonce)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
    return try {
        val response = credentialManager.getCredential(context = activityContext, request = request)
        val cred = response.credential
        if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val google = GoogleIdTokenCredential.createFrom(cred.data)
            GoogleResult.Success(idToken = google.idToken, nonce = nonce, email = google.id, name = google.displayName)
        } else GoogleResult.Error("Unexpected credential type")
    } catch (e: GetCredentialCancellationException) {
        GoogleResult.Cancelled            // user closed the sheet: do nothing, no error message
    } catch (e: NoCredentialException) {
        GoogleResult.NoAccount            // show: "Add a Google account to this phone and try again."
    } catch (e: GetCredentialException) {
        GoogleResult.Error(e.message)     // show generic friendly error, log the type (never the token)
    } catch (e: GoogleIdTokenParsingException) {
        GoogleResult.Error("Invalid token")
    }
}
```
Rules: pass an **Activity** context (not application context). The WEB client ID is used as `serverClientId`, never the Android client ID. Send `idToken` and `nonce` to the backend over HTTPS. Never log, print or persist the Google ID token.

## 5. Backend (must exist before Google sign-in can be switched on)
The backend verifies the token. The app must NOT decide that a user is who they say they are.
1. Verify the ID token with Google's official library for the backend language (for example `google-auth-library` for Node, `google-api-python-client`/`google-auth` for Python, `google-api-client` for Java). Do not parse JWTs by hand.
2. Required checks: valid Google signature; `iss` is `accounts.google.com` or `https://accounts.google.com`; `aud` equals the **Web client ID**; `exp` not passed; `nonce` equals the nonce the app sent for this request; `email_verified` is true.
3. Identify the user by the Google `sub` claim (stable), not by email alone. Link to an existing email account only when `email_verified` is true.
4. Issue Builderco's own session tokens. Never trust or forward Google's token as the session.

## 6. Feature flag behaviour (important: Google is not configured yet)
- `GOOGLE_SIGNIN_ENABLED` is true only when `GOOGLE_WEB_CLIENT_ID` is non-empty.
- Flag false + **debug** build: show the "Continue with Google" button exactly as designed; tapping shows a snackbar `Google sign-in is not set up yet.` and does nothing else.
- Flag false + **release** build: hide the button AND the "or" divider above it.
- Flag true: run section 4, then call the backend.

## 7. Test checklist (owner + OpenCode)
- Phone has a Google account and Google Play services (emulator image must be "Google APIs / Play Store").
- Debug build: SHA-1 of the debug keystore is registered in an Android client for the exact `applicationId`.
- Account used is in the Test users list while the consent screen is in Testing.
- Cancel the sheet: nothing happens. Airplane mode: friendly error. No Google account: the NoAccount message.
- Sign out and in again works. Backend rejects a replayed token (nonce mismatch).

## 8. Common errors
| Symptom | Usual cause |
|---|---|
| `NoCredentialException` / "No credentials available" | No Google account on device, SHA-1 or package name not matching an Android client, or console change not yet propagated |
| Developer error / code 10 | Wrong client ID type (used Android ID as serverClientId) or SHA-1 mismatch |
| Works in debug, fails from Play | Play App Signing SHA-1 not registered (section 2.C step 3) |
| Account chooser shows then fails | Email is not in Test users while in Testing mode |
