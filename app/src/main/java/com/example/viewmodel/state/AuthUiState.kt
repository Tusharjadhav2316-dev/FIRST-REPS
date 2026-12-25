package com.example.viewmodel.state

import com.example.data.model.UserAccount

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(
        val uid: String,
        val userAccount: UserAccount,
        val isSyncingProfile: Boolean = false,
        val profileError: String? = null,
    ) : AuthUiState
}

data class AuthActionState(
    val isSigningIn: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)
