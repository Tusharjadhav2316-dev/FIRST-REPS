package com.example.data.repository

import com.example.data.model.OnboardingProfile
import com.example.data.model.OnboardingValidation
import com.example.data.model.UserAccount
import com.example.data.remote.UserAccountRemoteDataSource
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val firestoreDataSource: UserAccountRemoteDataSource,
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

    suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        val validationError = OnboardingValidation.validateProfileForUpdate(fullName, profile)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        return firestoreDataSource.completeOnboarding(userId, fullName.trim(), profile)
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        val validationError = OnboardingValidation.validateProfileForUpdate(fullName, profile)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        return firestoreDataSource.updateProfile(userId, fullName.trim(), profile)
    }
}
