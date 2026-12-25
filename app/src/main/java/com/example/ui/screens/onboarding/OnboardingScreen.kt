package com.example.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.model.OnboardingData
import com.example.data.sample.SampleData
import com.example.ui.components.LimeAccentButton
import com.example.ui.components.LimeProgressBar
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SelectionOptionCard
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onboarding: OnboardingData,
    userName: String,
    onSelectExperience: (String) -> Unit,
    onSelectGoal: (String) -> Unit,
    onSelectAvailability: (String) -> Unit,
    onSelectGymAccess: (String) -> Unit,
    onToggleDay: (String) -> Unit,
    onStepChange: (Int) -> Unit,
    onComplete: () -> Unit,
    onExitToWelcome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalSteps = 5
    val step = onboarding.currentStep

    BackHandler {
        if (step > 0) onStepChange(step - 1) else onExitToWelcome()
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
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top bar + animated step progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (step > 0) onStepChange(step - 1) else onExitToWelcome() },
                    modifier = Modifier.testTag("onboarding_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Previous step",
                        tint = ForestGreen,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val label = if (step < totalSteps) "Step ${step + 1} of $totalSteps" else "All set!"
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreen,
                    )
                    LimeProgressBar(
                        progress = if (step < totalSteps) (step + 1).toFloat() / totalSteps.toFloat() else 1f,
                        height = 6.dp,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding_step",
                ) { current ->
                    when (current) {
                        0 -> OnboardingStepContent(
                            title = "How familiar are you with the gym?",
                            subtitle = "There's no wrong answer — this simply keeps the tone right for you.",
                        ) {
                            SampleData.experienceOptions.forEach { (title, desc) ->
                                SelectionOptionCard(
                                    title = title,
                                    subtitle = desc,
                                    selected = onboarding.experienceLevel == title,
                                    onClick = { onSelectExperience(title) },
                                    testTag = "exp_option_${title.lowercase().replace(" ", "_")}",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        1 -> OnboardingStepContent(
                            title = "What matters most right now?",
                            subtitle = "Pick a focus that feels encouraging, not overwhelming.",
                        ) {
                            SampleData.goalOptions.forEach { (title, desc) ->
                                SelectionOptionCard(
                                    title = title,
                                    subtitle = desc,
                                    selected = onboarding.primaryGoal == title,
                                    onClick = { onSelectGoal(title) },
                                    testTag = "goal_option_${title.lowercase().replace(" ", "_")}",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        2 -> OnboardingStepContent(
                            title = "How many days feel realistic?",
                            subtitle = "Two calm days a week is more than enough to build a lasting habit.",
                        ) {
                            SampleData.availabilityOptions.forEach { (title, desc) ->
                                SelectionOptionCard(
                                    title = title,
                                    subtitle = desc,
                                    selected = onboarding.weeklyAvailability == title,
                                    onClick = { onSelectAvailability(title) },
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        3 -> OnboardingStepContent(
                            title = "Where will you start?",
                            subtitle = "You can switch anytime — solo or with a small pod.",
                        ) {
                            SampleData.gymAccessOptions.forEach { (title, desc) ->
                                SelectionOptionCard(
                                    title = title,
                                    subtitle = desc,
                                    selected = onboarding.gymAccess == title,
                                    onClick = { onSelectGymAccess(title) },
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        4 -> OnboardingStepContent(
                            title = "Which days usually feel lighter?",
                            subtitle = "Select at least one day. Missing a planned day never resets your progress.",
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SampleData.weekDays.forEach { day ->
                                    val selected = onboarding.preferredDays.contains(day)
                                    Surface(
                                        onClick = { onToggleDay(day) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) ForestGreen else SurfaceCard,
                                        border = BorderStroke(1.dp, if (selected) ForestGreen else OutlineSubtle),
                                        modifier = Modifier.testTag("day_chip_$day"),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 20.dp, vertical = 14.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = day,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (selected) LimeGreen else InkPrimary,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ForestGreenContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Selected: ${onboarding.preferredDays.joinToString(", ")}. You can shift these whenever exams or busy weeks come up using your Return Pass.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        }

                        else -> {
                            // Final friendly confirmation summary
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(LimeGreen),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Setup ready",
                                        tint = OnLimeGreen,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = "You're ready, ${userName.substringBefore(" ")}!",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = ForestGreen,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Here's your starter rhythm for this Phase 1 walkthrough. Everything stays flexible.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceCard,
                                    border = BorderStroke(1.dp, OutlineSubtle),
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        SummaryRow("Experience", onboarding.experienceLevel)
                                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                                        SummaryRow("Primary Goal", onboarding.primaryGoal)
                                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                                        SummaryRow("Weekly Pace", onboarding.weeklyAvailability)
                                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                                        SummaryRow("Setup", onboarding.gymAccess)
                                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                                        SummaryRow("Preferred Days", onboarding.preferredDays.joinToString(", "))
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = LimeGreenSoft,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "Demo note: Your preferences stay in memory for this session.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom action bar
            Surface(
                color = WarmOffWhite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    if (step < totalSteps) {
                        PrimaryButton(
                            text = if (step == totalSteps - 1) "Review My Starter Plan" else "Continue",
                            onClick = { onStepChange(step + 1) },
                            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "onboarding_continue_button",
                        )
                    } else {
                        LimeAccentButton(
                            text = "Go to My Dashboard",
                            onClick = onComplete,
                            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "onboarding_finish_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepContent(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = ForestGreen,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
        )
        Spacer(modifier = Modifier.height(22.dp))
        content()
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ForestGreen,
        )
    }
}
