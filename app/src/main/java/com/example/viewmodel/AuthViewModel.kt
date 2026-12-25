package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UserAccount
import com.example.data.remote.GoogleAuthOutcome
import com.example.data.repository.AuthRepository
import com.example.data.repository.UserRepository
import com.example.viewmodel.state.AuthActionState
import com.example.viewmodel.state.AuthUiState
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _actionState = MutableStateFlow(AuthActionState())
    val actionState: StateFlow<AuthActionState> = _actionState.asStateFlow()

    private var userDocObserverJob: Job? = null
    private var activeObservedUid: String? = null
    private var autoSignInAttempted = false

    init {
        viewModelScope.launch {
            authRepository.observeAuthState().collect { firebaseUser ->
                if (firebaseUser == null) {
                    stopObservingUserAccount()
                    _authUiState.value = AuthUiState.Unauthenticated
                } else {
                    handleAuthenticatedUser(firebaseUser)
                }
            }
        }
    }

    fun attemptSilentAutoSignInOnce(context: Context) {
        if (autoSignInAttempted || authRepository.currentUser != null) return
        autoSignInAttempted = true
        viewModelScope.launch {
            when (val outcome = authRepository.attemptSilentAutoSignIn(context)) {
                is GoogleAuthOutcome.Success -> {
                    _actionState.update { it.copy(isSigningIn = false, errorMessage = null) }
                }
                is GoogleAuthOutcome.Failure -> {
                    _actionState.update { it.copy(isSigningIn = false) }
                }
                GoogleAuthOutcome.Cancelled -> {
                    _actionState.update { it.copy(isSigningIn = false) }
                }
            }
        }
    }

    fun signInWithGoogle(context: Context, nameHint: String? = null) {
        if (_actionState.value.isSigningIn) return
        _actionState.update { it.copy(isSigningIn = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val outcome = authRepository.signInWithGoogle(context)) {
                is GoogleAuthOutcome.Success -> {
                    val user = outcome.user
                    val effectiveName = nameHint?.trim()?.takeIf { it.isNotEmpty() } ?: user.displayName
                    val ensureResult = userRepository.ensureUserAccount(
                        fullNameHint = effectiveName,
                        emailHint = user.email,
                    )
                    if (ensureResult.isFailure) {
                        Log.w(TAG, "User account bootstrap encountered an error; continuing with observer.")
                    }
                    _actionState.update {
                        it.copy(
                            isSigningIn = false,
                            errorMessage = null,
                            infoMessage = "Your account is ready. Welcome to First Reps!",
                        )
                    }
                }
                GoogleAuthOutcome.Cancelled -> {
                    _actionState.update { it.copy(isSigningIn = false) }
                }
                is GoogleAuthOutcome.Failure -> {
                    _actionState.update {
                        it.copy(
                            isSigningIn = false,
                            errorMessage = outcome.userMessage,
                        )
                    }
                }
            }
        }
    }

    fun updateAccountFullName(fullName: String, onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        val currentState = _authUiState.value as? AuthUiState.Authenticated ?: run {
            onResult(false, "Please sign in first.")
            return
        }
        val trimmed = fullName.trim()
        if (trimmed.isEmpty()) {
            onResult(false, "Please enter your name.")
            return
        }
        viewModelScope.launch {
            _authUiState.update { state ->
                if (state is AuthUiState.Authenticated) state.copy(isSyncingProfile = true, profileError = null) else state
            }
            val result = userRepository.updateFullName(currentState.uid, trimmed)
            result.fold(
                onSuccess = {
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated) {
                            state.copy(
                                isSyncingProfile = false,
                                userAccount = state.userAccount.copy(fullName = trimmed),
                                profileError = null,
                            )
                        } else {
                            state
                        }
                    }
                    onResult(true, null)
                },
                onFailure = {
                    val friendly = "Unable to save your name right now. Check your internet connection and try again."
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated) {
                            state.copy(isSyncingProfile = false, profileError = friendly)
                        } else {
                            state
                        }
                    }
                    onResult(false, friendly)
                },
            )
        }
    }

    fun signOut(context: Context, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            stopObservingUserAccount()
            authRepository.signOut(context)
            _actionState.value = AuthActionState()
            _authUiState.value = AuthUiState.Unauthenticated
            onComplete()
        }
    }

    fun clearActionMessages() {
        _actionState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    private fun handleAuthenticatedUser(firebaseUser: FirebaseUser) {
        val uid = firebaseUser.uid
        if (uid.isBlank()) {
            _authUiState.value = AuthUiState.Unauthenticated
            return
        }

        val seedAccount = UserAccount(
            uid = uid,
            fullName = firebaseUser.displayName?.trim().takeUnless { it.isNullOrEmpty() } ?: "First Reps Member",
            email = firebaseUser.email?.trim().orEmpty(),
            accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
        )

        if (_authUiState.value !is AuthUiState.Authenticated ||
            (_authUiState.value as? AuthUiState.Authenticated)?.uid != uid
        ) {
            _authUiState.value = AuthUiState.Authenticated(
                uid = uid,
                userAccount = seedAccount,
                isSyncingProfile = true,
            )
        }

        if (activeObservedUid == uid && userDocObserverJob?.isActive == true) return
        stopObservingUserAccount()
        activeObservedUid = uid

        userDocObserverJob = viewModelScope.launch {
            userRepository.ensureUserAccount(
                fullNameHint = seedAccount.fullName,
                emailHint = seedAccount.email,
            ).onFailure {
                Log.w(TAG, "Unable to verify user doc on login.")
            }

            userRepository.observeUserAccount(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing user account", firestoreError ?: error)
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == uid) {
                            state.copy(
                                isSyncingProfile = false,
                                profileError = "Unable to sync your profile right now. You can keep exploring.",
                            )
                        } else {
                            state
                        }
                    }
                }
                .collect { account ->
                    if (account != null) {
                        _authUiState.update { state ->
                            if (state is AuthUiState.Authenticated && state.uid == uid) {
                                state.copy(
                                    userAccount = account,
                                    isSyncingProfile = false,
                                    profileError = null,
                                )
                            } else {
                                state
                            }
                        }
                    } else {
                        _authUiState.update { state ->
                            if (state is AuthUiState.Authenticated && state.uid == uid) {
                                state.copy(isSyncingProfile = false)
                            } else {
                                state
                            }
                        }
                    }
                }
        }
    }

    private fun stopObservingUserAccount() {
        userDocObserverJob?.cancel()
        userDocObserverJob = null
        activeObservedUid = null
    }

    override fun onCleared() {
        super.onCleared()
        stopObservingUserAccount()
    }

    private companion object {
        const val TAG = "AuthVM"
    }
}
