package com.balaadithya123.app1.data.remote

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.balaadithya123.app1.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.MessageDigest
import java.util.UUID

sealed interface GoogleSignInResult {
    data class Success(val idToken: String, val rawNonce: String) : GoogleSignInResult
    data class Failure(val message: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
}

/** Shows Google's account sheet and returns an ID token for Supabase. The token is never logged. */
object GoogleSignIn {
    private const val TAG = "GoogleSignIn"
    private const val SETUP_HINT =
        "Google could not verify this app. Check the Android client's package name and SHA-1 in Google Cloud."

    suspend fun request(activityContext: Context): GoogleSignInResult {
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            return GoogleSignInResult.Failure("Google sign-in is not configured in this build.")
        }
        // Google receives the SHA-256 of the nonce; Supabase receives the raw value and compares them.
        val rawNonce = UUID.randomUUID().toString()
        val hashedNonce = MessageDigest.getInstance("SHA-256")
            .digest(rawNonce.toByteArray())
            .joinToString("") { "%02x".format(it) }

        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setNonce(hashedNonce)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val credential = CredentialManager.create(activityContext)
                .getCredential(context = activityContext, request = request)
                .credential
            if (credential is CustomCredential && credential.type.contains("GOOGLE_ID_TOKEN")) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                GoogleSignInResult.Success(idToken, rawNonce)
            } else {
                GoogleSignInResult.Failure("Google returned an unexpected sign-in type.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Cancelled: ${e.message}")
            // A wrong SHA-1 also arrives as a "cancellation" with code 16, so do not hide that one.
            if (e.message.orEmpty().contains("[16]")) {
                GoogleSignInResult.Failure(SETUP_HINT)
            } else {
                GoogleSignInResult.Cancelled
            }
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No credential: ${e.message}")
            GoogleSignInResult.Failure("Add a Google account to this phone and try again.")
        } catch (e: GetCredentialException) {
            Log.w(TAG, "${e.type}: ${e.message}")
            GoogleSignInResult.Failure("Google sign-in failed. $SETUP_HINT")
        } catch (e: GoogleIdTokenParsingException) {
            Log.w(TAG, "Unreadable Google response")
            GoogleSignInResult.Failure("Could not read Google's response. Try again.")
        }
    }
}
