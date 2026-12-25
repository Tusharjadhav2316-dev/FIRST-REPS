package com.example.data.repository

import android.content.Context
import com.example.data.remote.FirebaseAuthDataSource
import com.example.data.remote.GoogleAuthOutcome
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authDataSource: FirebaseAuthDataSource = FirebaseAuthDataSource(),
) {
    val currentUser: FirebaseUser?
        get() = authDataSource.currentUser

    fun observeAuthState(): Flow<FirebaseUser?> = authDataSource.authStateFlow()

    suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthOutcome =
        authDataSource.attemptSilentAutoSignIn(context)

    suspend fun signInWithGoogle(context: Context): GoogleAuthOutcome =
        authDataSource.signInWithGoogleInteractive(context)

    suspend fun signOut(context: Context) = authDataSource.signOut(context)
}
