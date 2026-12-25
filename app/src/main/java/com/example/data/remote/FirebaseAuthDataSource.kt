package com.example.data.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface GoogleAuthOutcome {
    data class Success(val user: FirebaseUser) : GoogleAuthOutcome
    data object Cancelled : GoogleAuthOutcome
    data class Failure(val userMessage: String) : GoogleAuthOutcome
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = Firebase.auth,
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthOutcome {
        auth.currentUser?.let { return GoogleAuthOutcome.Success(it) }
        val activity = context.findActivity()
            ?: return GoogleAuthOutcome.Cancelled
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            return GoogleAuthOutcome.Cancelled
        }

        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val user = result.user
                if (user != null) {
                    GoogleAuthOutcome.Success(user)
                } else {
                    GoogleAuthOutcome.Cancelled
                }
            } else {
                GoogleAuthOutcome.Cancelled
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            GoogleAuthOutcome.Cancelled
        } catch (_: Exception) {
            GoogleAuthOutcome.Cancelled
        }
    }

    suspend fun signInWithGoogleInteractive(context: Context): GoogleAuthOutcome {
        val activity = context.findActivity()
            ?: return GoogleAuthOutcome.Failure("Unable to open Google Sign-In right now. Please try again.")
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            Log.e(TAG, "default_web_client_id missing from generated resources")
            return GoogleAuthOutcome.Failure("Sign-in configuration is incomplete. Please contact support.")
        }

        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val user = result.user
                if (user != null) {
                    GoogleAuthOutcome.Success(user)
                } else {
                    GoogleAuthOutcome.Failure("Could not finish signing in. Please try again.")
                }
            } else {
                GoogleAuthOutcome.Failure("Unexpected sign-in response. Please try again.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            GoogleAuthOutcome.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available for Credential Manager", e)
            GoogleAuthOutcome.Failure("No Google account found on this device. Add a Google account and try again.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error during sign-in", e)
            GoogleAuthOutcome.Failure("Unable to connect to Google Sign-In. Check your internet connection and try again.")
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Google Sign-In failed", e)
            val isNetwork = e.message?.contains("network", ignoreCase = true) == true
            GoogleAuthOutcome.Failure(
                if (isNetwork) {
                    "Unable to connect. Check your internet connection and try again."
                } else {
                    "We couldn't sign you in right now. Please try again in a moment."
                },
            )
        }
    }

    suspend fun signOut(context: Context) {
        val credentialManager = CredentialManager.create(context.applicationContext)
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                auth.signOut()
            }
        }
    }

    private companion object {
        const val TAG = "Auth"
    }
}
