package com.example.ui.screens.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.OnboardingDraft
import com.example.data.model.UserAccount
import com.example.ui.components.DarkBrandHeroSurface
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SoftTagChip
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@Composable
fun ProfileScreen(
    userAccount: UserAccount,
    workoutRemindersEnabled: Boolean,
    gentleCheckInsEnabled: Boolean,
    podUpdatesEnabled: Boolean,
    isSyncingProfile: Boolean,
    isSavingProfile: Boolean,
    profileError: String?,
    profileSaveSuccessMessage: String?,
    onSaveProfile: (draft: OnboardingDraft, onResult: (Boolean) -> Unit) -> Unit,
    onClearMessages: () -> Unit,
    onToggleWorkoutReminders: (Boolean) -> Unit,
    onToggleGentleCheckIns: (Boolean) -> Unit,
    onTogglePodUpdates: (Boolean) -> Unit,
    onOpenReturnPass: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val profile = userAccount.profile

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
            item(key = "profile_title") {
                Text(
                    text = "Profile & Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ForestGreen,
                )
            }

            if (profileSaveSuccessMessage != null) {
                item(key = "save_success") {
                    Surface(
                        onClick = onClearMessages,
                        shape = RoundedCornerShape(14.dp),
                        color = LimeGreenSoft,
                        border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_success_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Saved",
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = profileSaveSuccessMessage,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = ForestGreen,
                            )
                        }
                    }
                }
            }

            if (profileError != null && !showEditSheet) {
                item(key = "profile_error") {
                    Surface(
                        onClick = onClearMessages,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_error_banner"),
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
                                text = profileError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }

            item(key = "profile_card") {
                DarkBrandHeroSurface {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            InitialsAvatar(
                                initials = userAccount.initials,
                                size = 56.dp,
                                backgroundColor = LimeGreen,
                                contentColor = OnLimeGreen,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userAccount.fullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = WarmOffWhite,
                                    modifier = Modifier.testTag("profile_display_name"),
                                )
                                Text(
                                    text = userAccount.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmOffWhite.copy(alpha = 0.8f),
                                    modifier = Modifier.testTag("profile_display_email"),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                SoftTagChip(
                                    label = if (isSyncingProfile) "Syncing account…" else "Account: ${userAccount.accountStatus}",
                                    containerColor = LimeGreen,
                                    contentColor = OnLimeGreen,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            onClick = {
                                onClearMessages()
                                showEditSheet = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = WarmOffWhite.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_profile_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = LimeGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "Edit Profile",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmOffWhite,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "preferences_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Your beginner profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PreferenceRow("Age range", profile?.ageRange.orEmpty().ifEmpty { "Not set" })
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Experience", profile?.fitnessExperience.orEmpty().ifEmpty { "Not set" })
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Primary goal", profile?.primaryGoal.orEmpty().ifEmpty { "Not set" })
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Workout location", profile?.workoutLocation.orEmpty().ifEmpty { "Not set" })
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Weekly availability", profile?.formattedWeeklyAvailability ?: "Not set")
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Preferred days", profile?.formattedPreferredDays ?: "Not set")
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Environment", profile?.workoutPreference.orEmpty().ifEmpty { "Not set" })
                    }
                }
            }

            item(key = "notifications_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Notification preferences (local UI)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleSettingRow(
                            title = "Workout reminders",
                            subtitle = "Gentle heads-up on your preferred days.",
                            checked = workoutRemindersEnabled,
                            onCheckedChange = onToggleWorkoutReminders,
                            testTag = "toggle_workout_reminders",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        ToggleSettingRow(
                            title = "Supportive check-ins",
                            subtitle = "Friendly Return Pass prompts if you pause.",
                            checked = gentleCheckInsEnabled,
                            onCheckedChange = onToggleGentleCheckIns,
                            testTag = "toggle_gentle_checkins",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        ToggleSettingRow(
                            title = "Pod activity notes",
                            subtitle = "Updates from your optional beginner pod.",
                            checked = podUpdatesEnabled,
                            onCheckedChange = onTogglePodUpdates,
                            testTag = "toggle_pod_updates",
                        )
                    }
                }
            }

            item(key = "shortcuts_settings_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                ) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Rounded.RestartAlt,
                            title = "Return Pass",
                            subtitle = "Pause, adjust pace, or restart guilt-free",
                            onClick = onOpenReturnPass,
                            testTag = "profile_return_pass_row",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(horizontal = 18.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.MenuBook,
                            title = "Exercise Library",
                            subtitle = "Browse simple beginner guides",
                            onClick = onOpenExerciseLibrary,
                            testTag = "profile_library_row",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(horizontal = 18.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Info,
                            title = "About First Reps",
                            subtitle = "Mission, version, and Phase 3 scope",
                            onClick = { showAboutDialog = true },
                            testTag = "profile_about_row",
                        )
                    }
                }
            }

            item(key = "logout_section") {
                SecondaryButton(
                    text = "Log Out",
                    onClick = onLogout,
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    testTag = "profile_logout_button",
                )
                Spacer(modifier = Modifier.height(10.dp))
                DemoNoticeBanner(
                    text = "Your account, onboarding responses, and profile preferences sync privately with Cloud Firestore (users/{uid}).",
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            initialDraft = OnboardingDraft.fromAccount(userAccount),
            email = userAccount.email,
            isSaving = isSavingProfile,
            serverError = profileError,
            onDismiss = {
                onClearMessages()
                showEditSheet = false
            },
            onSave = { updatedDraft ->
                onSaveProfile(updatedDraft) { success ->
                    if (success) {
                        showEditSheet = false
                    }
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = WarmOffWhite,
            title = {
                Text("About First Reps", color = ForestGreen)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Everyone starts at rep one.",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreen,
                    )
                    Text(
                        text = "First Reps helps gym beginners build confidence through a calm six-week structure, clear guides, optional small pods, and a guilt-free Return Pass.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                    Text(
                        text = "Phase 3 · Personalised onboarding & private Firestore profiles.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Got it", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun PreferenceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = InkPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ForestGreen,
                checkedTrackColor = LimeGreen,
                uncheckedThumbColor = InkSecondary,
                uncheckedTrackColor = WarmOffWhite,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = InkSecondary,
        )
    }
}
