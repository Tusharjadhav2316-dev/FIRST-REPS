package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.model.OnboardingDraft
import com.example.data.model.OnboardingOptions
import com.example.data.model.OnboardingValidation
import com.example.ui.components.PrimaryButton
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileSheet(
    initialDraft: OnboardingDraft,
    email: String,
    isSaving: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (OnboardingDraft) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(initialDraft) { mutableStateOf(initialDraft) }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = OutlineStrong.copy(alpha = 0.7f),
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard,
        focusedLabelColor = ForestGreen,
        cursorColor = ForestGreen,
    )

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = WarmOffWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Edit Profile & Preferences",
                    style = MaterialTheme.typography.titleLarge,
                    color = ForestGreen,
                )
                IconButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.testTag("edit_profile_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close editor",
                        tint = ForestGreen,
                    )
                }
            }

            // Full name
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Full name", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                OutlinedTextField(
                    value = draft.fullName,
                    onValueChange = {
                        localError = null
                        draft = draft.copy(fullName = it.take(OnboardingOptions.MAX_FULL_NAME_LENGTH))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input"),
                )
                Text(
                    text = "Account email: $email (read-only)",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }

            // Age range
            OptionChipSection(
                title = "Age range",
                options = OnboardingOptions.ageRanges,
                selectedValue = draft.ageRange,
                onSelect = {
                    localError = null
                    draft = draft.copy(ageRange = it)
                },
                testTagPrefix = "edit_age_",
            )

            // Experience
            OptionChipSection(
                title = "Fitness experience",
                options = OnboardingOptions.fitnessExperienceOptions.map { it.value },
                selectedValue = draft.fitnessExperience,
                onSelect = {
                    localError = null
                    draft = draft.copy(fitnessExperience = it)
                },
                testTagPrefix = "edit_exp_",
            )

            // Primary Goal
            OptionChipSection(
                title = "Primary goal",
                options = OnboardingOptions.primaryGoalOptions.map { it.value },
                selectedValue = draft.primaryGoal,
                onSelect = {
                    localError = null
                    draft = draft.copy(primaryGoal = it)
                },
                testTagPrefix = "edit_goal_",
            )

            // Workout location
            OptionChipSection(
                title = "Workout location",
                options = OnboardingOptions.workoutLocationOptions.map { it.value },
                selectedValue = draft.workoutLocation,
                onSelect = {
                    localError = null
                    draft = draft.copy(workoutLocation = it)
                },
                testTagPrefix = "edit_location_",
            )

            // Weekly availability
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Weekly availability", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingOptions.weeklyAvailabilityOptions.forEach { (days, _) ->
                        val selected = draft.weeklyAvailability == days
                        SelectablePill(
                            label = OnboardingOptions.formatAvailabilityLabel(days),
                            selected = selected,
                            onClick = {
                                localError = null
                                draft = draft.copy(weeklyAvailability = days)
                            },
                            testTag = "edit_availability_$days",
                        )
                    }
                }
            }

            // Preferred workout days
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preferred workout days (at least 2)", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnboardingOptions.weekDays.forEach { day ->
                        val selected = day in draft.preferredWorkoutDays
                        SelectablePill(
                            label = day,
                            selected = selected,
                            onClick = {
                                localError = null
                                val updated = if (selected) {
                                    draft.preferredWorkoutDays - day
                                } else {
                                    draft.preferredWorkoutDays + day
                                }
                                draft = draft.copy(preferredWorkoutDays = updated)
                            },
                            testTag = "edit_day_$day",
                            showCheck = true,
                        )
                    }
                }
                val mismatch = OnboardingValidation.preferredDaysMismatchNotice(
                    draft.preferredWorkoutDays,
                    draft.weeklyAvailability,
                )
                if (mismatch != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LimeGreenSoft,
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = mismatch,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen,
                            )
                        }
                    }
                }
            }

            // Workout preference
            OptionChipSection(
                title = "Workout environment",
                options = OnboardingOptions.workoutPreferenceOptions.map { it.value },
                selectedValue = draft.workoutPreference,
                onSelect = {
                    localError = null
                    draft = draft.copy(workoutPreference = it)
                },
                testTagPrefix = "edit_pref_",
            )

            val displayedError = localError ?: serverError
            if (displayedError != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_error_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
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
                            text = displayedError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }

            if (isSaving) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ForestGreen.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = LimeGreen,
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = "Saving changes…",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmOffWhite,
                        )
                    }
                }
            } else {
                PrimaryButton(
                    text = "Save Changes",
                    onClick = {
                        val validationError = OnboardingValidation.validateForSubmission(draft)
                        if (validationError != null) {
                            localError = validationError
                        } else {
                            localError = null
                            onSave(draft)
                        }
                    },
                    testTag = "save_profile_button",
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionChipSection(
    title: String,
    options: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit,
    testTagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEachIndexed { index, option ->
                SelectablePill(
                    label = option,
                    selected = selectedValue == option,
                    onClick = { onSelect(option) },
                    testTag = "$testTagPrefix$index",
                )
            }
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    showCheck: Boolean = false,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ForestGreen else SurfaceCard,
        border = BorderStroke(1.dp, if (selected) ForestGreen else OutlineSubtle),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (showCheck && selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = LimeGreen,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (selected) LimeGreen else InkPrimary,
                )
            }
        }
    }
}
