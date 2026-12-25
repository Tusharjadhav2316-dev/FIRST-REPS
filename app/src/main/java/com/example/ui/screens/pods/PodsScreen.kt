package com.example.ui.screens.pods

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BeginnerPod
import com.example.ui.components.DarkBrandHeroSurface
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.LimeProgressBar
import com.example.ui.components.PodCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftTagChip
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ForestGreenMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PodsScreen(
    pods: List<BeginnerPod>,
    onToggleJoinPod: (String) -> Unit,
    onPostMessage: (podId: String, message: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var inspectedPodId by remember { mutableStateOf<String?>(null) }
    val joinedPod = pods.firstOrNull { it.isJoined }
    val explorePods = pods.filterNot { it.id == joinedPod?.id }
    val inspectedPod = pods.firstOrNull { it.id == inspectedPodId }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "pods_header") {
                Column {
                    Text(
                        text = "Beginner Pods",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ForestGreen,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Optional 3–5 person circles for quiet encouragement. No leaderboards or comparisons.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                }
            }

            item(key = "solo_reassurance") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ForestGreenContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Joining a pod is completely optional — solo training is always fully supported.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestGreen,
                        )
                    }
                }
            }

            if (joinedPod != null) {
                item(key = "active_pod_section") {
                    DarkBrandHeroSurface {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                SoftTagChip(
                                    label = "YOUR POD (DEMO)",
                                    containerColor = LimeGreen,
                                    contentColor = OnLimeGreen,
                                )
                                Text(
                                    text = "${joinedPod.memberCount} members",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmOffWhite.copy(alpha = 0.8f),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = joinedPod.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = WarmOffWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = joinedPod.sharedWeeklyGoal,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmOffWhite.copy(alpha = 0.82f),
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            LimeProgressBar(
                                progress = joinedPod.progressFraction,
                                height = 8.dp,
                                trackColor = ForestGreenMuted,
                                fillColor = LimeGreen,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${joinedPod.goalCompleted} of ${joinedPod.goalTarget} shared weekly check-ins (sample)",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmOffWhite.copy(alpha = 0.78f),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            // Member Initials Row (no weights, calories, or rankings)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                joinedPod.members.take(4).forEach { member ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        InitialsAvatar(
                                            initials = member.initials,
                                            size = 42.dp,
                                            backgroundColor = ForestGreenMuted,
                                            contentColor = LimeGreen,
                                        )
                                        Text(
                                            text = member.name.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmOffWhite,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                onClick = { inspectedPodId = joinedPod.id },
                                shape = RoundedCornerShape(14.dp),
                                color = LimeGreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_active_pod_button"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 13.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "View Pod Notes & Members",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OnLimeGreen,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "explore_heading") {
                SectionHeader(title = "Explore starter pods")
            }

            items(
                items = explorePods,
                key = { it.id },
            ) { pod ->
                PodCard(
                    pod = pod,
                    onClick = { inspectedPodId = pod.id },
                    actionLabel = "Explore Pod",
                    testTag = "explore_pod_${pod.id}",
                )
            }

            item(key = "pods_demo_note") {
                DemoNoticeBanner(
                    text = "Sample pod members and notes shown. Real-time pods and syncing will be added in a future phase.",
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (inspectedPod != null) {
        PodDetailSheet(
            pod = inspectedPod,
            onDismiss = { inspectedPodId = null },
            onToggleJoin = { onToggleJoinPod(inspectedPod.id) },
            onPostMessage = { text -> onPostMessage(inspectedPod.id, text) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PodDetailSheet(
    pod: BeginnerPod,
    onDismiss: () -> Unit,
    onToggleJoin: () -> Unit,
    onPostMessage: (String) -> Unit,
) {
    var draftNote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarmOffWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pod.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ForestGreen,
                    )
                    Text(
                        text = "${pod.memberCount} members · ${pod.vibeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                if (pod.isJoined) {
                    SoftTagChip(
                        label = "Joined",
                        containerColor = LimeGreen,
                        contentColor = OnLimeGreen,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "SHARED WEEKLY GOAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ForestGreen,
                    )
                    Text(
                        text = pod.sharedWeeklyGoal,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                    )
                    LimeProgressBar(progress = pod.progressFraction, height = 7.dp)
                }
            }

            Text(
                text = "Supportive notes (demo)",
                style = MaterialTheme.typography.titleMedium,
                color = ForestGreen,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pod.messages.takeLast(4).forEach { msg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            InitialsAvatar(initials = msg.authorInitials, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = msg.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = msg.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }
            }

            if (pod.isJoined) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draftNote,
                        onValueChange = { draftNote = it },
                        placeholder = { Text("Share a quick note (demo)…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = OutlineStrong.copy(alpha = 0.65f),
                            focusedContainerColor = SurfaceCard,
                            unfocusedContainerColor = SurfaceCard,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pod_note_input"),
                    )
                    IconButton(
                        onClick = {
                            if (draftNote.isNotBlank()) {
                                onPostMessage(draftNote)
                                draftNote = ""
                            }
                        },
                        modifier = Modifier.testTag("pod_send_note_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send supportive note",
                            tint = ForestGreen,
                        )
                    }
                }
                SecondaryButton(
                    text = "Leave Pod (Switch to Solo Anytime)",
                    onClick = {
                        onToggleJoin()
                        onDismiss()
                    },
                    testTag = "pod_leave_button",
                )
            } else {
                PrimaryButton(
                    text = "Join Pod (Demo)",
                    onClick = {
                        onToggleJoin()
                        onDismiss()
                    },
                    testTag = "pod_join_button",
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
