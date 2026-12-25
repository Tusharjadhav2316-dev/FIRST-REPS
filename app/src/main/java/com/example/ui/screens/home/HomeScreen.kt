package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserAccount
import com.example.data.sample.SampleData
import com.example.ui.components.DarkBrandHeroSurface
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EncouragementCallout
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.LimeAccentButton
import com.example.ui.components.PodCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftTagChip
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite
import com.example.viewmodel.FirstRepsUiState

@Composable
fun HomeScreen(
    userAccount: UserAccount,
    uiState: FirstRepsUiState,
    isSyncingProfile: Boolean,
    profileError: String?,
    onStartWorkout: (String) -> Unit,
    onOpenProgramme: () -> Unit,
    onOpenPods: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenReturnPass: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = userAccount.profile
    val currentWeek = uiState.currentWeek
    val nextSession = uiState.nextWorkoutSession
    val joinedPod = uiState.primaryJoinedPod

    val welcomeMessage = when (profile?.primaryGoal) {
        "Build a consistent gym habit" -> "Two sessions a week. Small steps. Real consistency."
        "Build strength" -> "Your fitness journey starts here."
        "Improve overall fitness" -> "Small steps today build lasting confidence."
        "Improve stamina" -> "Steady movement, calm pace, zero pressure."
        else -> "Everyone starts at rep one."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmOffWhite),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Greeting Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hey, ${userAccount.firstName}!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForestGreen,
                            modifier = Modifier.testTag("home_greeting_name"),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = welcomeMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.testTag("home_welcome_message"),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenProfile)
                            .padding(2.dp)
                            .testTag("home_avatar_button"),
                    ) {
                        InitialsAvatar(
                            initials = userAccount.initials,
                            size = 46.dp,
                        )
                    }
                }
            }

            if (isSyncingProfile || profileError != null) {
                item(key = "sync_status") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (profileError != null) MaterialTheme.colorScheme.errorContainer else LimeGreenSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = profileError ?: "Refreshing your profile…",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (profileError != null) MaterialTheme.colorScheme.onErrorContainer else ForestGreen,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Active Return Pass status badge if user selected one
            if (uiState.activeReturnPassOption != null) {
                item(key = "return_pass_active_pill") {
                    Surface(
                        onClick = onOpenReturnPass,
                        shape = RoundedCornerShape(14.dp),
                        color = LimeGreenSoft,
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Return Pass: ${uiState.activeReturnPassOption.statusLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ForestGreen,
                                )
                                Text(
                                    text = "Tap anytime to adjust your pace.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Signature Dark Forest Green Personalized Hero Card (no fake progress stats)
            item(key = "programme_hero") {
                DarkBrandHeroSurface {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SoftTagChip(
                                label = "STARTER PLAN",
                                containerColor = LimeGreen,
                                contentColor = OnLimeGreen,
                            )
                            Text(
                                text = "2 calm sessions/week",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmOffWhite.copy(alpha = 0.85f),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Everyone starts at rep one.",
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmOffWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (profile != null) {
                                "Focused on ${profile.primaryGoal.lowercase()} at a beginner-friendly pace."
                            } else {
                                "Six-week beginner structure built for consistency."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmOffWhite.copy(alpha = 0.82f),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PREFERRED DAYS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LimeGreen.copy(alpha = 0.92f),
                                )
                                Text(
                                    text = profile?.formattedPreferredDays ?: "Set in Profile",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmOffWhite,
                                )
                            }
                            Surface(
                                onClick = onOpenProgramme,
                                shape = RoundedCornerShape(12.dp),
                                color = ForestGreenMuted,
                                modifier = Modifier.testTag("view_programme_chip"),
                            ) {
                                Text(
                                    text = "Preview plan",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = WarmOffWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Personalized Profile Summary Card (backed directly by Firestore)
            item(key = "profile_summary") {
                SectionHeader(
                    title = "Your beginner setup",
                    actionLabel = "Edit",
                    onActionClick = onOpenProfile,
                    actionTestTag = "home_edit_profile_link",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_profile_summary_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                ) {
                    if (profile == null) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Profile details aren't available yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Open Profile to add your beginner preferences.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    } else {
                        Column(modifier = Modifier.padding(18.dp)) {
                            ProfileSummaryLine(
                                icon = Icons.Rounded.StarOutline,
                                label = "Experience",
                                value = profile.fitnessExperience,
                            )
                            HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                            ProfileSummaryLine(
                                icon = Icons.Rounded.Flag,
                                label = "Primary goal",
                                value = profile.primaryGoal,
                            )
                            HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                            ProfileSummaryLine(
                                icon = Icons.Rounded.Schedule,
                                label = "Weekly availability",
                                value = profile.formattedWeeklyAvailability,
                            )
                            HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                            ProfileSummaryLine(
                                icon = Icons.Rounded.CalendarMonth,
                                label = "Preferred days",
                                value = profile.formattedPreferredDays,
                            )
                        }
                    }
                }
            }

            // Starter Workout Preview Card
            item(key = "next_workout") {
                SectionHeader(title = "Starter workout preview")
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Week ${nextSession.weekNumber} · Session ${nextSession.sessionNumber} (preview)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = nextSession.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentWeek.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "~${nextSession.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${nextSession.exercises.size} exercises",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        LimeAccentButton(
                            text = "Preview Workout",
                            onClick = { onStartWorkout(nextSession.id) },
                            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "home_start_workout_button",
                        )
                    }
                }
            }

            // Helpful Shortcuts Row: Exercise Library & Return Pass
            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickUtilityTile(
                        icon = Icons.Rounded.MenuBook,
                        title = "Exercise Library",
                        subtitle = "Simple beginner guides",
                        onClick = onOpenExerciseLibrary,
                        testTag = "home_exercise_library_tile",
                        modifier = Modifier.weight(1f),
                    )
                    QuickUtilityTile(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Return Pass",
                        subtitle = "Pause or restart guilt-free",
                        onClick = onOpenReturnPass,
                        testTag = "home_return_pass_tile",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Beginner Pod Preview
            item(key = "pod_preview") {
                SectionHeader(
                    title = "Optional beginner pods",
                    actionLabel = "View Pods",
                    onActionClick = onOpenPods,
                    actionTestTag = "home_view_pods_button",
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (joinedPod != null) {
                    PodCard(
                        pod = joinedPod,
                        onClick = onOpenPods,
                        actionLabel = "Open Pod",
                        testTag = "home_pod_preview_card",
                    )
                } else {
                    Surface(
                        onClick = onOpenPods,
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Going solo works great too",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pods are always optional. Whenever you'd like quiet company, explore a 3–5 member beginner group.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            }

            // Encouragement Callout
            item(key = "encouragement") {
                EncouragementCallout(quote = SampleData.encouragementMessages.first())
            }

            // Transparency Note
            item(key = "phase_note") {
                DemoNoticeBanner(
                    text = "Your account and onboarding profile sync securely with Cloud Firestore. Workout history tracking is planned for a future phase.",
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ProfileSummaryLine(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LimeGreenSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
            )
        }
    }
}

@Composable
private fun QuickUtilityTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(LimeGreenSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
    }
}
