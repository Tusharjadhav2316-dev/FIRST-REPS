package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.OnboardingDraft
import com.example.data.remote.FirestoreDataSource
import com.example.data.repository.AuthRepository
import com.example.data.repository.UserRepository
import com.example.ui.components.FirstRepsBrandMark
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.SignUpScreen
import com.example.ui.screens.exercise.ExerciseLibraryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.pods.PodsScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.programme.ProgrammeScreen
import com.example.ui.screens.returnpass.ReturnPassScreen
import com.example.ui.screens.welcome.WelcomeScreen
import com.example.ui.screens.workout.WorkoutDetailScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.FirstRepsViewModel
import com.example.viewmodel.state.AuthActionState
import com.example.viewmodel.state.AuthUiState
import com.google.firebase.firestore.FirebaseFirestore

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = Screen.Home.route,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home",
    ),
    BottomNavTab(
        route = Screen.Programme.route,
        label = "Programme",
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_programme",
    ),
    BottomNavTab(
        route = Screen.Pods.route,
        label = "Pods",
        selectedIcon = Icons.Rounded.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_tab_pods",
    ),
    BottomNavTab(
        route = Screen.Profile.route,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile",
    ),
)

@Composable
fun FirstRepsApp(
    authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AuthViewModel(
                    authRepository = AuthRepository(),
                    userRepository = UserRepository(FirestoreDataSource(db)),
                )
            }
        },
    ),
) {
    val context = LocalContext.current
    val authUiState by authViewModel.authUiState.collectAsStateWithLifecycle()
    val authActionState by authViewModel.actionState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        authViewModel.attemptSilentAutoSignInOnce(context)
    }

    when (val state = authUiState) {
        AuthUiState.Loading -> {
            AuthLoadingScreen("Checking your session…")
        }

        AuthUiState.Unauthenticated -> {
            UnauthenticatedNavHost(
                actionState = authActionState,
                onSignInWithGoogle = { nameHint ->
                    authViewModel.signInWithGoogle(context, nameHint = nameHint)
                },
                onClearError = authViewModel::clearActionMessages,
            )
        }

        is AuthUiState.Authenticated -> {
            key(state.uid) {
                when {
                    !state.hasLoadedAccount && state.profileLoadError != null -> {
                        AccountLoadErrorScreen(
                            message = state.profileLoadError,
                            onRetry = authViewModel::retryLoadAccount,
                            onSignOut = { authViewModel.signOut(context) },
                        )
                    }

                    !state.hasLoadedAccount -> {
                        AuthLoadingScreen("Loading your profile…")
                    }

                    !state.userAccount.hasCompleteOnboarding -> {
                        var onboardingDraft by remember(state.uid) {
                            mutableStateOf(OnboardingDraft.fromAccount(state.userAccount))
                        }
                        OnboardingScreen(
                            draft = onboardingDraft,
                            isSaving = state.isSavingOnboarding,
                            errorMessage = state.onboardingError,
                            onDraftChange = { onboardingDraft = it },
                            onSubmit = { submitted ->
                                authViewModel.completeOnboarding(submitted)
                            },
                            onClearError = authViewModel::clearOnboardingError,
                            onSignOutRequested = { authViewModel.signOut(context) },
                        )
                    }

                    else -> {
                        AuthenticatedAppContent(
                            authState = state,
                            onSaveProfile = { draft, onResult ->
                                authViewModel.saveProfileChanges(draft) { success, _ ->
                                    onResult(success)
                                }
                            },
                            onClearProfileMessages = authViewModel::clearProfileMessages,
                            onLogout = { authViewModel.signOut(context) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthLoadingScreen(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            FirstRepsBrandMark(darkText = true)
            CircularProgressIndicator(
                modifier = Modifier.size(30.dp),
                color = ForestGreen,
                trackColor = LimeGreen.copy(alpha = 0.35f),
                strokeWidth = 3.dp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
    }
}

@Composable
private fun AccountLoadErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Unable to load profile",
                tint = ForestGreen,
                modifier = Modifier.size(44.dp),
            )
            Text(
                text = "Couldn't load your profile",
                style = MaterialTheme.typography.headlineSmall,
                color = ForestGreen,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            PrimaryButton(
                text = "Try Again",
                onClick = onRetry,
                testTag = "account_load_retry_button",
            )
            SecondaryButton(
                text = "Sign Out",
                onClick = onSignOut,
                testTag = "account_load_signout_button",
            )
        }
    }
}

@Composable
private fun UnauthenticatedNavHost(
    actionState: AuthActionState,
    onSignInWithGoogle: (nameHint: String?) -> Unit,
    onClearError: () -> Unit,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStarted = {
                    onClearError()
                    navController.navigate(Screen.SignUp.route)
                },
                onLoginClick = {
                    onClearError()
                    navController.navigate(Screen.Login.route)
                },
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                actionState = actionState,
                onBack = {
                    onClearError()
                    navController.popBackStack()
                },
                onSignUpWithGoogle = { nameHint -> onSignInWithGoogle(nameHint) },
                onNavigateToLogin = {
                    onClearError()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route)
                        launchSingleTop = true
                    }
                },
                onClearError = onClearError,
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                actionState = actionState,
                onBack = {
                    onClearError()
                    navController.popBackStack()
                },
                onSignInWithGoogle = { onSignInWithGoogle(null) },
                onNavigateToSignUp = {
                    onClearError()
                    navController.navigate(Screen.SignUp.route) {
                        popUpTo(Screen.Welcome.route)
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    authState: AuthUiState.Authenticated,
    onSaveProfile: (OnboardingDraft, (Boolean) -> Unit) -> Unit,
    onClearProfileMessages: () -> Unit,
    onLogout: () -> Unit,
) {
    val featureViewModel: FirstRepsViewModel = viewModel(key = authState.uid)
    val uiState by featureViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in mainBottomTabRoutes

    LaunchedEffect(authState.userAccount.fullName, authState.userAccount.email) {
        featureViewModel.syncAuthenticatedAccount(
            name = authState.userAccount.fullName,
            email = authState.userAccount.email,
        )
    }

    fun navigateToMainTab(route: String) {
        navController.navigate(route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = WarmOffWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceCard,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    bottomNavTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToMainTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnLimeGreen,
                                selectedTextColor = ForestGreen,
                                indicatorColor = LimeGreen,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary,
                            ),
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (showBottomBar) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        userAccount = authState.userAccount,
                        uiState = uiState,
                        isSyncingProfile = authState.isSyncingProfile,
                        profileError = authState.profileError,
                        onStartWorkout = { sessionId ->
                            featureViewModel.resetWorkoutSessionDraft()
                            navController.navigate(Screen.WorkoutDetail.createRoute(sessionId))
                        },
                        onOpenProgramme = { navigateToMainTab(Screen.Programme.route) },
                        onOpenPods = { navigateToMainTab(Screen.Pods.route) },
                        onOpenExerciseLibrary = { navController.navigate(Screen.ExerciseLibrary.route) },
                        onOpenReturnPass = { navController.navigate(Screen.ReturnPass.route) },
                        onOpenProfile = { navigateToMainTab(Screen.Profile.route) },
                    )
                }

                composable(Screen.Programme.route) {
                    ProgrammeScreen(
                        uiState = uiState,
                        onToggleWeekExpanded = featureViewModel::toggleExpandedWeek,
                        onOpenWorkout = { sessionId ->
                            featureViewModel.resetWorkoutSessionDraft()
                            navController.navigate(Screen.WorkoutDetail.createRoute(sessionId))
                        },
                        onToggleSessionCompleted = featureViewModel::toggleSessionCompletedFromProgramme,
                        onOpenExerciseLibrary = { navController.navigate(Screen.ExerciseLibrary.route) },
                    )
                }

                composable(Screen.Pods.route) {
                    PodsScreen(
                        pods = uiState.pods,
                        onToggleJoinPod = featureViewModel::toggleJoinPod,
                        onPostMessage = featureViewModel::postPodEncouragement,
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        userAccount = authState.userAccount,
                        workoutRemindersEnabled = uiState.user.workoutRemindersEnabled,
                        gentleCheckInsEnabled = uiState.user.gentleCheckInsEnabled,
                        podUpdatesEnabled = uiState.user.podUpdatesEnabled,
                        isSyncingProfile = authState.isSyncingProfile,
                        isSavingProfile = authState.isSavingProfile,
                        profileError = authState.profileError,
                        profileSaveSuccessMessage = authState.profileSaveSuccessMessage,
                        onSaveProfile = onSaveProfile,
                        onClearMessages = onClearProfileMessages,
                        onToggleWorkoutReminders = featureViewModel::toggleWorkoutReminders,
                        onToggleGentleCheckIns = featureViewModel::toggleGentleCheckIns,
                        onTogglePodUpdates = featureViewModel::togglePodUpdates,
                        onOpenReturnPass = { navController.navigate(Screen.ReturnPass.route) },
                        onOpenExerciseLibrary = { navController.navigate(Screen.ExerciseLibrary.route) },
                        onLogout = {
                            featureViewModel.resetDemoSessionForLogout()
                            onLogout()
                        },
                    )
                }

                composable(
                    route = Screen.WorkoutDetail.route,
                    arguments = listOf(navArgument("sessionId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    val sessionId = backStackEntry.arguments?.getString("sessionId").orEmpty()
                    val session = featureViewModel.findWorkoutSession(sessionId) ?: uiState.nextWorkoutSession
                    WorkoutDetailScreen(
                        session = session,
                        isSessionStarted = uiState.isWorkoutSessionStarted,
                        checkedExerciseIds = uiState.activeWorkoutCheckedExerciseIds,
                        justCompletedTitle = uiState.lastCompletedSessionTitle,
                        onBack = { navController.popBackStack() },
                        onStartSession = featureViewModel::startWorkoutDemo,
                        onToggleExerciseChecked = featureViewModel::toggleExerciseChecked,
                        onCompleteSession = { featureViewModel.completeWorkoutSessionDemo(session.id) },
                        onOpenExerciseLibrary = { navController.navigate(Screen.ExerciseLibrary.route) },
                    )
                }

                composable(Screen.ExerciseLibrary.route) {
                    ExerciseLibraryScreen(
                        searchQuery = uiState.exerciseSearchQuery,
                        selectedCategory = uiState.selectedExerciseCategory,
                        exercises = uiState.filteredExercises,
                        onSearchChange = featureViewModel::updateExerciseSearch,
                        onCategorySelected = featureViewModel::selectExerciseCategory,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(Screen.ReturnPass.route) {
                    ReturnPassScreen(
                        activeOption = uiState.activeReturnPassOption,
                        onSelectOption = featureViewModel::selectReturnPassOption,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
