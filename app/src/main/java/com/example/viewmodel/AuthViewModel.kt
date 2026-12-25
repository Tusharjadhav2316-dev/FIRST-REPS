package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingValidation
import com.example.data.model.UserAccount
import com.example.data.remote.GoogleAuthOutcome
import com.example.data.remote.friendlyFirestoreErrorMessage
import com.example.data.repository.AuthSessionGateway
import com.example.data.repository.AuthSessionUser
import com.example.data.repository.UserRepository
import com.example.viewmodel.state.AuthActionState
import com.example.viewmodel.state.AuthUiState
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
    private val authRepository: AuthSessionGateway,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _actionState = MutableStateFlow(AuthActionState())
    val actionState: StateFlow<AuthActionState> = _actionState.asStateFlow()

    private var userDocObserverJob: Job? = null
    private var activeObservedUid: String? = null
    private var activeSessionUser: AuthSessionUser? = null
    private var autoSignInAttempted = false
    private var pendingDisplayNameHint: String? = null

    init {
        viewModelScope.launch {
            authRepository.observeSession().collect { sessionUser ->
                if (sessionUser == null) {
                    stopObservingUserAccount()
                    activeSessionUser = null
                    _authUiState.value = AuthUiState.Unauthenticated
                } else {
                    activeSessionUser = sessionUser
                    handleAuthenticatedUser(sessionUser)
                }
            }
        }
    }

    fun attemptSilentAutoSignInOnce(context: Context) {
        if (autoSignInAttempted || authRepository.currentSession != null) return
        autoSignInAttempted = true
        viewModelScope.launch {
            when (authRepository.attemptSilentAutoSignIn(context)) {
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
        pendingDisplayNameHint = nameHint?.trim()?.takeIf { it.isNotEmpty() }
        _actionState.update { it.copy(isSigningIn = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val outcome = authRepository.signInWithGoogle(context)) {
                is GoogleAuthOutcome.Success -> {
                    // AuthStateListener triggers handleAuthenticatedUser(), which atomically
                    // ensures users/{uid} exists once and begins real-time observation.
                    _actionState.update {
                        it.copy(
                            isSigningIn = false,
                            errorMessage = null,
                            infoMessage = "Your account is ready. Welcome to First Reps!",
                        )
                    }
                }
                GoogleAuthOutcome.Cancelled -> {
                    pendingDisplayNameHint = null
                    _actionState.update { it.copy(isSigningIn = false) }
                }
                is GoogleAuthOutcome.Failure -> {
                    pendingDisplayNameHint = null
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

    fun retryLoadAccount() {
        val session = activeSessionUser ?: authRepository.currentSession ?: return
        stopObservingUserAccount()
        handleAuthenticatedUser(session, forceRestart = true)
    }

    fun completeOnboarding(
        draft: OnboardingDraft,
        onSuccess: () -> Unit = {},
    ) {
        val currentState = _authUiState.value as? AuthUiState.Authenticated ?: return
        if (currentState.isSavingOnboarding) return

        val validationError = OnboardingValidation.validateForSubmission(draft)
        if (validationError != null) {
            _authUiState.update { state ->
                if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                    state.copy(onboardingError = validationError)
                } else {
                    state
                }
            }
            return
        }

        val trimmedName = draft.fullName.trim()
        val profile = draft.toProfile()

        _authUiState.update { state ->
            if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                state.copy(isSavingOnboarding = true, onboardingError = null)
            } else {
                state
            }
        }

        viewModelScope.launch {
            val result = userRepository.completeOnboarding(
                userId = currentState.uid,
                fullName = trimmedName,
                profile = profile,
            )
            result.fold(
                onSuccess = {
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(
                                userAccount = state.userAccount.copy(
                                    fullName = trimmedName,
                                    onboardingCompleted = true,
                                    profile = profile,
                                ),
                                hasLoadedAccount = true,
                                isSavingOnboarding = false,
                                onboardingError = null,
                                profileError = null,
                            )
                        } else {
                            state
                        }
                    }
                    onSuccess()
                },
                onFailure = { error ->
                    val friendly = friendlyFirestoreErrorMessage(
                        error,
                        fallback = "Unable to save your beginner plan right now. Please try again.",
                    )
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(
                                isSavingOnboarding = false,
                                onboardingError = friendly,
                            )
                        } else {
                            state
                        }
                    }
                },
            )
        }
    }

    fun saveProfileChanges(
        draft: OnboardingDraft,
        onResult: (Boolean, String?) -> Unit = { _, _ -> },
    ) {
        val currentState = _authUiState.value as? AuthUiState.Authenticated ?: run {
            onResult(false, "Please sign in again to update your profile.")
            return
        }
        if (currentState.isSavingProfile) return

        val validationError = OnboardingValidation.validateForSubmission(draft)
        if (validationError != null) {
            _authUiState.update { state ->
                if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                    state.copy(profileError = validationError, profileSaveSuccessMessage = null)
                } else {
                    state
                }
            }
            onResult(false, validationError)
            return
        }

        val trimmedName = draft.fullName.trim()
        val profile = draft.toProfile()

        _authUiState.update { state ->
            if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                state.copy(
                    isSavingProfile = true,
                    profileError = null,
                    profileSaveSuccessMessage = null,
                )
            } else {
                state
            }
        }

        viewModelScope.launch {
            val result = userRepository.updateProfile(
                userId = currentState.uid,
                fullName = trimmedName,
                profile = profile,
            )
            result.fold(
                onSuccess = {
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(
                                isSavingProfile = false,
                                userAccount = state.userAccount.copy(
                                    fullName = trimmedName,
                                    profile = profile,
                                ),
                                profileError = null,
                                profileSaveSuccessMessage = "Your profile has been updated.",
                            )
                        } else {
                            state
                        }
                    }
                    onResult(true, null)
                },
                onFailure = { error ->
                    val friendly = friendlyFirestoreErrorMessage(
                        error,
                        fallback = "Unable to save your profile right now. Please try again.",
                    )
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(
                                isSavingProfile = false,
                                profileError = friendly,
                                profileSaveSuccessMessage = null,
                            )
                        } else {
                            state
                        }
                    }
                    onResult(false, friendly)
                },
            )
        }
    }

    fun updateAccountFullName(fullName: String, onResult: (Boolean, String?) -> Unit = { _, _ -> }) {
        val currentState = _authUiState.value as? AuthUiState.Authenticated ?: run {
            onResult(false, "Please sign in first.")
            return
        }
        val trimmed = fullName.trim()
        val validationError = OnboardingValidation.validateFullName(trimmed)
        if (validationError != null) {
            onResult(false, validationError)
            return
        }
        viewModelScope.launch {
            _authUiState.update { state ->
                if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                    state.copy(isSavingProfile = true, profileError = null, profileSaveSuccessMessage = null)
                } else {
                    state
                }
            }
            val result = userRepository.updateFullName(currentState.uid, trimmed)
            result.fold(
                onSuccess = {
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(
                                isSavingProfile = false,
                                userAccount = state.userAccount.copy(fullName = trimmed),
                                profileError = null,
                                profileSaveSuccessMessage = "Your name has been updated.",
                            )
                        } else {
                            state
                        }
                    }
                    onResult(true, null)
                },
                onFailure = { error ->
                    val friendly = friendlyFirestoreErrorMessage(
                        error,
                        fallback = "Unable to save your name right now. Check your internet connection and try again.",
                    )
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == currentState.uid) {
                            state.copy(isSavingProfile = false, profileError = friendly)
                        } else {
                            state
                        }
                    }
                    onResult(false, friendly)
                },
            )
        }
    }

    fun clearOnboardingError() {
        _authUiState.update { state ->
            if (state is AuthUiState.Authenticated) state.copy(onboardingError = null) else state
        }
    }

    fun clearProfileMessages() {
        _authUiState.update { state ->
            if (state is AuthUiState.Authenticated) {
                state.copy(profileError = null, profileSaveSuccessMessage = null)
            } else {
                state
            }
        }
    }

    fun signOut(context: Context, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            stopObservingUserAccount()
            activeSessionUser = null
            pendingDisplayNameHint = null
            authRepository.signOut(context)
            _actionState.value = AuthActionState()
            _authUiState.value = AuthUiState.Unauthenticated
            onComplete()
        }
    }

    fun clearActionMessages() {
        _actionState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    private fun handleAuthenticatedUser(
        sessionUser: AuthSessionUser,
        forceRestart: Boolean = false,
    ) {
        val uid = sessionUser.uid
        if (uid.isBlank()) {
            _authUiState.value = AuthUiState.Unauthenticated
            return
        }

        val resolvedDisplayName = pendingDisplayNameHint
            ?: sessionUser.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: "First Reps Member"
        pendingDisplayNameHint = null

        val seedAccount = UserAccount(
            uid = uid,
            fullName = resolvedDisplayName,
            email = sessionUser.email?.trim().orEmpty(),
            accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
        )

        val currentState = _authUiState.value
        if (forceRestart || currentState !is AuthUiState.Authenticated || currentState.uid != uid) {
            _authUiState.value = AuthUiState.Authenticated(
                uid = uid,
                userAccount = seedAccount,
                hasLoadedAccount = false,
                isSyncingProfile = true,
                profileLoadError = null,
            )
        }

        if (!forceRestart && activeObservedUid == uid && userDocObserverJob?.isActive == true) return
        stopObservingUserAccount()
        activeObservedUid = uid

        userDocObserverJob = viewModelScope.launch {
            val ensureResult = userRepository.ensureUserAccount(
                fullNameHint = seedAccount.fullName,
                emailHint = seedAccount.email,
            )

            val ensuredAccount = ensureResult.getOrNull()
            ensureResult.onFailure { error ->
                safeLogWarn("Unable to verify user doc on login.", error)
                val friendly = friendlyFirestoreErrorMessage(
                    error,
                    fallback = "We couldn't load your account right now. Please check your connection and try again.",
                )
                _authUiState.update { state ->
                    if (state is AuthUiState.Authenticated && state.uid == uid) {
                        state.copy(
                            hasLoadedAccount = false,
                            isSyncingProfile = false,
                            profileLoadError = friendly,
                        )
                    } else {
                        state
                    }
                }
                return@launch
            }

            userRepository.observeUserAccount(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    safeLogWarn("Error observing user account", firestoreError ?: error)
                    val friendly = friendlyFirestoreErrorMessage(
                        firestoreError ?: error,
                        fallback = "Unable to sync your profile right now. Please try again.",
                    )
                    _authUiState.update { state ->
                        if (state is AuthUiState.Authenticated && state.uid == uid) {
                            state.copy(
                                isSyncingProfile = false,
                                profileLoadError = if (!state.hasLoadedAccount) friendly else null,
                                profileError = if (state.hasLoadedAccount) friendly else state.profileError,
                            )
                        } else {
                            state
                        }
                    }
                }
                .collect { account ->
                    val resolved = account ?: ensuredAccount
                    if (resolved != null) {
                        _authUiState.update { state ->
                            if (state is AuthUiState.Authenticated && state.uid == uid) {
                                state.copy(
                                    userAccount = resolved,
                                    hasLoadedAccount = true,
                                    isSyncingProfile = false,
                                    profileLoadError = null,
                                )
                            } else {
                                state
                            }
                        }
                    } else {
                        _authUiState.update { state ->
                            if (state is AuthUiState.Authenticated && state.uid == uid) {
                                state.copy(
                                    hasLoadedAccount = true,
                                    isSyncingProfile = false,
                                    profileLoadError = null,
                                )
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

    private fun safeLogWarn(message: String, error: Throwable) {
        try {
            Log.w(TAG, message, error)
        } catch (_: RuntimeException) {
            // Ignore android.util.Log not mocked in JVM tests
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopObservingUserAccount()
    }

    private companion object {
        const val TAG = "AuthVM"
    }
}
