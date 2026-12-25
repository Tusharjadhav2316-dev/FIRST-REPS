package com.example.ui.screens.programme

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import com.example.data.model.ProgrammeWeek
import com.example.ui.components.DarkBrandHeroSurface
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.LimeProgressBar
import com.example.ui.components.SoftTagChip
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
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
fun ProgrammeScreen(
    uiState: FirstRepsUiState,
    onToggleWeekExpanded: (Int) -> Unit,
    onOpenWorkout: (String) -> Unit,
    onToggleSessionCompleted: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "prog_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Six-Week Plan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Two calm sessions each week — open any week anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                    Surface(
                        onClick = onOpenExerciseLibrary,
                        shape = RoundedCornerShape(14.dp),
                        color = ForestGreenContainer,
                        modifier = Modifier.testTag("programme_library_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = "Open Exercise Library",
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.labelLarge,
                                color = ForestGreen,
                            )
                        }
                    }
                }
            }

            item(key = "prog_summary") {
                DarkBrandHeroSurface {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Starter Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmOffWhite,
                            )
                            SoftTagChip(
                                label = "${uiState.totalSessionsCompleted}/${uiState.totalSessionsPlanned} done",
                                containerColor = LimeGreen,
                                contentColor = OnLimeGreen,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LimeProgressBar(
                            progress = uiState.overallProgrammeProgress,
                            height = 8.dp,
                            trackColor = ForestGreenMuted,
                            fillColor = LimeGreen,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Weeks are flexible. You are never locked out or reset for taking a break.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmOffWhite.copy(alpha = 0.78f),
                        )
                    }
                }
            }

            items(
                items = uiState.programmeWeeks,
                key = { "week_${it.weekNumber}" },
            ) { week ->
                ProgrammeWeekCard(
                    week = week,
                    isExpanded = uiState.expandedWeekNumber == week.weekNumber,
                    onToggleExpand = { onToggleWeekExpanded(week.weekNumber) },
                    onOpenWorkout = onOpenWorkout,
                    onToggleSessionCompleted = onToggleSessionCompleted,
                )
            }

            item(key = "prog_disclaimer") {
                DemoNoticeBanner(
                    text = "Demonstration programme labels and sessions only. Exercise content will be professionally reviewed before real-world publication.",
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ProgrammeWeekCard(
    week: ProgrammeWeek,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenWorkout: (String) -> Unit,
    onToggleSessionCompleted: (String) -> Unit,
) {
    val allDone = week.completedCount == week.totalCount && week.totalCount > 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("programme_week_${week.weekNumber}"),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded || allDone) ForestGreen.copy(alpha = 0.4f) else OutlineSubtle,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (allDone) LimeGreen else ForestGreenContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "W${week.weekNumber}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (allDone) OnLimeGreen else ForestGreen,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = week.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Text(
                        text = "${week.completedCount} of ${week.totalCount} sessions completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse week" else "Expand week",
                    tint = ForestGreen,
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = week.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                    LimeProgressBar(progress = week.progressFraction, height = 6.dp)
                    Spacer(modifier = Modifier.height(2.dp))
                    week.sessions.forEach { session ->
                        Surface(
                            onClick = { onOpenWorkout(session.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (session.isCompleted) LimeGreenSoft else WarmOffWhite,
                            border = BorderStroke(
                                1.dp,
                                if (session.isCompleted) ForestGreen.copy(alpha = 0.25f) else OutlineSubtle,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("programme_session_${session.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IconButton(
                                    onClick = { onToggleSessionCompleted(session.id) },
                                    modifier = Modifier.testTag("toggle_done_${session.id}"),
                                ) {
                                    Icon(
                                        imageVector = if (session.isCompleted) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.RadioButtonUnchecked
                                        },
                                        contentDescription = if (session.isCompleted) "Mark incomplete" else "Mark done",
                                        tint = if (session.isCompleted) ForestGreen else InkSecondary,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Session ${session.sessionNumber}: ${session.title}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = "~${session.estimatedMinutes} min · ${session.exercises.size} moves",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                                Text(
                                    text = "Open",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = week.optionalActivity,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                    )
                }
            }
        }
    }
}
