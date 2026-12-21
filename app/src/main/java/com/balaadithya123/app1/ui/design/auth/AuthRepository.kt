package com.balaadithya123.app1.ui.design.auth

/**
 * Outcome of an auth call. The UI maps [Failure] to fixed copy from strings.xml,
 * so [Failure.message] is for diagnostics only and must never contain secrets.
 */
sealed interface AuthResult {
    /** Signed in (verify code / Google). */
    data object Success : AuthResult

    /** Email code accepted for delivery (start email login). */
    data object Sent : AuthResult

    /** Any failure; the screens show their generic error copy. */
    data class Failure(val message: String) : AuthResult
}

/**
 * Auth boundary for the sign-in flow. The backend endpoints are specified in
 * docs/design/AUTH_CONTRACT.md; they are not implemented yet, so only
 * [FakeAuthRepository] exists (debug builds).
 */
interface AuthRepository {
    suspend fun startEmailLogin(email: String): AuthResult
    suspend fun verifyEmailCode(email: String, code: String): AuthResult
    suspend fun signInWithGoogleIdToken(idToken: String, nonce: String): AuthResult
}

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Trim and lowercase, per spec section 9.5. */
internal fun normalizeEmail(raw: String): String = raw.trim().lowercase()

/** Client-side format check for UX only; the server stays the authority. */
internal fun isValidEmail(normalizedEmail: String): Boolean = EMAIL_REGEX.matches(normalizedEmail)
