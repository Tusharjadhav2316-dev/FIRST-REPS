package com.example.data.sample

import com.example.data.model.BeginnerPod
import com.example.data.model.ExerciseLibraryItem
import com.example.data.model.PodMember
import com.example.data.model.PodMessage
import com.example.data.model.ProgrammeWeek
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutExercise
import com.example.data.model.WorkoutSession

object SampleData {

    val defaultUser = UserProfile(
        name = "Tushar Jadhav",
        email = "tushar.demo@firstreps.example",
        experienceLevel = "Complete beginner",
        primaryGoal = "Build consistency",
        weeklyAvailability = "Two days",
        gymAccess = "Gym membership",
        preferredDays = setOf("Tue", "Fri"),
        programmeStatus = "Active — Week 1",
    )

    val experienceOptions = listOf(
        "Complete beginner" to "New to the gym or still learning the layout.",
        "Some experience" to "Tried a few workouts before, looking for structure.",
        "Returning after a break" to "Coming back after exams, work, or time away.",
    )

    val goalOptions = listOf(
        "Build consistency" to "Make showing up feel natural every week.",
        "Learn gym basics" to "Get comfortable with common machines and movements.",
        "Improve general fitness" to "Feel more active, energetic, and steady.",
        "Build strength" to "Start simple and progress at a comfortable pace.",
    )

    val availabilityOptions = listOf(
        "Two days" to "Recommended starter rhythm — easy to stick with.",
        "Three days" to "Two guided sessions plus an optional light day.",
        "Four days" to "Balanced mix of sessions and relaxed walks.",
    )

    val gymAccessOptions = listOf(
        "Gym membership" to "Access to basic machines, dumbbells, and treadmill.",
        "Home workouts" to "Bodyweight and minimal space setups.",
        "Not decided yet" to "Explore first and pick your setup anytime.",
    )

    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val exerciseCategories = listOf(
        "All",
        "Legs",
        "Upper Push",
        "Upper Pull",
        "Cardio & Core",
    )

    val exerciseLibrary = listOf(
        ExerciseLibraryItem(
            id = "ex_bodyweight_squat",
            name = "Bodyweight Squat",
            targetMuscle = "Legs & Glutes",
            category = "Legs",
            difficulty = "Beginner",
            equipment = "No equipment",
            shortDescription = "A natural sitting-and-standing movement that helps build comfort with lower-body balance.",
            beginnerTips = listOf(
                "Place feet around shoulder width apart.",
                "Sit back slowly as if lowering toward a chair.",
                "Stand up smoothly at a comfortable pace.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_chest_press",
            name = "Machine Chest Press",
            targetMuscle = "Chest & Arms",
            category = "Upper Push",
            difficulty = "Beginner",
            equipment = "Chest press machine",
            shortDescription = "A guided seated pushing machine that feels approachable when learning upper-body movements.",
            beginnerTips = listOf(
                "Adjust the seat so handles align near mid-chest.",
                "Keep your back resting comfortably on the pad.",
                "Push smoothly and return without rushing.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_lat_pulldown",
            name = "Lat Pulldown",
            targetMuscle = "Back & Arms",
            category = "Upper Pull",
            difficulty = "Beginner",
            equipment = "Cable pulldown machine",
            shortDescription = "A seated pulling exercise using an overhead bar to introduce gentle back strength.",
            beginnerTips = listOf(
                "Hold the bar comfortably wider than your shoulders.",
                "Pull smoothly toward your upper chest area.",
                "Let the bar rise slowly back up with control.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_seated_row",
            name = "Seated Row",
            targetMuscle = "Mid-Back & Arms",
            category = "Upper Pull",
            difficulty = "Beginner",
            equipment = "Seated row machine",
            shortDescription = "A stable pulling movement performed while seated that helps you get familiar with cable machines.",
            beginnerTips = listOf(
                "Sit tall with your knees slightly bent.",
                "Draw the handles gently toward your waist.",
                "Keep your shoulders relaxed away from your ears.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_treadmill_walk",
            name = "Treadmill Walk",
            targetMuscle = "Full Body & Cardio",
            category = "Cardio & Core",
            difficulty = "Beginner",
            equipment = "Treadmill",
            shortDescription = "An easy, low-pressure walk to warm up, cool down, or just spend time feeling at home in the gym.",
            beginnerTips = listOf(
                "Start at a slow walking pace to get used to the belt.",
                "Use a conversational speed where breathing stays easy.",
                "Slow down gradually before stepping off.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_leg_press",
            name = "Leg Press Machine",
            targetMuscle = "Legs & Glutes",
            category = "Legs",
            difficulty = "Beginner",
            equipment = "Leg press machine",
            shortDescription = "A supported lower-body machine where your back stays rested while pressing with your feet.",
            beginnerTips = listOf(
                "Choose a light starter pin setting first.",
                "Place feet comfortably in the middle of the platform.",
                "Keep a gentle bend in your knees at the top.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_dumbbell_shoulder_press",
            name = "Seated Dumbbell Press",
            targetMuscle = "Shoulders & Arms",
            category = "Upper Push",
            difficulty = "Beginner",
            equipment = "Light dumbbells & bench",
            shortDescription = "A simple overhead press done sitting down with a supportive backrest.",
            beginnerTips = listOf(
                "Pick light dumbbells that feel easy to control.",
                "Press smoothly upward while sitting upright.",
                "Lower gently to ear level before the next rep.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_incline_pushup",
            name = "Wall or Bench Push-Up",
            targetMuscle = "Chest, Shoulders & Core",
            category = "Upper Push",
            difficulty = "Beginner",
            equipment = "Wall or flat bench",
            shortDescription = "A beginner-friendly pushing option using an elevated surface so the angle stays manageable.",
            beginnerTips = listOf(
                "Place hands slightly wider than shoulder width.",
                "Move your whole body smoothly as one unit.",
                "Adjust distance from the bench to make it easier.",
            ),
        ),
        ExerciseLibraryItem(
            id = "ex_dead_bug",
            name = "Gentle Dead Bug",
            targetMuscle = "Core & Stability",
            category = "Cardio & Core",
            difficulty = "Beginner",
            equipment = "Exercise mat",
            shortDescription = "A slow floor exercise focusing on calm breathing and gentle coordination.",
            beginnerTips = listOf(
                "Lie comfortably on a mat with knees bent up.",
                "Slowly tap one heel down at a time.",
                "Stop whenever you need a short breath.",
            ),
        ),
    )

    private fun coreSessionExercisesA() = listOf(
        WorkoutExercise(
            id = "w1s1_1",
            name = "Treadmill Walk",
            setsAndRepsDemo = "5 min easy pace (demo)",
            restGuidance = "No rest needed",
            shortInstruction = "Warm up at a relaxed walking speed to settle in.",
            equipment = "Treadmill",
            muscleGroup = "Warm-up",
        ),
        WorkoutExercise(
            id = "w1s1_2",
            name = "Bodyweight Squat",
            setsAndRepsDemo = "2 sets × 8–10 reps (demo)",
            restGuidance = "60–90 sec rest",
            shortInstruction = "Sit back slowly as if lowering toward a chair, then stand smoothly.",
            equipment = "No equipment",
            muscleGroup = "Legs",
        ),
        WorkoutExercise(
            id = "w1s1_3",
            name = "Machine Chest Press",
            setsAndRepsDemo = "2 sets × 10 reps (demo)",
            restGuidance = "60–90 sec rest",
            shortInstruction = "Start with a light pin setting. Push smoothly and return slowly.",
            equipment = "Chest press machine",
            muscleGroup = "Chest & Arms",
        ),
        WorkoutExercise(
            id = "w1s1_4",
            name = "Lat Pulldown",
            setsAndRepsDemo = "2 sets × 10 reps (demo)",
            restGuidance = "60–90 sec rest",
            shortInstruction = "Pull the bar calmly toward your upper chest while staying seated.",
            equipment = "Cable pulldown",
            muscleGroup = "Back",
        ),
        WorkoutExercise(
            id = "w1s1_5",
            name = "Treadmill Walk",
            setsAndRepsDemo = "5 min cool-down (demo)",
            restGuidance = "Take your time",
            shortInstruction = "Slow the pace down and finish feeling calm and accomplished.",
            equipment = "Treadmill",
            muscleGroup = "Cool-down",
        ),
    )

    private fun coreSessionExercisesB() = listOf(
        WorkoutExercise(
            id = "w1s2_1",
            name = "Treadmill Walk",
            setsAndRepsDemo = "5 min warm-up (demo)",
            restGuidance = "Relaxed pace",
            shortInstruction = "Ease into your session with a comfortable walk.",
            equipment = "Treadmill",
            muscleGroup = "Warm-up",
        ),
        WorkoutExercise(
            id = "w1s2_2",
            name = "Leg Press Machine",
            setsAndRepsDemo = "2 sets × 10 reps (demo)",
            restGuidance = "60–90 sec rest",
            shortInstruction = "Keep a gentle bend in your knees and move at a steady rhythm.",
            equipment = "Leg press machine",
            muscleGroup = "Legs",
        ),
        WorkoutExercise(
            id = "w1s2_3",
            name = "Seated Row",
            setsAndRepsDemo = "2 sets × 10 reps (demo)",
            restGuidance = "60–90 sec rest",
            shortInstruction = "Sit tall and draw the handles smoothly toward your waist.",
            equipment = "Seated row machine",
            muscleGroup = "Back",
        ),
        WorkoutExercise(
            id = "w1s2_4",
            name = "Wall or Bench Push-Up",
            setsAndRepsDemo = "2 sets × 8 reps (demo)",
            restGuidance = "60 sec rest",
            shortInstruction = "Pick a comfortable wall or bench height that feels steady.",
            equipment = "Bench or wall",
            muscleGroup = "Chest & Core",
        ),
        WorkoutExercise(
            id = "w1s2_5",
            name = "Gentle Dead Bug",
            setsAndRepsDemo = "2 sets × 6 per side (demo)",
            restGuidance = "45–60 sec rest",
            shortInstruction = "Slow alternating heel taps while breathing calmly.",
            equipment = "Mat",
            muscleGroup = "Core",
        ),
    )

    val initialProgrammeWeeks: List<ProgrammeWeek> = listOf(
        ProgrammeWeek(
            weekNumber = 1,
            title = "Getting Comfortable",
            description = "Learn where basic machines are and experience two calm, low-pressure sessions.",
            optionalActivity = "Optional: 15-minute easy walk outdoors",
            sessions = listOf(
                WorkoutSession(
                    id = "w1_s1",
                    weekNumber = 1,
                    sessionNumber = 1,
                    title = "First Steps Full Body",
                    subtitle = "Gentle introduction to basic machines and bodyweight.",
                    estimatedMinutes = 30,
                    exercises = coreSessionExercisesA(),
                    isCompleted = true,
                ),
                WorkoutSession(
                    id = "w1_s2",
                    weekNumber = 1,
                    sessionNumber = 2,
                    title = "Easy Machines & Core",
                    subtitle = "Build familiarity with seated pulling and leg support.",
                    estimatedMinutes = 30,
                    exercises = coreSessionExercisesB(),
                    isCompleted = false,
                ),
            ),
        ),
        ProgrammeWeek(
            weekNumber = 2,
            title = "Building the Habit",
            description = "Repeat approachable movements so the gym floor starts feeling familiar.",
            optionalActivity = "Optional: light stretching or evening campus walk",
            sessions = listOf(
                WorkoutSession(
                    id = "w2_s1",
                    weekNumber = 2,
                    sessionNumber = 1,
                    title = "Steady Full Body A",
                    subtitle = "Revisiting Week 1 basics with calm pacing.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesA(),
                ),
                WorkoutSession(
                    id = "w2_s2",
                    weekNumber = 2,
                    sessionNumber = 2,
                    title = "Steady Full Body B",
                    subtitle = "Comfortable repetition and easy breathing.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesB(),
                ),
            ),
        ),
        ProgrammeWeek(
            weekNumber = 3,
            title = "Finding Your Rhythm",
            description = "Practice keeping a relaxed two-day schedule even during busy weeks.",
            optionalActivity = "Optional: 20-minute walk with music or friends",
            sessions = listOf(
                WorkoutSession(
                    id = "w3_s1",
                    weekNumber = 3,
                    sessionNumber = 1,
                    title = "Balanced Basics A",
                    subtitle = "Smooth control on squats, press, and pulldown.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesA(),
                ),
                WorkoutSession(
                    id = "w3_s2",
                    weekNumber = 3,
                    sessionNumber = 2,
                    title = "Balanced Basics B",
                    subtitle = "Supported leg press, seated row, and gentle core.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesB(),
                ),
            ),
        ),
        ProgrammeWeek(
            weekNumber = 4,
            title = "Growing Confidence",
            description = "Move through your session smoothly without needing to second-guess every step.",
            optionalActivity = "Optional: easy mobility or casual walk",
            sessions = listOf(
                WorkoutSession(
                    id = "w4_s1",
                    weekNumber = 4,
                    sessionNumber = 1,
                    title = "Confidence Flow A",
                    subtitle = "Familiar setup with unhurried rest breaks.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesA(),
                ),
                WorkoutSession(
                    id = "w4_s2",
                    weekNumber = 4,
                    sessionNumber = 2,
                    title = "Confidence Flow B",
                    subtitle = "Steady focus on posture and comfort.",
                    estimatedMinutes = 35,
                    exercises = coreSessionExercisesB(),
                ),
            ),
        ),
        ProgrammeWeek(
            weekNumber = 5,
            title = "Building Consistency",
            description = "Celebrate showing up regularly — even shorter days count toward your goal.",
            optionalActivity = "Optional: light weekend walk",
            sessions = listOf(
                WorkoutSession(
                    id = "w5_s1",
                    weekNumber = 5,
                    sessionNumber = 1,
                    title = "Consistent Practice A",
                    subtitle = "Keep movement simple, steady, and enjoyable.",
                    estimatedMinutes = 40,
                    exercises = coreSessionExercisesA(),
                ),
                WorkoutSession(
                    id = "w5_s2",
                    weekNumber = 5,
                    sessionNumber = 2,
                    title = "Consistent Practice B",
                    subtitle = "Smooth transitions across your favourite stations.",
                    estimatedMinutes = 40,
                    exercises = coreSessionExercisesB(),
                ),
            ),
        ),
        ProgrammeWeek(
            weekNumber = 6,
            title = "Your First Milestone",
            description = "Wrap up six weeks of showing up and decide what rhythm fits you next.",
            optionalActivity = "Optional: reflect on how much easier starting feels",
            sessions = listOf(
                WorkoutSession(
                    id = "w6_s1",
                    weekNumber = 6,
                    sessionNumber = 1,
                    title = "Milestone Session A",
                    subtitle = "Notice how natural your warm-up and machines feel.",
                    estimatedMinutes = 40,
                    exercises = coreSessionExercisesA(),
                ),
                WorkoutSession(
                    id = "w6_s2",
                    weekNumber = 6,
                    sessionNumber = 2,
                    title = "Milestone Session B",
                    subtitle = "Finish your starter block on your own terms.",
                    estimatedMinutes = 40,
                    exercises = coreSessionExercisesB(),
                ),
            ),
        ),
    )

    val initialPods: List<BeginnerPod> = listOf(
        BeginnerPod(
            id = "pod_campus_morning",
            name = "Morning Starters Pod",
            vibeLabel = "Calm 2-day rhythm",
            sharedWeeklyGoal = "Complete 2 gentle sessions together this week",
            goalCompleted = 5,
            goalTarget = 8,
            isJoined = true,
            members = listOf(
                PodMember("m1", "Tushar J.", "TJ", "You", 1),
                PodMember("m2", "Ananya R.", "AR", "Week 1", 2),
                PodMember("m3", "Rohan K.", "RK", "Week 2", 1),
                PodMember("m4", "Meera S.", "MS", "Week 1", 1),
            ),
            messages = listOf(
                PodMessage(
                    id = "msg1",
                    authorName = "Ananya R.",
                    authorInitials = "AR",
                    message = "Finally walked into the machine area without turning back. Felt good!",
                    timeLabel = "Yesterday",
                ),
                PodMessage(
                    id = "msg2",
                    authorName = "Rohan K.",
                    authorInitials = "RK",
                    message = "Only had time for a 20-minute walk + squats today, counting it as a win.",
                    timeLabel = "Today, 8:15 AM",
                ),
                PodMessage(
                    id = "msg3",
                    authorName = "Meera S.",
                    authorInitials = "MS",
                    message = "Good luck with exams this week everyone — zero pressure on timing.",
                    timeLabel = "Today, 10:02 AM",
                ),
            ),
        ),
        BeginnerPod(
            id = "pod_evening_unwind",
            name = "After-Class Walk & Lift",
            vibeLabel = "Evening friendly",
            sharedWeeklyGoal = "Show up once before Friday evening",
            goalCompleted = 3,
            goalTarget = 5,
            isJoined = false,
            members = listOf(
                PodMember("m5", "Kabir N.", "KN", "Week 2", 1),
                PodMember("m6", "Priya D.", "PD", "Week 1", 1),
                PodMember("m7", "Siddharth V.", "SV", "Returning", 1),
            ),
            messages = listOf(
                PodMessage(
                    id = "msg4",
                    authorName = "Kabir N.",
                    authorInitials = "KN",
                    message = "6 PM gym slot is quieter than I expected. Starting small helps.",
                    timeLabel = "2 days ago",
                ),
            ),
        ),
        BeginnerPod(
            id = "pod_weekend_pace",
            name = "Slow Weekend Crew",
            vibeLabel = "Flexible schedule",
            sharedWeeklyGoal = "Fit in one weekend session or walk",
            goalCompleted = 2,
            goalTarget = 4,
            isJoined = false,
            members = listOf(
                PodMember("m8", "Neha P.", "NP", "Week 1", 1),
                PodMember("m9", "Arjun M.", "AM", "Week 3", 1),
                PodMember("m10", "Isha T.", "IT", "Returning", 0),
                PodMember("m11", "Dev G.", "DG", "Week 1", 0),
            ),
            messages = listOf(
                PodMessage(
                    id = "msg5",
                    authorName = "Neha P.",
                    authorInitials = "NP",
                    message = "Saturday mornings work best when weekdays are packed.",
                    timeLabel = "Sunday",
                ),
            ),
        ),
    )

    val encouragementMessages = listOf(
        "Showing up is already progress.",
        "Small steps. Strong habits.",
        "You never have to figure out everything on day one.",
        "Going slow still moves you forward.",
    )
}
