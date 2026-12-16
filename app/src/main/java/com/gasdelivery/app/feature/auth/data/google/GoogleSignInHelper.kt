package com.gasdelivery.app.feature.auth.data.google

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.gasdelivery.app.BuildConfig
import com.gasdelivery.app.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

sealed interface GoogleSignInOutcome {
    data class Success(val idToken: String) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class NotConfigured(val message: String) : GoogleSignInOutcome
    data class Failed(val message: String) : GoogleSignInOutcome
}

/**
 * Modern Android Credential Manager wrapper for explicit "Continue with Google" Sign-In.
 * Uses [GetSignInWithGoogleOption] so Android always opens the full Google account picker
 * without One-Tap cooldown or NoCredentialException failures.
 */
object GoogleSignInHelper {

    fun resolveWebClientId(context: Context): String {
        val fromBuildConfig = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (fromBuildConfig.isNotBlank()) return fromBuildConfig

        // Static R.string reference prevents R8 resource shrinking from stripping default_web_client_id
        val fromGoogleServices = runCatching {
            context.getString(R.string.default_web_client_id).trim()
        }.getOrDefault("")
        if (fromGoogleServices.isNotBlank()) return fromGoogleServices

        return ""
    }

    suspend fun signIn(context: Context): GoogleSignInOutcome {
        val clientId = resolveWebClientId(context)
        if (clientId.isBlank()) {
            return GoogleSignInOutcome.NotConfigured(
                "Firebase Console → Authentication → Sign-in method → Google চালু করে SHA-1 যুক্ত করুন এবং নতুন google-services.json ডাউনলোড করুন (Enable Google Sign-In in Firebase Console)."
            )
        }

        val activityContext = context.findActivity() ?: context

        return try {
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(clientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInOutcome.Success(googleToken.idToken)
            } else {
                GoogleSignInOutcome.Failed("Unexpected Google credential type.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInOutcome.Failed(
                if (BuildConfig.DEBUG) {
                    "No Google account available for debug build. Make sure a Google account is signed in on this phone and test on the Release build (registered SHA-1)."
                } else {
                    "এই ফোনে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। ফোনের Settings → Accounts এ Google অ্যাকাউন্ট যুক্ত করুন।"
                }
            )
        } catch (e: Exception) {
            GoogleSignInOutcome.Failed(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
