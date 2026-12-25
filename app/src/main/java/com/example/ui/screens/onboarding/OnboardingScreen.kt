package com.example.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingOptions
import com.example.data.model.OnboardingValidation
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
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    draft: OnboardingDraft,
    isSaving: Boolean,
    errorMessage: String?,
    onDraftChange: (OnboardingDraft) -> Unit,
    onSubmit: (OnboardingDraft) -> Unit,
    onClearError: () -> Unit,
    onSignOutRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalSteps = OnboardingDraft.TOTAL_STEPS
    val step = draft.currentStep.coerceIn(0, OnboardingDraft.LAST_STEP_INDEX)
    var localValidationError by remember(step) { mutableStateOf<String?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            localValidationError = null
        }
    }

    fun goBack() {
        if (isSaving) return
        onClearError()
        localValidationError = null
        if (step > 0) {
            onDraftChange(draft.copy(currentStep = step - 1))
        } else {
            showExitDialog = true
        }
    }

    fun goContinue() {
        if (isSaving) return
        val error = OnboardingValidation.validateStep(step, draft)
        if (error != null) {
            localValidationError = error
            return
        }
        onClearError()
        localValidationError = null
        if (step < OnboardingDraft.LAST_STEP_INDEX) {
            onDraftChange(draft.copy(currentStep = step + 1))
        } else {
            onSubmit(draft)
        }
    }

    BackHandler { goBack() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
        ) {
            // Header with Back button + Progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = ::goBack,
                    enabled = !isSaving,
                    modifier = Modifier.testTag("onboarding_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (step > 0) "Previous step" else "Account options",
                        tint = ForestGreen,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val label = if (step < OnboardingDraft.LAST_STEP_INDEX) {
                        "Step ${step + 1} of $totalSteps"
                    } else {
                        "Step $totalSteps of $totalSteps · Review"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreen,
                        modifier = Modifier.testTag("onboarding_step_label"),
                    )
                    LimeProgressBar(
                        progress = (step + 1).toFloat() / totalSteps.toFloat(),
                        height = 6.dp,
                    )
                }
            }

            // Step content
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
                        0 -> StepBasicInfo(
                            draft = draft,
                            onNameChange = { name ->
                                localValidationError = null
                                onDraftChange(draft.copy(fullName = name.take(OnboardingOptions.MAX_FULL_NAME_LENGTH)))
                            },
                            onAgeRangeSelected = { age ->
                                localValidationError = null
                                onDraftChange(draft.copy(ageRange = age))
                            },
                        )

                        1 -> OnboardingStepContent(
                            title = "How would you describe your fitness experience?",
                            subtitle = "There's no wrong answer — this helps us keep everything approachable.",
                        ) {
                            OnboardingOptions.fitnessExperienceOptions.forEachIndexed { index, option ->
                                SelectionOptionCard(
                                    title = option.value,
                                    subtitle = option.subtitle,
                                    selected = draft.fitnessExperience == option.value,
                                    onClick = {
                                        localValidationError = null
                                        onDraftChange(draft.copy(fitnessExperience = option.value))
                                    },
                                    testTag = "exp_option_$index",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        2 -> OnboardingStepContent(
                            title = "What is your main fitness goal?",
                            subtitle = "Choose one primary focus. You can change this anytime from your profile.",
                        ) {
                            OnboardingOptions.primaryGoalOptions.forEachIndexed { index, option ->
                                SelectionOptionCard(
                                    title = option.value,
                                    subtitle = option.subtitle,
                                    selected = draft.primaryGoal == option.value,
                                    onClick = {
                                        localValidationError = null
                                        onDraftChange(draft.copy(primaryGoal = option.value))
                                    },
                                    testTag = "goal_option_$index",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        3 -> OnboardingStepContent(
                            title = "Where do you plan to work out?",
                            subtitle = "This helps tailor future beginner guides to your space.",
                        ) {
                            OnboardingOptions.workoutLocationOptions.forEachIndexed { index, option ->
                                SelectionOptionCard(
                                    title = option.value,
                                    subtitle = option.subtitle,
                                    selected = draft.workoutLocation == option.value,
                                    onClick = {
                                        localValidationError = null
                                        onDraftChange(draft.copy(workoutLocation = option.value))
                                    },
                                    testTag = "location_option_$index",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        4 -> OnboardingStepContent(
                            title = "How many days can you realistically work out each week?",
                            subtitle = "Our six-week beginner plan is built around two calm gym sessions per week — picking more availability won't increase intensity.",
                        ) {
                            OnboardingOptions.weeklyAvailabilityOptions.forEach { (days, desc) ->
                                SelectionOptionCard(
                                    title = OnboardingOptions.formatAvailabilityLabel(days),
                                    subtitle = desc,
                                    selected = draft.weeklyAvailability == days,
                                    onClick = {
                                        localValidationError = null
                                        onDraftChange(draft.copy(weeklyAvailability = days))
                                    },
                                    testTag = "availability_option_$days",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        5 -> StepPreferredDays(
                            draft = draft,
                            onToggleDay = { day ->
                                localValidationError = null
                                val updated = if (day in draft.preferredWorkoutDays) {
                                    draft.preferredWorkoutDays - day
                                } else {
                                    draft.preferredWorkoutDays + day
                                }
                                onDraftChange(draft.copy(preferredWorkoutDays = updated))
                            },
                        )

                        6 -> OnboardingStepContent(
                            title = "What kind of workout environment do you prefer?",
                            subtitle = "Solo users are always fully supported. Choosing others will never automatically add you to a pod.",
                        ) {
                            OnboardingOptions.workoutPreferenceOptions.forEachIndexed { index, option ->
                                SelectionOptionCard(
                                    title = option.value,
                                    subtitle = option.subtitle,
                                    selected = draft.workoutPreference == option.value,
                                    onClick = {
                                        localValidationError = null
                                        onDraftChange(draft.copy(workoutPreference = option.value))
                                    },
                                    testTag = "preference_option_$index",
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        else -> StepConfirmation(
                            draft = draft,
                            onEditStep = { targetStep ->
                                if (!isSaving) {
                                    onClearError()
                                    localValidationError = null
                                    onDraftChange(draft.copy(currentStep = targetStep))
                                }
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Bottom action bar
            val activeError = errorMessage ?: localValidationError
            Surface(
                color = WarmOffWhite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (activeError != null) {
                        OnboardingErrorBanner(
                            message = activeError,
                            testTag = "onboarding_error_banner",
                        )
                    }
                    if (step < OnboardingDraft.LAST_STEP_INDEX) {
                        PrimaryButton(
                            text = if (step == OnboardingDraft.LAST_STEP_INDEX - 1) "Review My Plan" else "Continue",
                            onClick = ::goContinue,
                            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "onboarding_continue_button",
                        )
                    } else {
                        if (isSaving) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LimeGreen.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_saving_indicator"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = OnLimeGreen,
                                        strokeWidth = 2.5.dp,
                                    )
                                    Spacer(modifier = Modifier.size(10.dp))
                                    Text(
                                        text = "Saving your beginner plan…",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnLimeGreen,
                                    )
                                }
                            }
                        } else {
                            LimeAccentButton(
                                text = "Create My Beginner Plan",
                                onClick = ::goContinue,
                                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                testTag = "onboarding_finish_button",
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = WarmOffWhite,
            title = { Text("Pause setup?", color = ForestGreen) },
            text = {
                Text(
                    text = "You'll pick up right here the next time you sign in. Would you like to sign out of this account?",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onSignOutRequested()
                    },
                    modifier = Modifier.testTag("onboarding_signout_confirm"),
                ) {
                    Text("Sign out", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Keep going", color = InkSecondary)
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepBasicInfo(
    draft: OnboardingDraft,
    onNameChange: (String) -> Unit,
    onAgeRangeSelected: (String) -> Unit,
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = OutlineStrong.copy(alpha = 0.7f),
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard,
        focusedLabelColor = ForestGreen,
        cursorColor = ForestGreen,
    )

    OnboardingStepContent(
        title = "Let's start with the basics",
        subtitle = "Just your name and age range — no date of birth or extra details needed.",
    ) {
        Text(
            text = "Full name",
            style = MaterialTheme.typography.labelLarge,
            color = ForestGreen,
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = draft.fullName,
            onValueChange = onNameChange,
            placeholder = { Text("Enter your name") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input"),
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Age range",
            style = MaterialTheme.typography.labelLarge,
            color = ForestGreen,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OnboardingOptions.ageRanges.forEach { range ->
                val selected = draft.ageRange == range
                Surface(
                    onClick = { onAgeRangeSelected(range) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) ForestGreen else SurfaceCard,
                    border = BorderStroke(1.dp, if (selected) ForestGreen else OutlineSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("age_option_$range"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = range,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) LimeGreen else InkPrimary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepPreferredDays(
    draft: OnboardingDraft,
    onToggleDay: (String) -> Unit,
) {
    val mismatchNotice = OnboardingValidation.preferredDaysMismatchNotice(
        days = draft.preferredWorkoutDays,
        weeklyAvailability = draft.weeklyAvailability,
    )
    val sortedSelected = OnboardingOptions.sortDaysChronologically(draft.preferredWorkoutDays)

    OnboardingStepContent(
        title = "Which days usually feel lighter?",
        subtitle = "Select at least 2 preferred workout days. Missing a planned day never resets your progress.",
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OnboardingOptions.weekDays.forEach { day ->
                val selected = day in draft.preferredWorkoutDays
                Surface(
                    onClick = { onToggleDay(day) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) ForestGreen else SurfaceCard,
                    border = BorderStroke(1.dp, if (selected) ForestGreen else OutlineSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("day_chip_$day"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = LimeGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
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
                text = if (sortedSelected.isEmpty()) {
                    "No days selected yet — pick at least 2 days that usually work for you."
                } else {
                    "Selected (${sortedSelected.size}): ${sortedSelected.joinToString(", ")}."
                },
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen,
                modifier = Modifier.padding(14.dp),
            )
        }
        if (mismatchNotice != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LimeGreenSoft,
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("day_mismatch_notice"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = mismatchNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepConfirmation(
    draft: OnboardingDraft,
    onEditStep: (Int) -> Unit,
) {
    val firstName = draft.fullName.trim().substringBefore(" ").ifEmpty { "Friend" }
    val availabilityText = draft.weeklyAvailability?.let { "$it days per week" } ?: "Not set"
    val daysText = OnboardingOptions.sortDaysChronologically(draft.preferredWorkoutDays)
        .joinToString(", ")
        .ifEmpty { "Not set" }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(LimeGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Ready to create plan",
                tint = OnLimeGreen,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "You're ready, $firstName!",
            style = MaterialTheme.typography.headlineLarge,
            color = ForestGreen,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Review your details below. Tap any row to make a quick change before saving.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, OutlineSubtle),
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                SummaryEditRow("Full name", draft.fullName.trim()) { onEditStep(0) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Age range", draft.ageRange) { onEditStep(0) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Experience", draft.fitnessExperience) { onEditStep(1) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Primary goal", draft.primaryGoal) { onEditStep(2) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Workout location", draft.workoutLocation) { onEditStep(3) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Weekly availability", availabilityText) { onEditStep(4) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Preferred days", daysText) { onEditStep(5) }
                HorizontalDivider(color = OutlineSubtle)
                SummaryEditRow("Environment", draft.workoutPreference) { onEditStep(6) }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = LimeGreenSoft,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Your preferences will be saved securely to your private account. You can update them anytime from Profile.",
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen,
                modifier = Modifier.padding(12.dp),
            )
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
private fun SummaryEditRow(
    label: String,
    value: String,
    onEdit: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value.ifEmpty { "Not set" },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ForestGreen,
            )
        }
        Text(
            text = "Edit",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ForestGreen,
        )
    }
}

@Composable
private fun OnboardingErrorBanner(
    message: String,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}
