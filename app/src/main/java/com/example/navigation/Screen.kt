package com.example.navigation

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object SignUp : Screen("signup")
    data object Login : Screen("login")
    data object Onboarding : Screen("onboarding")

    // Main 4 bottom-navigation tabs
    data object Home : Screen("home")
    data object Programme : Screen("programme")
    data object Pods : Screen("pods")
    data object Profile : Screen("profile")

    // Secondary screens
    data object WorkoutDetail : Screen("workout_detail/{sessionId}") {
        fun createRoute(sessionId: String): String = "workout_detail/$sessionId"
    }
    data object ExerciseLibrary : Screen("exercise_library")
    data object ReturnPass : Screen("return_pass")
}

val mainBottomTabRoutes = setOf(
    Screen.Home.route,
    Screen.Programme.route,
    Screen.Pods.route,
    Screen.Profile.route,
)
