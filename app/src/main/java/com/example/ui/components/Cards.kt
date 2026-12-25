package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BeginnerPod
import com.example.data.model.ExerciseLibraryItem
import com.example.data.model.WorkoutSession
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

@Composable
fun WorkoutCard(
    session: WorkoutSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "View Session",
    testTag: String = "",
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, if (session.isCompleted) ForestGreen.copy(alpha = 0.35f) else OutlineSubtle),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SoftTagChip(
                    label = "Week ${session.weekNumber} · Session ${session.sessionNumber}",
                    containerColor = if (session.isCompleted) LimeGreenSoft else ForestGreenContainer,
                    contentColor = ForestGreen,
                )
                if (session.isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = ForestGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ForestGreen,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = session.title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = session.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "~${session.estimatedMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "${session.exercises.size} moves",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestGreen,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(
    item: ExerciseLibraryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, OutlineSubtle),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.targetMuscle} · ${item.equipment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                SoftTagChip(
                    label = item.difficulty,
                    containerColor = LimeGreenSoft,
                    contentColor = OnLimeGreen,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SoftTagChip(
                    label = item.category,
                    containerColor = SurfaceTinted,
                    contentColor = InkSecondary,
                )
                Text(
                    text = "View tips",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                )
            }
        }
    }
}

@Composable
fun PodCard(
    pod: BeginnerPod,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "View Pod",
    testTag: String = "",
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, if (pod.isJoined) ForestGreen.copy(alpha = 0.35f) else OutlineSubtle),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ForestGreenContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = pod.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${pod.memberCount} members · ${pod.vibeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
                if (pod.isJoined) {
                    SoftTagChip(
                        label = "Joined",
                        containerColor = LimeGreen,
                        contentColor = OnLimeGreen,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = pod.sharedWeeklyGoal,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LimeProgressBar(
                progress = pod.progressFraction,
                height = 7.dp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    pod.members.take(4).forEachIndexed { index, member ->
                        Box(
                            modifier = Modifier
                                .offset(x = (-8 * index).dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SurfaceCard)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(if (index % 2 == 0) ForestGreen else ForestGreenContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = member.initials,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (index % 2 == 0) LimeGreen else ForestGreen,
                            )
                        }
                    }
                }
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen,
                )
            }
        }
    }
}
