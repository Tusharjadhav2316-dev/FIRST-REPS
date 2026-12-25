package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

data class SelectableOption(
    val value: String,
    val subtitle: String,
)

object OnboardingOptions {
    const val MIN_PREFERRED_DAYS = 2
    const val MAX_FULL_NAME_LENGTH = 80

    val ageRanges: List<String> = listOf(
        "18–20",
        "21–24",
        "25–27",
        "28+",
    )

    val fitnessExperienceOptions: List<SelectableOption> = listOf(
        SelectableOption(
            value = "Complete beginner",
            subtitle = "New to the gym or still learning where everything is.",
        ),
        SelectableOption(
            value = "Tried the gym before, but inconsistent",
            subtitle = "Started a few times before and want a calmer routine that sticks.",
        ),
        SelectableOption(
            value = "Beginner with some experience",
            subtitle = "Comfortable with a few basics and ready for gentle structure.",
        ),
    )

    val primaryGoalOptions: List<SelectableOption> = listOf(
        SelectableOption(
            value = "Build a consistent gym habit",
            subtitle = "Make showing up feel natural and pressure-free each week.",
        ),
        SelectableOption(
            value = "Build strength",
            subtitle = "Learn simple movements and progress at your own pace.",
        ),
        SelectableOption(
            value = "Improve overall fitness",
            subtitle = "Feel more active, steady, and confident in daily life.",
        ),
        SelectableOption(
            value = "Improve stamina",
            subtitle = "Ease into steady movement and build everyday endurance.",
        ),
    )

    val workoutLocationOptions: List<SelectableOption> = listOf(
        SelectableOption(
            value = "Gym membership",
            subtitle = "Access to basic machines, dumbbells, and cardio equipment.",
        ),
        SelectableOption(
            value = "College gym",
            subtitle = "Campus gym hours around lectures, labs, and exams.",
        ),
        SelectableOption(
            value = "Home workouts",
            subtitle = "Bodyweight and simple minimal-space setups.",
        ),
        SelectableOption(
            value = "Not decided yet",
            subtitle = "Explore first and pick your workout spot anytime.",
        ),
    )

    val weeklyAvailabilityOptions: List<Pair<Int, String>> = listOf(
        2 to "Matches our two-session starter rhythm nicely.",
        3 to "Two core gym days plus space for an optional light day.",
        4 to "Flexible schedule — our beginner plan still keeps two core sessions.",
        5 to "Open week — we'll still keep your core starter plan calm and sustainable.",
    )

    val weekDays: List<String> = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday",
    )

    val workoutPreferenceOptions: List<SelectableOption> = listOf(
        SelectableOption(
            value = "Prefer working out alone",
            subtitle = "Solo first — quiet, focused, and completely at your own pace.",
        ),
        SelectableOption(
            value = "Prefer working out with others",
            subtitle = "You enjoy supportive company. Joining a pod stays optional.",
        ),
        SelectableOption(
            value = "Open to both",
            subtitle = "Happy going solo or checking out a small beginner pod later.",
        ),
    )

    val validAgeRanges: Set<String> = ageRanges.toSet()
    val validExperiences: Set<String> = fitnessExperienceOptions.map { it.value }.toSet()
    val validGoals: Set<String> = primaryGoalOptions.map { it.value }.toSet()
    val validLocations: Set<String> = workoutLocationOptions.map { it.value }.toSet()
    val validWeeklyAvailabilities: Set<Int> = weeklyAvailabilityOptions.map { it.first }.toSet()
    val validWeekDays: Set<String> = weekDays.toSet()
    val validWorkoutPreferences: Set<String> = workoutPreferenceOptions.map { it.value }.toSet()

    fun formatAvailabilityLabel(days: Int): String = "$days days"

    fun sortDaysChronologically(days: Collection<String>): List<String> {
        val uniqueValid = days.filter { it in validWeekDays }.toSet()
        return weekDays.filter { it in uniqueValid }
    }
}

@Keep
@IgnoreExtraProperties
data class OnboardingProfile(
    val ageRange: String = "",
    val fitnessExperience: String = "",
    val primaryGoal: String = "",
    val workoutLocation: String = "",
    val weeklyAvailability: Int = 0,
    val preferredWorkoutDays: List<String> = emptyList(),
    val workoutPreference: String = "",
) {
    fun isCompleteAndValid(): Boolean =
        ageRange in OnboardingOptions.validAgeRanges &&
            fitnessExperience in OnboardingOptions.validExperiences &&
            primaryGoal in OnboardingOptions.validGoals &&
            workoutLocation in OnboardingOptions.validLocations &&
            weeklyAvailability in OnboardingOptions.validWeeklyAvailabilities &&
            preferredWorkoutDays.size in OnboardingOptions.MIN_PREFERRED_DAYS..7 &&
            preferredWorkoutDays.toSet().size == preferredWorkoutDays.size &&
            preferredWorkoutDays.all { it in OnboardingOptions.validWeekDays } &&
            workoutPreference in OnboardingOptions.validWorkoutPreferences

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "ageRange" to ageRange,
        "fitnessExperience" to fitnessExperience,
        "primaryGoal" to primaryGoal,
        "workoutLocation" to workoutLocation,
        "weeklyAvailability" to weeklyAvailability,
        "preferredWorkoutDays" to OnboardingOptions.sortDaysChronologically(preferredWorkoutDays),
        "workoutPreference" to workoutPreference,
    )

    val formattedWeeklyAvailability: String
        get() = if (weeklyAvailability in OnboardingOptions.validWeeklyAvailabilities) {
            "$weeklyAvailability days per week"
        } else {
            "Not set"
        }

    val formattedPreferredDays: String
        get() {
            val sorted = OnboardingOptions.sortDaysChronologically(preferredWorkoutDays)
            return if (sorted.isEmpty()) "Not set" else sorted.joinToString(", ")
        }
}

data class OnboardingDraft(
    val fullName: String = "",
    val ageRange: String = "",
    val fitnessExperience: String = "",
    val primaryGoal: String = "",
    val workoutLocation: String = "",
    val weeklyAvailability: Int? = null,
    val preferredWorkoutDays: Set<String> = emptySet(),
    val workoutPreference: String = "",
    val currentStep: Int = 0,
) {
    fun toProfile(): OnboardingProfile = OnboardingProfile(
        ageRange = ageRange,
        fitnessExperience = fitnessExperience,
        primaryGoal = primaryGoal,
        workoutLocation = workoutLocation,
        weeklyAvailability = weeklyAvailability ?: 0,
        preferredWorkoutDays = OnboardingOptions.sortDaysChronologically(preferredWorkoutDays),
        workoutPreference = workoutPreference,
    )

    companion object {
        const val TOTAL_STEPS = 8
        const val LAST_STEP_INDEX = TOTAL_STEPS - 1

        fun fromAccount(account: UserAccount): OnboardingDraft {
            val profile = account.profile
            return OnboardingDraft(
                fullName = account.fullName,
                ageRange = profile?.ageRange.orEmpty(),
                fitnessExperience = profile?.fitnessExperience.orEmpty(),
                primaryGoal = profile?.primaryGoal.orEmpty(),
                workoutLocation = profile?.workoutLocation.orEmpty(),
                weeklyAvailability = profile?.weeklyAvailability?.takeIf {
                    it in OnboardingOptions.validWeeklyAvailabilities
                },
                preferredWorkoutDays = profile?.preferredWorkoutDays
                    ?.filter { it in OnboardingOptions.validWeekDays }
                    ?.toSet()
                    .orEmpty(),
                workoutPreference = profile?.workoutPreference.orEmpty(),
                currentStep = 0,
            )
        }
    }
}

object OnboardingValidation {
    fun validateFullName(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your full name."
            trimmed.length > OnboardingOptions.MAX_FULL_NAME_LENGTH ->
                "Please keep your name under ${OnboardingOptions.MAX_FULL_NAME_LENGTH} characters."
            else -> null
        }
    }

    fun validateAgeRange(ageRange: String): String? =
        if (ageRange in OnboardingOptions.validAgeRanges) null
        else "Please select an age range to continue."

    fun validateFitnessExperience(experience: String): String? =
        if (experience in OnboardingOptions.validExperiences) null
        else "Please select the option that best describes your experience."

    fun validatePrimaryGoal(goal: String): String? =
        if (goal in OnboardingOptions.validGoals) null
        else "Please select your main fitness goal."

    fun validateWorkoutLocation(location: String): String? =
        if (location in OnboardingOptions.validLocations) null
        else "Please choose where you plan to work out."

    fun validateWeeklyAvailability(days: Int?): String? =
        if (days != null && days in OnboardingOptions.validWeeklyAvailabilities) null
        else "Please pick how many days feel realistic each week."

    fun validatePreferredDays(days: Set<String>): String? {
        val validUnique = days.filter { it in OnboardingOptions.validWeekDays }.toSet()
        return when {
            validUnique.size < OnboardingOptions.MIN_PREFERRED_DAYS ->
                "Please select at least 2 preferred workout days."
            validUnique.size != days.size ->
                "One or more selected workout days are invalid."
            else -> null
        }
    }

    fun preferredDaysMismatchNotice(days: Set<String>, weeklyAvailability: Int?): String? {
        val validCount = days.count { it in OnboardingOptions.validWeekDays }
        if (weeklyAvailability == null || validCount < OnboardingOptions.MIN_PREFERRED_DAYS) {
            return null
        }
        return when {
            validCount < weeklyAvailability ->
                "You selected $validCount preferred days, while your weekly availability is $weeklyAvailability days. That's totally okay — you can keep this flexible or pick more options."
            validCount > weeklyAvailability ->
                "You selected $validCount preferred days as options for your $weeklyAvailability-day week. Having extra options makes rescheduling easy — no pressure to work out every selected day."
            else -> null
        }
    }

    fun validateWorkoutPreference(preference: String): String? =
        if (preference in OnboardingOptions.validWorkoutPreferences) null
        else "Please select your preferred workout environment."

    fun validateStep(step: Int, draft: OnboardingDraft): String? = when (step) {
        0 -> validateFullName(draft.fullName) ?: validateAgeRange(draft.ageRange)
        1 -> validateFitnessExperience(draft.fitnessExperience)
        2 -> validatePrimaryGoal(draft.primaryGoal)
        3 -> validateWorkoutLocation(draft.workoutLocation)
        4 -> validateWeeklyAvailability(draft.weeklyAvailability)
        5 -> validatePreferredDays(draft.preferredWorkoutDays)
        6 -> validateWorkoutPreference(draft.workoutPreference)
        else -> validateForSubmission(draft)
    }

    fun validateForSubmission(draft: OnboardingDraft): String? {
        return validateFullName(draft.fullName)
            ?: validateAgeRange(draft.ageRange)
            ?: validateFitnessExperience(draft.fitnessExperience)
            ?: validatePrimaryGoal(draft.primaryGoal)
            ?: validateWorkoutLocation(draft.workoutLocation)
            ?: validateWeeklyAvailability(draft.weeklyAvailability)
            ?: validatePreferredDays(draft.preferredWorkoutDays)
            ?: validateWorkoutPreference(draft.workoutPreference)
    }

    fun validateProfileForUpdate(fullName: String, profile: OnboardingProfile): String? {
        return validateFullName(fullName)
            ?: validateAgeRange(profile.ageRange)
            ?: validateFitnessExperience(profile.fitnessExperience)
            ?: validatePrimaryGoal(profile.primaryGoal)
            ?: validateWorkoutLocation(profile.workoutLocation)
            ?: validateWeeklyAvailability(profile.weeklyAvailability.takeIf { it > 0 })
            ?: validatePreferredDays(profile.preferredWorkoutDays.toSet())
            ?: validateWorkoutPreference(profile.workoutPreference)
    }
}
