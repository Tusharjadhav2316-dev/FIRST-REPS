package com.example

import com.example.data.model.ReturnPassOptionType
import com.example.viewmodel.FirstRepsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstRepsViewModelTest {

    @Test
    fun onboardingSelectionsPersistIntoUserProfile() {
        val vm = FirstRepsViewModel()
        vm.applySignUpDemoNameAndEmail("Ananya Rao", "ananya@example.com")
        vm.updateOnboardingExperience("Returning after a break")
        vm.updateOnboardingGoal("Learn gym basics")
        vm.updateOnboardingAvailability("Three days")
        vm.updateOnboardingGymAccess("Home workouts")
        vm.toggleOnboardingDay("Wed")
        vm.finishOnboarding()

        val user = vm.uiState.value.user
        assertEquals("Ananya Rao", user.name)
        assertEquals("ananya@example.com", user.email)
        assertEquals("Returning after a break", user.experienceLevel)
        assertEquals("Learn gym basics", user.primaryGoal)
        assertEquals("Three days", user.weeklyAvailability)
        assertEquals("Home workouts", user.gymAccess)
        assertTrue(user.preferredDays.contains("Wed"))
    }

    @Test
    fun completingWorkoutUpdatesProgrammeAndJoinedPodProgress() {
        val vm = FirstRepsViewModel()
        val initialDone = vm.uiState.value.totalSessionsCompleted
        val initialPodCount = vm.uiState.value.primaryJoinedPod?.goalCompleted ?: 0

        vm.startWorkoutDemo()
        assertTrue(vm.uiState.value.isWorkoutSessionStarted)
        vm.toggleExerciseChecked("w1s2_1")
        assertTrue(vm.uiState.value.activeWorkoutCheckedExerciseIds.contains("w1s2_1"))

        vm.completeWorkoutSessionDemo("w1_s2")
        assertFalse(vm.uiState.value.isWorkoutSessionStarted)
        assertEquals(initialDone + 1, vm.uiState.value.totalSessionsCompleted)
        assertEquals(initialPodCount + 1, vm.uiState.value.primaryJoinedPod?.goalCompleted)
        assertNotNull(vm.uiState.value.lastCompletedSessionTitle)
    }

    @Test
    fun exerciseLibrarySearchAndCategoryFilteringWorks() {
        val vm = FirstRepsViewModel()
        vm.selectExerciseCategory("Upper Pull")
        val upperPull = vm.uiState.value.filteredExercises
        assertTrue(upperPull.isNotEmpty())
        assertTrue(upperPull.all { it.category == "Upper Pull" })

        vm.updateExerciseSearch("pulldown")
        val narrowed = vm.uiState.value.filteredExercises
        assertEquals(1, narrowed.size)
        assertEquals("Lat Pulldown", narrowed.first().name)

        vm.updateExerciseSearch("nonexistent_exercise_xyz")
        assertTrue(vm.uiState.value.filteredExercises.isEmpty())
    }

    @Test
    fun returnPassNeverResetsCompletedWorkouts() {
        val vm = FirstRepsViewModel()
        val completedBefore = vm.uiState.value.totalSessionsCompleted
        vm.selectReturnPassOption(ReturnPassOptionType.PLANNED_PAUSE)

        assertEquals(ReturnPassOptionType.PLANNED_PAUSE, vm.uiState.value.activeReturnPassOption)
        assertEquals(completedBefore, vm.uiState.value.totalSessionsCompleted)
        assertEquals(ReturnPassOptionType.PLANNED_PAUSE.statusLabel, vm.uiState.value.user.programmeStatus)
    }

    @Test
    fun podsJoinLeaveAndPostMessageDemoWorks() {
        val vm = FirstRepsViewModel()
        val exploreId = "pod_evening_unwind"
        assertFalse(vm.uiState.value.pods.first { it.id == exploreId }.isJoined)

        vm.toggleJoinPod(exploreId)
        assertTrue(vm.uiState.value.pods.first { it.id == exploreId }.isJoined)

        val beforeCount = vm.uiState.value.pods.first { it.id == exploreId }.messages.size
        vm.postPodEncouragement(exploreId, "See everyone at the gym this week!")
        val afterCount = vm.uiState.value.pods.first { it.id == exploreId }.messages.size
        assertEquals(beforeCount + 1, afterCount)

        vm.toggleJoinPod(exploreId)
        assertFalse(vm.uiState.value.pods.first { it.id == exploreId }.isJoined)
    }

    @Test
    fun profileEditsAndNotificationTogglesUpdateState() {
        val vm = FirstRepsViewModel()
        vm.updateUserProfileDemo("Rohan Mehta", "Some experience", "Build strength", "Two days")
        vm.toggleWorkoutReminders(false)
        vm.toggleGentleCheckIns(false)
        vm.togglePodUpdates(false)

        val user = vm.uiState.value.user
        assertEquals("Rohan Mehta", user.name)
        assertEquals("RM", user.initials)
        assertFalse(user.workoutRemindersEnabled)
        assertFalse(user.gentleCheckInsEnabled)
        assertFalse(user.podUpdatesEnabled)
    }
}
