package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingProfile
import com.example.data.model.UserAccount
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.theme.FirstRepsTheme
import com.example.viewmodel.FirstRepsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3ComposeUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingFlowValidatesNavigatesAll8StepsAndSubmits() {
        var draftState by mutableStateOf(OnboardingDraft(fullName = ""))
        var submittedDraft: OnboardingDraft? = null

        composeTestRule.setContent {
            FirstRepsTheme {
                OnboardingScreen(
                    draft = draftState,
                    isSaving = false,
                    errorMessage = null,
                    onDraftChange = { draftState = it },
                    onSubmit = { submittedDraft = it },
                    onClearError = {},
                    onSignOutRequested = {},
                )
            }
        }

        // Step 1: Validation blocks empty name
        composeTestRule.onNodeWithText("Step 1 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_error_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_name_input").performTextInput("Ananya Rao")
        composeTestRule.onNodeWithTag("age_option_21–24").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 2: Experience
        composeTestRule.onNodeWithText("Step 2 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("exp_option_0").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Back button check
        composeTestRule.onNodeWithText("Step 3 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Step 2 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 3: Goal
        composeTestRule.onNodeWithTag("goal_option_1").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 4: Location
        composeTestRule.onNodeWithText("Step 4 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("location_option_1").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 5: Weekly availability (3 days)
        composeTestRule.onNodeWithText("Step 5 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("availability_option_3").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 6: Preferred days (< 2 blocked, 2 shows mismatch notice against 3 days)
        composeTestRule.onNodeWithText("Step 6 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("day_chip_Monday").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_error_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("day_chip_Thursday").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("day_mismatch_notice").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 7: Workout preference
        composeTestRule.onNodeWithText("Step 7 of 8").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preference_option_2").performClick()
        composeTestRule.onNodeWithTag("onboarding_continue_button").performClick()
        composeTestRule.waitForIdle()

        // Step 8: Confirmation & submit
        composeTestRule.onNodeWithText("Step 8 of 8 · Review").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ananya Rao").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Build strength").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_finish_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(submittedDraft)
        assertEquals("Ananya Rao", submittedDraft?.fullName)
        assertEquals("21–24", submittedDraft?.ageRange)
        assertEquals("Complete beginner", submittedDraft?.fitnessExperience)
        assertEquals("Build strength", submittedDraft?.primaryGoal)
        assertEquals("College gym", submittedDraft?.workoutLocation)
        assertEquals(3, submittedDraft?.weeklyAvailability)
        assertEquals(setOf("Monday", "Thursday"), submittedDraft?.preferredWorkoutDays)
        assertEquals("Open to both", submittedDraft?.workoutPreference)
    }

    @Test
    fun onboardingShowsSavingIndicatorAndErrorBanner() {
        val draft = OnboardingDraft(fullName = "Rohan", currentStep = 7)
        composeTestRule.setContent {
            FirstRepsTheme {
                OnboardingScreen(
                    draft = draft,
                    isSaving = true,
                    errorMessage = "You appear to be offline.",
                    onDraftChange = {},
                    onSubmit = {},
                    onClearError = {},
                    onSignOutRequested = {},
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_saving_indicator").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_error_banner").assertIsDisplayed()
    }

    @Test
    fun homeScreenDisplaysPersonalizedFirestoreProfileData() {
        val account = UserAccount(
            uid = "uid_ananya",
            fullName = "Ananya Rao",
            email = "ananya@example.com",
            onboardingCompleted = true,
            profile = OnboardingProfile(
                ageRange = "21–24",
                fitnessExperience = "Beginner with some experience",
                primaryGoal = "Improve stamina",
                workoutLocation = "College gym",
                weeklyAvailability = 4,
                preferredWorkoutDays = listOf("Monday", "Wednesday", "Friday"),
                workoutPreference = "Open to both",
            ),
        )

        composeTestRule.setContent {
            FirstRepsTheme {
                HomeScreen(
                    userAccount = account,
                    uiState = FirstRepsUiState(),
                    isSyncingProfile = false,
                    profileError = null,
                    onStartWorkout = {},
                    onOpenProgramme = {},
                    onOpenPods = {},
                    onOpenExerciseLibrary = {},
                    onOpenReturnPass = {},
                    onOpenProfile = {},
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Hey, Ananya!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_summary_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Beginner with some experience").assertIsDisplayed()
        composeTestRule.onNodeWithText("Improve stamina").assertIsDisplayed()
        composeTestRule.onNodeWithText("4 days per week").assertIsDisplayed()
    }

    @Test
    fun profileScreenDisplaysFieldsOpensEditorAndSavesChanges() {
        val account = UserAccount(
            uid = "uid_kabir",
            fullName = "Kabir Sen",
            email = "kabir@example.com",
            onboardingCompleted = true,
            profile = OnboardingProfile(
                ageRange = "18–20",
                fitnessExperience = "Complete beginner",
                primaryGoal = "Build a consistent gym habit",
                workoutLocation = "College gym",
                weeklyAvailability = 2,
                preferredWorkoutDays = listOf("Tuesday", "Friday"),
                workoutPreference = "Prefer working out alone",
            ),
        )
        var savedDraft: OnboardingDraft? = null
        var loggedOut = false

        composeTestRule.setContent {
            FirstRepsTheme {
                ProfileScreen(
                    userAccount = account,
                    workoutRemindersEnabled = true,
                    gentleCheckInsEnabled = true,
                    podUpdatesEnabled = true,
                    isSyncingProfile = false,
                    isSavingProfile = false,
                    profileError = null,
                    profileSaveSuccessMessage = "Your profile has been updated.",
                    onSaveProfile = { draft, onResult ->
                        savedDraft = draft
                        onResult(true)
                    },
                    onClearMessages = {},
                    onToggleWorkoutReminders = {},
                    onToggleGentleCheckIns = {},
                    onTogglePodUpdates = {},
                    onOpenReturnPass = {},
                    onOpenExerciseLibrary = {},
                    onLogout = { loggedOut = true },
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_success_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Kabir Sen").assertIsDisplayed()
        composeTestRule.onNodeWithText("kabir@example.com").assertIsDisplayed()
        composeTestRule.onNodeWithText("18–20").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Prefer working out alone").performScrollTo().assertIsDisplayed()

        // Open Edit Profile sheet, change name and save
        composeTestRule.onNodeWithTag("edit_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("edit_profile_name_input").performTextClearance()
        composeTestRule.onNodeWithTag("edit_profile_name_input").performTextInput("Kabir S.")
        composeTestRule.onNodeWithTag("save_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Kabir S.", savedDraft?.fullName)

        // Scroll LazyColumn to logout action
        composeTestRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("profile_logout_button"))
        composeTestRule.onNodeWithTag("profile_logout_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(loggedOut)
    }
}
