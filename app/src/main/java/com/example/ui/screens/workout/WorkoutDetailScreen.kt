package com.example.ui.screens.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkoutExercise
import com.example.data.model.WorkoutSession
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.LimeAccentButton
import com.example.ui.components.LimeProgressBar
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SoftTagChip
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceTinted
import com.example.ui.theme.WarmOffWhite

@Composable
fun WorkoutDetailScreen(
    session: WorkoutSession,
    isSessionStarted: Boolean,
    checkedExerciseIds: Set<String>,
    justCompletedTitle: String?,
    onBack: () -> Unit,
    onStartSession: () -> Unit,
    onToggleExerciseChecked: (String) -> Unit,
    onCompleteSession: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val checkedCount = session.exercises.count { checkedExerciseIds.contains(it.id) }
    val sessionProgress = if (session.exercises.isEmpty()) 0f else checkedCount.toFloat() / session.exercises.size.toFloat()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            TopBackHeader(
                title = "Workout Detail",
                subtitle = "Week ${session.weekNumber} · Session ${session.sessionNumber}",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "session_hero") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = ForestGreen,
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SoftTagChip(
                                    label = if (session.isCompleted) "Completed (Demo)" else "Beginner Session",
                                    containerColor = LimeGreen,
                                    contentColor = OnLimeGreen,
                                )
                                Text(
                                    text = "Demo Guide",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmOffWhite.copy(alpha = 0.75f),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmOffWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = session.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmOffWhite.copy(alpha = 0.8f),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = LimeGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "~${session.estimatedMinutes} min",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmOffWhite,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FitnessCenter,
                                        contentDescription = null,
                                        tint = LimeGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${session.exercises.size} exercises",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmOffWhite,
                                    )
                                }
                            }
                        }
                    }
                }

                // Friendly completion confirmation banner
                if (justCompletedTitle != null) {
                    item(key = "completed_banner") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = LimeGreenSoft,
                            border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(LimeGreen),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OnLimeGreen,
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Session checked off!",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ForestGreen,
                                    )
                                    Text(
                                        text = "Nice work showing up for $justCompletedTitle. (Demo saved in memory.)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Demo progress indicator while started
                item(key = "demo_mode_progress") {
                    AnimatedVisibility(visible = isSessionStarted) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ForestGreenContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Demo session in progress",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen,
                                    )
                                    Text(
                                        text = "$checkedCount / ${session.exercises.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ForestGreen,
                                    )
                                }
                                LimeProgressBar(progress = sessionProgress, height = 7.dp)
                                Text(
                                    text = "Tap any circle below to check off exercises at your own pace.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }

                item(key = "demo_disclaimer") {
                    DemoNoticeBanner(
                        text = "Demonstration content only: Sets, reps, and short instructions are placeholder examples and have not yet been reviewed by certified fitness or medical professionals.",
                    )
                }

                item(key = "exercises_heading") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Exercises (${session.exercises.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen,
                        )
                        Surface(
                            onClick = onOpenExerciseLibrary,
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceTinted,
                        ) {
                            Text(
                                text = "Exercise Library",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ForestGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = session.exercises,
                    key = { _, ex -> ex.id },
                ) { index, exercise ->
                    WorkoutExerciseItemCard(
                        index = index + 1,
                        exercise = exercise,
                        isChecked = checkedExerciseIds.contains(exercise.id),
                        interactive = isSessionStarted,
                        onToggleCheck = { onToggleExerciseChecked(exercise.id) },
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Bottom Action Bar
            Surface(
                color = WarmOffWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    if (!isSessionStarted) {
                        LimeAccentButton(
                            text = if (session.isCompleted) "Practice Session Again (Demo)" else "Start Session (Demo)",
                            onClick = onStartSession,
                            trailingIcon = Icons.Rounded.PlayArrow,
                            testTag = "workout_start_session_button",
                        )
                    } else {
                        PrimaryButton(
                            text = "Finish & Mark Session Done",
                            onClick = onCompleteSession,
                            leadingIcon = Icons.Rounded.CheckCircle,
                            testTag = "workout_complete_session_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutExerciseItemCard(
    index: Int,
    exercise: WorkoutExercise,
    isChecked: Boolean,
    interactive: Boolean,
    onToggleCheck: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (isChecked) LimeGreenSoft else SurfaceCard,
        border = BorderStroke(1.dp, if (isChecked) ForestGreen.copy(alpha = 0.3f) else OutlineSubtle),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (interactive) {
                IconButton(
                    onClick = onToggleCheck,
                    modifier = Modifier.testTag("check_exercise_${exercise.id}"),
                ) {
                    Icon(
                        imageVector = if (isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isChecked) "Exercise checked" else "Check exercise",
                        tint = if (isChecked) ForestGreen else InkSecondary,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(ForestGreenContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$index",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestGreen,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${exercise.setsAndRepsDemo}  ·  ${exercise.restGuidance}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ForestGreen,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exercise.shortInstruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SoftTagChip(
                        label = exercise.muscleGroup,
                        containerColor = SurfaceTinted,
                        contentColor = InkSecondary,
                    )
                    SoftTagChip(
                        label = exercise.equipment,
                        containerColor = SurfaceTinted,
                        contentColor = InkSecondary,
                    )
                }
            }
        }
    }
}
