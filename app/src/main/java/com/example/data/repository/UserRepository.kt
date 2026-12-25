package com.example.data.repository

import com.example.data.model.UserAccount
import com.example.data.remote.FirestoreDataSource
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val firestoreDataSource: FirestoreDataSource,
) {
    fun observeUserAccount(userId: String): Flow<UserAccount?> =
        firestoreDataSource.observeUserAccount(userId)

    suspend fun ensureUserAccount(
        fullNameHint: String?,
        emailHint: String?,
    ): Result<UserAccount> =
        firestoreDataSource.ensureUserAccountExists(
            fullNameHint = fullNameHint,
            emailHint = emailHint,
        )

    suspend fun updateFullName(userId: String, fullName: String): Result<Unit> =
        firestoreDataSource.updateFullName(userId, fullName)
}
