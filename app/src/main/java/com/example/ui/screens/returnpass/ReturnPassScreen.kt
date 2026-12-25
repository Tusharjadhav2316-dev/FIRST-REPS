package com.example.ui.screens.returnpass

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ReturnPassOptionType
import com.example.ui.components.DemoNoticeBanner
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
import com.example.ui.theme.WarmOffWhite

@Composable
fun ReturnPassScreen(
    activeOption: ReturnPassOptionType?,
    onSelectOption: (ReturnPassOptionType) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_return_pass)
    } else {
        null
    }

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
                title = "Return Pass",
                subtitle = "Restart gently, never from zero",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "return_hero") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, OutlineSubtle),
                    ) {
                        Column {
                            AsyncImage(
                                model = R.drawable.img_return_pass,
                                contentDescription = "Calm sunlit footpath symbolizing a guilt-free return to exercise",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                            )
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Missed a few days? That’s okay. You can start again.",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ForestGreen,
                                )
                                Text(
                                    text = "Your progress doesn’t disappear because life gets busy. Exams, travel, and tired weeks are part of real life — pick whichever option helps you come back comfortably.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }

                item(key = "selected_feedback") {
                    AnimatedVisibility(visible = activeOption != null) {
                        if (activeOption != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("return_pass_confirmation"),
                                shape = RoundedCornerShape(18.dp),
                                color = LimeGreenSoft,
                                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected option",
                                        tint = ForestGreen,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = activeOption.statusLabel,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ForestGreen,
                                        )
                                        Text(
                                            text = activeOption.supportiveOutcome,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "options_heading") {
                    Text(
                        text = "Choose what fits this week",
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestGreen,
                    )
                }

                items(
                    items = ReturnPassOptionType.entries,
                    key = { it.id },
                ) { option ->
                    val isSelected = activeOption == option
                    Surface(
                        onClick = { onSelectOption(option) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) ForestGreen else SurfaceCard,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ForestGreen else OutlineSubtle,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("return_option_${option.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) LimeGreen else ForestGreenContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = returnPassIcon(option),
                                    contentDescription = null,
                                    tint = if (isSelected) OnLimeGreen else ForestGreen,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) WarmOffWhite else InkPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) WarmOffWhite.copy(alpha = 0.82f) else InkSecondary,
                                )
                            }
                        }
                    }
                }

                item(key = "return_demo_note") {
                    DemoNoticeBanner(
                        text = "Phase 1 demonstration state. Choosing an option updates your in-memory status without resetting any completed workouts.",
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

private fun returnPassIcon(option: ReturnPassOptionType): ImageVector = when (option) {
    ReturnPassOptionType.PLANNED_PAUSE -> Icons.Rounded.PauseCircleOutline
    ReturnPassOptionType.LIGHTER_WORKOUT -> Icons.Rounded.SelfImprovement
    ReturnPassOptionType.SHORTER_SESSION -> Icons.Rounded.Timer
    ReturnPassOptionType.ADJUST_SCHEDULE -> Icons.Rounded.CalendarMonth
    ReturnPassOptionType.RESTART_AFTER_BREAK -> Icons.Rounded.RestartAlt
}
