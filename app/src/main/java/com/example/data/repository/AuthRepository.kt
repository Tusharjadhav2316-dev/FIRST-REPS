package com.example.data.repository

import android.content.Context
import com.example.data.remote.FirebaseAuthDataSource
import com.example.data.remote.GoogleAuthOutcome
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AuthSessionUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
)

interface AuthSessionGateway {
    val currentSession: AuthSessionUser?
    fun observeSession(): Flow<AuthSessionUser?>
    suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthOutcome
    suspend fun signInWithGoogle(context: Context): GoogleAuthOutcome
    suspend fun signOut(context: Context)
}

class AuthRepository(
    private val authDataSource: FirebaseAuthDataSource = FirebaseAuthDataSource(),
) : AuthSessionGateway {
    val currentUser: FirebaseUser?
        get() = authDataSource.currentUser

    override val currentSession: AuthSessionUser?
        get() = currentUser?.toSessionUser()

    fun observeAuthState(): Flow<FirebaseUser?> = authDataSource.authStateFlow()

    override fun observeSession(): Flow<AuthSessionUser?> =
        observeAuthState().map { it?.toSessionUser() }

    override suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthOutcome =
        authDataSource.attemptSilentAutoSignIn(context)

    override suspend fun signInWithGoogle(context: Context): GoogleAuthOutcome =
        authDataSource.signInWithGoogleInteractive(context)

    override suspend fun signOut(context: Context) = authDataSource.signOut(context)

    private fun FirebaseUser.toSessionUser(): AuthSessionUser = AuthSessionUser(
        uid = uid,
        displayName = displayName,
        email = email,
    )
}
