package com.example.data.model

data class UserProfile(
    val name: String,
    val email: String,
    val experienceLevel: String,
    val primaryGoal: String,
    val weeklyAvailability: String,
    val gymAccess: String,
    val preferredDays: Set<String>,
    val programmeStatus: String,
    val workoutRemindersEnabled: Boolean = true,
    val gentleCheckInsEnabled: Boolean = true,
    val podUpdatesEnabled: Boolean = true,
) {
    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "FR" }

    val firstName: String
        get() = name.trim().substringBefore(" ").ifEmpty { "Friend" }
}

data class WorkoutExercise(
    val id: String,
    val name: String,
    val setsAndRepsDemo: String,
    val restGuidance: String,
    val shortInstruction: String,
    val equipment: String,
    val muscleGroup: String,
)

data class WorkoutSession(
    val id: String,
    val weekNumber: Int,
    val sessionNumber: Int,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val exercises: List<WorkoutExercise>,
    val isCompleted: Boolean = false,
)

data class ProgrammeWeek(
    val weekNumber: Int,
    val title: String,
    val description: String,
    val optionalActivity: String,
    val sessions: List<WorkoutSession>,
) {
    val completedCount: Int
        get() = sessions.count { it.isCompleted }

    val totalCount: Int
        get() = sessions.size

    val progressFraction: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}

data class ExerciseLibraryItem(
    val id: String,
    val name: String,
    val targetMuscle: String,
    val category: String,
    val difficulty: String,
    val equipment: String,
    val shortDescription: String,
    val beginnerTips: List<String>,
)

data class PodMember(
    val id: String,
    val name: String,
    val initials: String,
    val roleLabel: String,
    val sessionsThisWeek: Int,
)

data class PodMessage(
    val id: String,
    val authorName: String,
    val authorInitials: String,
    val message: String,
    val timeLabel: String,
)

data class BeginnerPod(
    val id: String,
    val name: String,
    val vibeLabel: String,
    val sharedWeeklyGoal: String,
    val goalCompleted: Int,
    val goalTarget: Int,
    val members: List<PodMember>,
    val messages: List<PodMessage>,
    val isJoined: Boolean = false,
) {
    val memberCount: Int get() = members.size
    val progressFraction: Float
        get() = if (goalTarget == 0) 0f else (goalCompleted.toFloat() / goalTarget.toFloat()).coerceIn(0f, 1f)
}

enum class ReturnPassOptionType(
    val id: String,
    val title: String,
    val subtitle: String,
    val supportiveOutcome: String,
    val statusLabel: String,
) {
    PLANNED_PAUSE(
        id = "pause",
        title = "Take a planned pause",
        subtitle = "Step away for exams, travel, or busy weeks with zero guilt.",
        supportiveOutcome = "Pause active (demo). Your Week 1–6 progress stays safely right where you left it.",
        statusLabel = "Paused — Ready when you are",
    ),
    LIGHTER_WORKOUT(
        id = "lighter",
        title = "Switch to a lighter workout",
        subtitle = "Keep the habit gently with easier pacing and lower effort.",
        supportiveOutcome = "Lighter pacing noted (demo). Focus on comfortable movement rather than pushing hard.",
        statusLabel = "Lighter Pace Active",
    ),
    SHORTER_SESSION(
        id = "shorter",
        title = "Complete a shorter session",
        subtitle = "Do a 15–20 minute version when your day feels packed.",
        supportiveOutcome = "Short-session option saved (demo). Showing up for 15 minutes still counts.",
        statusLabel = "Short Session Mode",
    ),
    ADJUST_SCHEDULE(
        id = "schedule",
        title = "Adjust the schedule",
        subtitle = "Move your preferred workout days to fit this week better.",
        supportiveOutcome = "Flexible schedule active (demo). Your weekly goal stays gentle and realistic.",
        statusLabel = "Flexible Schedule",
    ),
    RESTART_AFTER_BREAK(
        id = "restart",
        title = "Restart after a break",
        subtitle = "Ease back into your next workout from where you paused.",
        supportiveOutcome = "Welcome back (demo)! Your next scheduled session is ready whenever you want to start.",
        statusLabel = "Back in Rhythm",
    ),
}

data class OnboardingData(
    val experienceLevel: String = "Complete beginner",
    val primaryGoal: String = "Build consistency",
    val weeklyAvailability: String = "Two days",
    val gymAccess: String = "Gym membership",
    val preferredDays: Set<String> = setOf("Tue", "Fri"),
    val currentStep: Int = 0,
)
