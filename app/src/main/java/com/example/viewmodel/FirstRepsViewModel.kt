package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.BeginnerPod
import com.example.data.model.ExerciseLibraryItem
import com.example.data.model.OnboardingData
import com.example.data.model.PodMessage
import com.example.data.model.ProgrammeWeek
import com.example.data.model.ReturnPassOptionType
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutSession
import com.example.data.sample.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FirstRepsUiState(
    val user: UserProfile = SampleData.defaultUser,
    val onboarding: OnboardingData = OnboardingData(),
    val programmeWeeks: List<ProgrammeWeek> = SampleData.initialProgrammeWeeks,
    val expandedWeekNumber: Int = 1,
    val exerciseLibrary: List<ExerciseLibraryItem> = SampleData.exerciseLibrary,
    val exerciseSearchQuery: String = "",
    val selectedExerciseCategory: String = "All",
    val pods: List<BeginnerPod> = SampleData.initialPods,
    val selectedPodId: String = SampleData.initialPods.first().id,
    val activeReturnPassOption: ReturnPassOptionType? = null,
    val activeWorkoutCheckedExerciseIds: Set<String> = emptySet(),
    val isWorkoutSessionStarted: Boolean = false,
    val lastCompletedSessionTitle: String? = null,
    val statusBannerMessage: String? = null,
) {
    val currentWeek: ProgrammeWeek
        get() = programmeWeeks.firstOrNull { week -> week.completedCount < week.totalCount }
            ?: programmeWeeks.last()

    val nextWorkoutSession: WorkoutSession
        get() = currentWeek.sessions.firstOrNull { !it.isCompleted }
            ?: currentWeek.sessions.first()

    val totalSessionsCompleted: Int
        get() = programmeWeeks.sumOf { it.completedCount }

    val totalSessionsPlanned: Int
        get() = programmeWeeks.sumOf { it.totalCount }

    val overallProgrammeProgress: Float
        get() = if (totalSessionsPlanned == 0) 0f else totalSessionsCompleted.toFloat() / totalSessionsPlanned.toFloat()

    val primaryJoinedPod: BeginnerPod?
        get() = pods.firstOrNull { it.isJoined }

    val filteredExercises: List<ExerciseLibraryItem>
        get() {
            val query = exerciseSearchQuery.trim().lowercase()
            return exerciseLibrary.filter { item ->
                val matchesCategory = selectedExerciseCategory == "All" || item.category == selectedExerciseCategory
                val matchesQuery = query.isEmpty() ||
                    item.name.lowercase().contains(query) ||
                    item.targetMuscle.lowercase().contains(query) ||
                    item.equipment.lowercase().contains(query) ||
                    item.shortDescription.lowercase().contains(query)
                matchesCategory && matchesQuery
            }
        }
}

class FirstRepsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FirstRepsUiState())
    val uiState: StateFlow<FirstRepsUiState> = _uiState.asStateFlow()

    // --- Demo Auth / Profile setup ---

    fun syncAuthenticatedAccount(name: String, email: String) {
        _uiState.update { state ->
            val safeName = name.trim().ifEmpty { state.user.name }
            val safeEmail = email.trim().ifEmpty { state.user.email }
            state.copy(
                user = state.user.copy(
                    name = safeName,
                    email = safeEmail,
                ),
            )
        }
    }

    fun applySignUpDemoNameAndEmail(name: String, email: String) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    name = name.trim().ifEmpty { state.user.name },
                    email = email.trim().ifEmpty { state.user.email },
                ),
                onboarding = OnboardingData(),
                statusBannerMessage = "Account connected.",
            )
        }
    }

    fun applyDemoLogin(email: String) {
        _uiState.update { state ->
            val trimmed = email.trim()
            state.copy(
                user = if (trimmed.isNotEmpty()) state.user.copy(email = trimmed) else state.user,
            )
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    // --- Onboarding ---

    fun updateOnboardingExperience(level: String) {
        _uiState.update { it.copy(onboarding = it.onboarding.copy(experienceLevel = level)) }
    }

    fun updateOnboardingGoal(goal: String) {
        _uiState.update { it.copy(onboarding = it.onboarding.copy(primaryGoal = goal)) }
    }

    fun updateOnboardingAvailability(availability: String) {
        _uiState.update { it.copy(onboarding = it.onboarding.copy(weeklyAvailability = availability)) }
    }

    fun updateOnboardingGymAccess(access: String) {
        _uiState.update { it.copy(onboarding = it.onboarding.copy(gymAccess = access)) }
    }

    fun toggleOnboardingDay(day: String) {
        _uiState.update { state ->
            val current = state.onboarding.preferredDays
            val updated = if (current.contains(day)) {
                if (current.size > 1) current - day else current
            } else {
                current + day
            }
            state.copy(onboarding = state.onboarding.copy(preferredDays = updated))
        }
    }

    fun setOnboardingStep(step: Int) {
        _uiState.update { it.copy(onboarding = it.onboarding.copy(currentStep = step.coerceIn(0, 5))) }
    }

    fun finishOnboarding() {
        _uiState.update { state ->
            val ob = state.onboarding
            state.copy(
                user = state.user.copy(
                    experienceLevel = ob.experienceLevel,
                    primaryGoal = ob.primaryGoal,
                    weeklyAvailability = ob.weeklyAvailability,
                    gymAccess = ob.gymAccess,
                    preferredDays = ob.preferredDays,
                    programmeStatus = "Active — Week ${state.currentWeek.weekNumber}",
                ),
            )
        }
    }

    // --- Programme & Workout ---

    fun toggleExpandedWeek(weekNumber: Int) {
        _uiState.update { state ->
            state.copy(
                expandedWeekNumber = if (state.expandedWeekNumber == weekNumber) -1 else weekNumber,
            )
        }
    }

    fun findWorkoutSession(sessionId: String): WorkoutSession? {
        return _uiState.value.programmeWeeks
            .flatMap { it.sessions }
            .firstOrNull { it.id == sessionId }
    }

    fun startWorkoutDemo() {
        _uiState.update { it.copy(isWorkoutSessionStarted = true, lastCompletedSessionTitle = null) }
    }

    fun resetWorkoutSessionDraft() {
        _uiState.update {
            it.copy(
                isWorkoutSessionStarted = false,
                activeWorkoutCheckedExerciseIds = emptySet(),
                lastCompletedSessionTitle = null,
            )
        }
    }

    fun toggleExerciseChecked(exerciseId: String) {
        _uiState.update { state ->
            val current = state.activeWorkoutCheckedExerciseIds
            val updated = if (current.contains(exerciseId)) current - exerciseId else current + exerciseId
            state.copy(activeWorkoutCheckedExerciseIds = updated)
        }
    }

    fun completeWorkoutSessionDemo(sessionId: String) {
        _uiState.update { state ->
            var completedTitle: String? = null
            val updatedWeeks = state.programmeWeeks.map { week ->
                week.copy(
                    sessions = week.sessions.map { session ->
                        if (session.id == sessionId) {
                            completedTitle = session.title
                            session.copy(isCompleted = true)
                        } else {
                            session
                        }
                    },
                )
            }
            val updatedPodList = state.pods.map { pod ->
                if (pod.isJoined) {
                    pod.copy(goalCompleted = (pod.goalCompleted + 1).coerceAtMost(pod.goalTarget))
                } else {
                    pod
                }
            }
            state.copy(
                programmeWeeks = updatedWeeks,
                pods = updatedPodList,
                isWorkoutSessionStarted = false,
                activeWorkoutCheckedExerciseIds = emptySet(),
                lastCompletedSessionTitle = completedTitle,
            )
        }
    }

    fun toggleSessionCompletedFromProgramme(sessionId: String) {
        _uiState.update { state ->
            val updatedWeeks = state.programmeWeeks.map { week ->
                week.copy(
                    sessions = week.sessions.map { session ->
                        if (session.id == sessionId) session.copy(isCompleted = !session.isCompleted) else session
                    },
                )
            }
            state.copy(programmeWeeks = updatedWeeks)
        }
    }

    // --- Exercise Library ---

    fun updateExerciseSearch(query: String) {
        _uiState.update { it.copy(exerciseSearchQuery = query) }
    }

    fun selectExerciseCategory(category: String) {
        _uiState.update { it.copy(selectedExerciseCategory = category) }
    }

    // --- Beginner Pods ---

    fun selectPod(podId: String) {
        _uiState.update { it.copy(selectedPodId = podId) }
    }

    fun toggleJoinPod(podId: String) {
        _uiState.update { state ->
            val updatedPods = state.pods.map { pod ->
                if (pod.id == podId) {
                    pod.copy(isJoined = !pod.isJoined)
                } else {
                    pod
                }
            }
            state.copy(pods = updatedPods)
        }
    }

    fun postPodEncouragement(podId: String, messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val user = state.user
            val newMsg = PodMessage(
                id = "local_${System.currentTimeMillis()}",
                authorName = user.firstName,
                authorInitials = user.initials,
                message = trimmed,
                timeLabel = "Just now (demo)",
            )
            val updatedPods = state.pods.map { pod ->
                if (pod.id == podId) pod.copy(messages = pod.messages + newMsg) else pod
            }
            state.copy(pods = updatedPods)
        }
    }

    // --- Return Pass ---

    fun selectReturnPassOption(option: ReturnPassOptionType) {
        _uiState.update { state ->
            state.copy(
                activeReturnPassOption = option,
                user = state.user.copy(programmeStatus = option.statusLabel),
            )
        }
    }

    // --- Profile & Settings ---

    fun updateUserProfileDemo(
        name: String,
        experienceLevel: String,
        primaryGoal: String,
        weeklyAvailability: String,
    ) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    name = name.trim().ifEmpty { state.user.name },
                    experienceLevel = experienceLevel,
                    primaryGoal = primaryGoal,
                    weeklyAvailability = weeklyAvailability,
                ),
            )
        }
    }

    fun toggleWorkoutReminders(enabled: Boolean) {
        _uiState.update { it.copy(user = it.user.copy(workoutRemindersEnabled = enabled)) }
    }

    fun toggleGentleCheckIns(enabled: Boolean) {
        _uiState.update { it.copy(user = it.user.copy(gentleCheckInsEnabled = enabled)) }
    }

    fun togglePodUpdates(enabled: Boolean) {
        _uiState.update { it.copy(user = it.user.copy(podUpdatesEnabled = enabled)) }
    }

    fun resetDemoSessionForLogout() {
        _uiState.update { state ->
            state.copy(
                isWorkoutSessionStarted = false,
                activeWorkoutCheckedExerciseIds = emptySet(),
                lastCompletedSessionTitle = null,
            )
        }
    }
}
