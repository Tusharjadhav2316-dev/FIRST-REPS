package com.example

import android.content.Context
import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingProfile
import com.example.data.model.UserAccount
import com.example.data.remote.GoogleAuthOutcome
import com.example.data.remote.UserAccountRemoteDataSource
import com.example.data.repository.AuthSessionGateway
import com.example.data.repository.AuthSessionUser
import com.example.data.repository.UserRepository
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.state.AuthUiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelPhase3Test {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeAuth: FakeAuthSessionGateway
    private lateinit var fakeRemote: FakeUserAccountRemoteDataSource
    private lateinit var userRepository: UserRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuth = FakeAuthSessionGateway()
        fakeRemote = FakeUserAccountRemoteDataSource(fakeAuth)
        userRepository = UserRepository(fakeRemote)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun draftFor(name: String, goal: String, days: Set<String>, availability: Int = 2): OnboardingDraft =
        OnboardingDraft(
            fullName = name,
            ageRange = "18–20",
            fitnessExperience = "Complete beginner",
            primaryGoal = goal,
            workoutLocation = "College gym",
            weeklyAvailability = availability,
            preferredWorkoutDays = days,
            workoutPreference = "Prefer working out alone",
        )

    @Test
    fun journey1_newUserCreatesAccountCompletesOnboardingAndPersists() = runTest {
        val vm = AuthViewModel(fakeAuth, userRepository)
        fakeAuth.emitSession(AuthSessionUser("uid_a", "Aarav Patel", "aarav@example.com"))
        advanceUntilIdle()

        val initialState = vm.authUiState.value as AuthUiState.Authenticated
        assertTrue(initialState.hasLoadedAccount)
        assertFalse(initialState.userAccount.hasCompleteOnboarding)

        var navigated = false
        val draft = draftFor("Aarav Patel", "Build a consistent gym habit", setOf("Monday", "Thursday"))
        vm.completeOnboarding(draft) { navigated = true }
        advanceUntilIdle()

        assertTrue(navigated)
        val completedState = vm.authUiState.value as AuthUiState.Authenticated
        assertTrue(completedState.userAccount.hasCompleteOnboarding)
        assertEquals("Build a consistent gym habit", completedState.userAccount.profile?.primaryGoal)
        assertEquals(listOf("Monday", "Thursday"), completedState.userAccount.profile?.preferredWorkoutDays)
        assertNotNull(fakeRemote.docs["uid_a"]?.onboardingCompletedAt)
    }

    @Test
    fun journey2And3_returningUserRestoresAndEditsProfilePreservingImmutableFields() = runTest {
        val completedTimestamp = Timestamp(1_700_000_000L, 0)
        val createdTimestamp = Timestamp(1_699_000_000L, 0)
        fakeRemote.docs["uid_return"] = UserAccount(
            uid = "uid_return",
            fullName = "Meera Kulkarni",
            email = "meera@example.com",
            accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
            createdAt = createdTimestamp,
            updatedAt = completedTimestamp,
            onboardingCompleted = true,
            onboardingCompletedAt = completedTimestamp,
            profile = OnboardingProfile(
                ageRange = "21–24",
                fitnessExperience = "Complete beginner",
                primaryGoal = "Improve stamina",
                workoutLocation = "Gym membership",
                weeklyAvailability = 2,
                preferredWorkoutDays = listOf("Tuesday", "Friday"),
                workoutPreference = "Open to both",
            ),
        )

        val vm = AuthViewModel(fakeAuth, userRepository)
        fakeAuth.emitSession(AuthSessionUser("uid_return", "Meera Kulkarni", "meera@example.com"))
        advanceUntilIdle()

        val restored = vm.authUiState.value as AuthUiState.Authenticated
        assertTrue(restored.userAccount.hasCompleteOnboarding)
        assertEquals("Improve stamina", restored.userAccount.profile?.primaryGoal)

        var editSuccess = false
        val updatedDraft = OnboardingDraft.fromAccount(restored.userAccount).copy(
            primaryGoal = "Build strength",
            weeklyAvailability = 3,
            preferredWorkoutDays = setOf("Monday", "Wednesday", "Friday"),
        )
        vm.saveProfileChanges(updatedDraft) { ok, _ -> editSuccess = ok }
        advanceUntilIdle()

        assertTrue(editSuccess)
        val afterEdit = vm.authUiState.value as AuthUiState.Authenticated
        assertEquals("Build strength", afterEdit.userAccount.profile?.primaryGoal)
        assertEquals(listOf("Monday", "Wednesday", "Friday"), afterEdit.userAccount.profile?.preferredWorkoutDays)
        assertEquals("Your profile has been updated.", afterEdit.profileSaveSuccessMessage)
        // Immutable fields preserved
        val stored = fakeRemote.docs["uid_return"]!!
        assertEquals("uid_return", stored.uid)
        assertEquals("meera@example.com", stored.email)
        assertEquals("ACTIVE", stored.accountStatus)
        assertEquals(createdTimestamp, stored.createdAt)
        assertEquals(completedTimestamp, stored.onboardingCompletedAt)
    }

    @Test
    fun journey4_switchingAccountsNeverLeaksDataBetweenUsers() = runTest {
        val vm = AuthViewModel(fakeAuth, userRepository)

        // Account A signs in and completes onboarding
        fakeAuth.emitSession(AuthSessionUser("uid_alice", "Alice Sharma", "alice@example.com"))
        advanceUntilIdle()
        vm.completeOnboarding(draftFor("Alice Sharma", "Build strength", setOf("Monday", "Wednesday")))
        advanceUntilIdle()

        // Sign out
        fakeAuth.emitSession(null)
        advanceUntilIdle()
        assertEquals(AuthUiState.Unauthenticated, vm.authUiState.value)

        // Account B signs in — must NOT see Alice's profile
        fakeAuth.emitSession(AuthSessionUser("uid_bob", "Bob Verma", "bob@example.com"))
        advanceUntilIdle()
        val bobInitial = vm.authUiState.value as AuthUiState.Authenticated
        assertEquals("uid_bob", bobInitial.uid)
        assertEquals("Bob Verma", bobInitial.userAccount.fullName)
        assertEquals("bob@example.com", bobInitial.userAccount.email)
        assertFalse(bobInitial.userAccount.hasCompleteOnboarding)
        assertNull(bobInitial.userAccount.profile)

        vm.completeOnboarding(draftFor("Bob Verma", "Improve stamina", setOf("Tuesday", "Saturday")))
        advanceUntilIdle()

        // Switch back to Account A — Alice's data untouched
        fakeAuth.emitSession(AuthSessionUser("uid_alice", "Alice Sharma", "alice@example.com"))
        advanceUntilIdle()
        val aliceAgain = vm.authUiState.value as AuthUiState.Authenticated
        assertEquals("Alice Sharma", aliceAgain.userAccount.fullName)
        assertEquals("Build strength", aliceAgain.userAccount.profile?.primaryGoal)
        assertEquals(listOf("Monday", "Wednesday"), aliceAgain.userAccount.profile?.preferredWorkoutDays)
    }

    @Test
    fun journey5_networkErrorPermissionDeniedAndRetryHandledGracefully() = runTest {
        val vm = AuthViewModel(fakeAuth, userRepository)

        // Offline on initial load
        fakeRemote.nextEnsureError = FirebaseFirestoreException(
            "Offline",
            FirebaseFirestoreException.Code.UNAVAILABLE,
        )
        fakeAuth.emitSession(AuthSessionUser("uid_net", "Kiran Joshi", "kiran@example.com"))
        advanceUntilIdle()

        val loadErrorState = vm.authUiState.value as AuthUiState.Authenticated
        assertFalse(loadErrorState.hasLoadedAccount)
        assertNotNull(loadErrorState.profileLoadError)
        assertTrue(loadErrorState.profileLoadError!!.contains("offline", ignoreCase = true))

        // Restore network and retry
        fakeRemote.nextEnsureError = null
        vm.retryLoadAccount()
        advanceUntilIdle()

        val recovered = vm.authUiState.value as AuthUiState.Authenticated
        assertTrue(recovered.hasLoadedAccount)
        assertNull(recovered.profileLoadError)

        // Fail onboarding save with PERMISSION_DENIED — must NOT mark complete
        fakeRemote.nextCompleteError = FirebaseFirestoreException(
            "Missing or insufficient permissions",
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
        )
        var navigated = false
        val draft = draftFor("Kiran Joshi", "Improve overall fitness", setOf("Wednesday", "Sunday"))
        vm.completeOnboarding(draft) { navigated = true }
        advanceUntilIdle()

        assertFalse(navigated)
        val afterDenied = vm.authUiState.value as AuthUiState.Authenticated
        assertFalse(afterDenied.userAccount.hasCompleteOnboarding)
        assertNotNull(afterDenied.onboardingError)
        assertTrue(afterDenied.onboardingError!!.contains("permission", ignoreCase = true))

        // Retry onboarding succeeds
        fakeRemote.nextCompleteError = null
        vm.completeOnboarding(draft) { navigated = true }
        advanceUntilIdle()
        assertTrue(navigated)
        assertTrue((vm.authUiState.value as AuthUiState.Authenticated).userAccount.hasCompleteOnboarding)
    }

    @Test
    fun duplicateSubmissionGuardAllowsOnlyOneWriteInFlight() = runTest {
        val vm = AuthViewModel(fakeAuth, userRepository)
        fakeAuth.emitSession(AuthSessionUser("uid_dup", "Dev Rao", "dev@example.com"))
        advanceUntilIdle()

        val gate = CompletableDeferred<Unit>()
        fakeRemote.completeGate = gate
        val draft = draftFor("Dev Rao", "Build a consistent gym habit", setOf("Monday", "Friday"))

        vm.completeOnboarding(draft)
        vm.completeOnboarding(draft) // second tap while first is in flight
        testDispatcher.scheduler.runCurrent()

        assertEquals(1, fakeRemote.completeOnboardingCalls)
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, fakeRemote.completeOnboardingCalls)
    }

    @Test
    fun repositoryRejectsInvalidProfileBeforeCallingRemote() = runTest {
        val invalidProfile = OnboardingProfile(
            ageRange = "invalid",
            fitnessExperience = "Complete beginner",
            primaryGoal = "Build strength",
            workoutLocation = "College gym",
            weeklyAvailability = 2,
            preferredWorkoutDays = listOf("Monday"),
            workoutPreference = "Open to both",
        )
        val result = userRepository.completeOnboarding("uid_x", "Name", invalidProfile)
        assertTrue(result.isFailure)
        assertEquals(0, fakeRemote.completeOnboardingCalls)
    }

    @Test
    fun legacyPhase2AccountWithNoOnboardingFieldsRoutesToOnboarding() = runTest {
        fakeRemote.docs["uid_p2"] = UserAccount(
            uid = "uid_p2",
            fullName = "Legacy Member",
            email = "legacy@example.com",
            onboardingCompleted = false,
            profile = null,
        )
        val vm = AuthViewModel(fakeAuth, userRepository)
        fakeAuth.emitSession(AuthSessionUser("uid_p2", "Legacy Member", "legacy@example.com"))
        advanceUntilIdle()

        val state = vm.authUiState.value as AuthUiState.Authenticated
        assertTrue(state.hasLoadedAccount)
        assertFalse(state.userAccount.hasCompleteOnboarding)
    }
}

private class FakeAuthSessionGateway : AuthSessionGateway {
    private val sessionFlow = MutableStateFlow<AuthSessionUser?>(null)

    override val currentSession: AuthSessionUser?
        get() = sessionFlow.value

    override fun observeSession(): Flow<AuthSessionUser?> = sessionFlow

    fun emitSession(user: AuthSessionUser?) {
        sessionFlow.value = user
    }

    override suspend fun attemptSilentAutoSignIn(context: Context): GoogleAuthOutcome =
        GoogleAuthOutcome.Cancelled

    override suspend fun signInWithGoogle(context: Context): GoogleAuthOutcome =
        GoogleAuthOutcome.Cancelled

    override suspend fun signOut(context: Context) {
        sessionFlow.value = null
    }
}

private class FakeUserAccountRemoteDataSource(
    private val auth: FakeAuthSessionGateway,
) : UserAccountRemoteDataSource {
    val docs = mutableMapOf<String, UserAccount>()
    private val updates = MutableStateFlow(0)

    var nextEnsureError: Exception? = null
    var nextCompleteError: Exception? = null
    var nextUpdateError: Exception? = null
    var completeGate: CompletableDeferred<Unit>? = null
    var completeOnboardingCalls: Int = 0

    override fun observeUserAccount(userId: String): Flow<UserAccount?> =
        updates.map { docs[userId] }

    override suspend fun ensureUserAccountExists(
        fullNameHint: String?,
        emailHint: String?,
    ): Result<UserAccount> {
        nextEnsureError?.let { return Result.failure(it) }
        val uid = auth.currentSession?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val account = docs.getOrPut(uid) {
            UserAccount(
                uid = uid,
                fullName = fullNameHint?.trim().orEmpty().ifEmpty { "First Reps Member" },
                email = emailHint?.trim().orEmpty(),
                accountStatus = UserAccount.ACCOUNT_STATUS_ACTIVE,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
                onboardingCompleted = false,
            )
        }
        updates.value += 1
        return Result.success(account)
    }

    override suspend fun updateFullName(userId: String, newFullName: String): Result<Unit> {
        nextUpdateError?.let { return Result.failure(it) }
        val existing = docs[userId] ?: return Result.failure(IllegalStateException("Missing doc"))
        docs[userId] = existing.copy(fullName = newFullName.trim(), updatedAt = Timestamp.now())
        updates.value += 1
        return Result.success(Unit)
    }

    override suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        completeOnboardingCalls += 1
        completeGate?.await()
        nextCompleteError?.let { return Result.failure(it) }
        val existing = docs[userId] ?: return Result.failure(IllegalStateException("Missing doc"))
        val now = Timestamp.now()
        docs[userId] = existing.copy(
            fullName = fullName.trim(),
            onboardingCompleted = true,
            onboardingCompletedAt = now,
            profile = profile,
            updatedAt = now,
        )
        updates.value += 1
        return Result.success(Unit)
    }

    override suspend fun updateProfile(
        userId: String,
        fullName: String,
        profile: OnboardingProfile,
    ): Result<Unit> {
        nextUpdateError?.let { return Result.failure(it) }
        val existing = docs[userId] ?: return Result.failure(IllegalStateException("Missing doc"))
        docs[userId] = existing.copy(
            fullName = fullName.trim(),
            profile = profile,
            updatedAt = Timestamp.now(),
        )
        updates.value += 1
        return Result.success(Unit)
    }
}
