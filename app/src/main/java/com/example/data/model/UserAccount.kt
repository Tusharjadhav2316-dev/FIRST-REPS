package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val accountStatus: String = ACCOUNT_STATUS_ACTIVE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val onboardingCompletedAt: Timestamp? = null,
    val profile: OnboardingProfile? = null,
) {
    val hasCompleteOnboarding: Boolean
        get() = onboardingCompleted && profile?.isCompleteAndValid() == true

    val initials: String
        get() = fullName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "FR" }

    val firstName: String
        get() = fullName.trim().substringBefore(" ").ifEmpty { "Friend" }

    companion object {
        const val ACCOUNT_STATUS_ACTIVE = "ACTIVE"
        const val MAX_FULL_NAME_LENGTH = 80
    }
}
