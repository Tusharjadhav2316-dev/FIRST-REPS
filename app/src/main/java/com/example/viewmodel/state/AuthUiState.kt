package com.example.viewmodel.state

import com.example.data.model.UserAccount

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(
        val uid: String,
        val userAccount: UserAccount,
        val hasLoadedAccount: Boolean = false,
        val isSyncingProfile: Boolean = false,
        val profileLoadError: String? = null,
        val isSavingOnboarding: Boolean = false,
        val onboardingError: String? = null,
        val isSavingProfile: Boolean = false,
        val profileError: String? = null,
        val profileSaveSuccessMessage: String? = null,
    ) : AuthUiState
}

data class AuthActionState(
    val isSigningIn: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)
