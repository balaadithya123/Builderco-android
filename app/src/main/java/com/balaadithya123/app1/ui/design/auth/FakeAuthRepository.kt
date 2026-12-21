package com.balaadithya123.app1.ui.design.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.balaadithya123.app1.BuildConfig
import kotlinx.coroutines.delay

/**
 * DEBUG-ONLY stand-in for the auth backend described in docs/design/AUTH_CONTRACT.md.
 *
 * Accepts code 123456 for any valid email and simulates 600 ms of latency.
 * Guarded by [BuildConfig.DEBUG] in the constructor and in every call so it can
 * never return a fake success in a release build. Never log emails, codes or
 * tokens here (or anywhere else).
 */
class FakeAuthRepository : AuthRepository {

    init {
        check(BuildConfig.DEBUG) {
            "FakeAuthRepository is debug-only and must never be constructed in release builds."
        }
    }

    override suspend fun startEmailLogin(email: String): AuthResult {
        if (!BuildConfig.DEBUG) return AuthResult.Failure("debug_only")
        val normalized = normalizeEmail(email)
        if (!isValidEmail(normalized)) return AuthResult.Failure("invalid_email")
        delay(LATENCY_MS)
        return AuthResult.Sent
    }

    override suspend fun verifyEmailCode(email: String, code: String): AuthResult {
        if (!BuildConfig.DEBUG) return AuthResult.Failure("debug_only")
        if (!isValidEmail(normalizeEmail(email))) return AuthResult.Failure("invalid_email")
        delay(LATENCY_MS)
        return if (code == DEMO_CODE) AuthResult.Success else AuthResult.Failure("invalid_code")
    }

    override suspend fun signInWithGoogleIdToken(idToken: String, nonce: String): AuthResult {
        if (!BuildConfig.DEBUG) return AuthResult.Failure("debug_only")
        if (idToken.isBlank() || nonce.isBlank()) return AuthResult.Failure("invalid_token")
        delay(LATENCY_MS)
        return AuthResult.Success
    }

    private companion object {
        const val DEMO_CODE = "123456"
        const val LATENCY_MS = 600L
    }
}

/**
 * Debug builds fall back to [FakeAuthRepository] until the backend in
 * docs/design/AUTH_CONTRACT.md exists. Release builds get null on purpose so
 * the screens surface a generic failure instead of faking a sign-in.
 */
@Composable
fun rememberAuthRepository(): AuthRepository? = remember {
    if (BuildConfig.DEBUG) FakeAuthRepository() else null
}
