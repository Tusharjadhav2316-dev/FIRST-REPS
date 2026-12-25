package com.example

import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingOptions
import com.example.data.model.OnboardingProfile
import com.example.data.model.OnboardingValidation
import com.example.data.model.UserAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingValidationTest {

    private fun validDraft(): OnboardingDraft = OnboardingDraft(
        fullName = "Ananya Rao",
        ageRange = "21–24",
        fitnessExperience = "Complete beginner",
        primaryGoal = "Build a consistent gym habit",
        workoutLocation = "College gym",
        weeklyAvailability = 3,
        preferredWorkoutDays = setOf("Tuesday", "Thursday", "Saturday"),
        workoutPreference = "Open to both",
    )

    @Test
    fun fullNameValidationChecksEmptyWhitespaceAndMaxLength() {
        assertNotNull(OnboardingValidation.validateFullName(""))
        assertNotNull(OnboardingValidation.validateFullName("   "))
        assertNotNull(OnboardingValidation.validateFullName("A".repeat(81)))
        assertNull(OnboardingValidation.validateFullName("Ananya Rao"))
        assertNull(OnboardingValidation.validateFullName("A".repeat(80)))
    }

    @Test
    fun ageRangeValidationAcceptsOnlyApprovedRanges() {
        OnboardingOptions.ageRanges.forEach { range ->
            assertNull("Expected $range to be valid", OnboardingValidation.validateAgeRange(range))
        }
        assertNotNull(OnboardingValidation.validateAgeRange(""))
        assertNotNull(OnboardingValidation.validateAgeRange("15–17"))
        assertNotNull(OnboardingValidation.validateAgeRange("21-24")) // hyphen instead of en-dash
    }

    @Test
    fun fitnessExperienceGoalLocationAndPreferenceValidateAllowlists() {
        assertNull(OnboardingValidation.validateFitnessExperience("Complete beginner"))
        assertNull(OnboardingValidation.validateFitnessExperience("Tried the gym before, but inconsistent"))
        assertNull(OnboardingValidation.validateFitnessExperience("Beginner with some experience"))
        assertNotNull(OnboardingValidation.validateFitnessExperience("Advanced lifter"))

        assertNull(OnboardingValidation.validatePrimaryGoal("Build a consistent gym habit"))
        assertNull(OnboardingValidation.validatePrimaryGoal("Build strength"))
        assertNull(OnboardingValidation.validatePrimaryGoal("Improve overall fitness"))
        assertNull(OnboardingValidation.validatePrimaryGoal("Improve stamina"))
        assertNotNull(OnboardingValidation.validatePrimaryGoal("Lose weight fast"))

        assertNull(OnboardingValidation.validateWorkoutLocation("Gym membership"))
        assertNull(OnboardingValidation.validateWorkoutLocation("College gym"))
        assertNull(OnboardingValidation.validateWorkoutLocation("Home workouts"))
        assertNull(OnboardingValidation.validateWorkoutLocation("Not decided yet"))
        assertNotNull(OnboardingValidation.validateWorkoutLocation("Parkour roof"))

        assertNull(OnboardingValidation.validateWorkoutPreference("Prefer working out alone"))
        assertNull(OnboardingValidation.validateWorkoutPreference("Prefer working out with others"))
        assertNull(OnboardingValidation.validateWorkoutPreference("Open to both"))
        assertNotNull(OnboardingValidation.validateWorkoutPreference("Auto-assign pod"))
    }

    @Test
    fun weeklyAvailabilityAcceptsTwoThroughFiveOnly() {
        listOf(2, 3, 4, 5).forEach { days ->
            assertNull(OnboardingValidation.validateWeeklyAvailability(days))
        }
        assertNotNull(OnboardingValidation.validateWeeklyAvailability(null))
        assertNotNull(OnboardingValidation.validateWeeklyAvailability(1))
        assertNotNull(OnboardingValidation.validateWeeklyAvailability(6))
    }

    @Test
    fun preferredDaysRequiresAtLeastTwoValidDaysAndExplainsMismatch() {
        assertNotNull(OnboardingValidation.validatePreferredDays(emptySet()))
        assertNotNull(OnboardingValidation.validatePreferredDays(setOf("Monday")))
        assertNotNull(OnboardingValidation.validatePreferredDays(setOf("Monday", "Funday")))
        assertNull(OnboardingValidation.validatePreferredDays(setOf("Monday", "Wednesday")))

        // Mismatch notices
        assertNull(
            OnboardingValidation.preferredDaysMismatchNotice(
                setOf("Tuesday", "Thursday", "Saturday"),
                weeklyAvailability = 3,
            ),
        )
        assertNull(
            OnboardingValidation.preferredDaysMismatchNotice(
                setOf("Monday"),
                weeklyAvailability = 3,
            ),
        )
        val fewerNotice = OnboardingValidation.preferredDaysMismatchNotice(
            setOf("Tuesday", "Friday"),
            weeklyAvailability = 4,
        )
        assertNotNull(fewerNotice)
        assertTrue(fewerNotice!!.contains("2 preferred days"))
        assertTrue(fewerNotice.contains("4 days"))

        val moreNotice = OnboardingValidation.preferredDaysMismatchNotice(
            setOf("Monday", "Wednesday", "Friday", "Sunday"),
            weeklyAvailability = 2,
        )
        assertNotNull(moreNotice)
        assertTrue(moreNotice!!.contains("4 preferred days"))
        assertTrue(moreNotice.contains("2-day"))
    }

    @Test
    fun stepValidationAndProfileMapParityWorkCleanly() {
        val draft = validDraft()
        (0..7).forEach { step ->
            assertNull("Expected step $step valid", OnboardingValidation.validateStep(step, draft))
        }
        assertNotNull(OnboardingValidation.validateStep(0, draft.copy(ageRange = "")))
        assertNotNull(OnboardingValidation.validateStep(5, draft.copy(preferredWorkoutDays = setOf("Monday"))))

        val profile = draft.toProfile()
        assertTrue(profile.isCompleteAndValid())
        val map = profile.toFirestoreMap()
        assertEquals(
            setOf(
                "ageRange",
                "fitnessExperience",
                "primaryGoal",
                "workoutLocation",
                "weeklyAvailability",
                "preferredWorkoutDays",
                "workoutPreference",
            ),
            map.keys,
        )
        assertEquals(
            listOf("Tuesday", "Thursday", "Saturday"),
            map["preferredWorkoutDays"],
        )
        assertEquals(3, map["weeklyAvailability"])
    }

    @Test
    fun legacyUserAccountWithoutOnboardingFieldsDefaultsSafely() {
        val legacy = UserAccount(
            uid = "uid_legacy",
            fullName = "Priya Nair",
            email = "priya@example.com",
        )
        assertFalse(legacy.onboardingCompleted)
        assertFalse(legacy.hasCompleteOnboarding)
        assertNull(legacy.profile)

        val draft = OnboardingDraft.fromAccount(legacy)
        assertEquals("Priya Nair", draft.fullName)
        assertEquals("", draft.ageRange)
        assertTrue(draft.preferredWorkoutDays.isEmpty())

        val invalidProfile = OnboardingProfile(ageRange = "21–24")
        assertFalse(invalidProfile.isCompleteAndValid())
    }
}
