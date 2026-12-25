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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.DarkBrandHeroSurface
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SoftTagChip
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@Composable
fun ProfileScreen(
    user: UserProfile,
    accountStatus: String,
    isSyncingProfile: Boolean,
    profileError: String?,
    onEditProfile: (name: String, experience: String, goal: String, availability: String) -> Unit,
    onToggleWorkoutReminders: (Boolean) -> Unit,
    onToggleGentleCheckIns: (Boolean) -> Unit,
    onTogglePodUpdates: (Boolean) -> Unit,
    onOpenReturnPass: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenOnboardingReview: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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

            item(key = "profile_card") {
                DarkBrandHeroSurface {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            InitialsAvatar(
                                initials = user.initials,
                                size = 56.dp,
                                backgroundColor = LimeGreen,
                                contentColor = OnLimeGreen,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = WarmOffWhite,
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmOffWhite.copy(alpha = 0.78f),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                SoftTagChip(
                                    label = if (isSyncingProfile) "Syncing account…" else "Account: $accountStatus",
                                    containerColor = LimeGreen,
                                    contentColor = OnLimeGreen,
                                )
                                if (profileError != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = profileError,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LimeGreen,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            onClick = { showEditDialog = true },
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
                            text = "Workout preferences",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PreferenceRow("Experience", user.experienceLevel)
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Primary Goal", user.primaryGoal)
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Weekly Pace", user.weeklyAvailability)
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 10.dp))
                        PreferenceRow("Preferred Days", user.preferredDays.joinToString(", "))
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
                            text = "Notification preferences (UI demo)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ToggleSettingRow(
                            title = "Workout reminders",
                            subtitle = "Gentle heads-up on your preferred days.",
                            checked = user.workoutRemindersEnabled,
                            onCheckedChange = onToggleWorkoutReminders,
                            testTag = "toggle_workout_reminders",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        ToggleSettingRow(
                            title = "Supportive check-ins",
                            subtitle = "Friendly Return Pass prompts if you pause.",
                            checked = user.gentleCheckInsEnabled,
                            onCheckedChange = onToggleGentleCheckIns,
                            testTag = "toggle_gentle_checkins",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        ToggleSettingRow(
                            title = "Pod activity notes",
                            subtitle = "Updates from your optional beginner pod.",
                            checked = user.podUpdatesEnabled,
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
                            icon = Icons.Rounded.Edit,
                            title = "Revisit Onboarding",
                            subtitle = "Step through your starter setup again",
                            onClick = onOpenOnboardingReview,
                            testTag = "profile_onboarding_row",
                        )
                        HorizontalDivider(color = OutlineSubtle, modifier = Modifier.padding(horizontal = 18.dp))
                        SettingsActionRow(
                            icon = Icons.Rounded.Info,
                            title = "About First Reps",
                            subtitle = "Mission, version, and Phase 1 scope",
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
                    text = "Account name & email sync with Cloud Firestore (users/{uid}). Workout preferences stay local until Phase 3.",
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(user.name) }
        var expInput by remember { mutableStateOf(user.experienceLevel) }
        var goalInput by remember { mutableStateOf(user.primaryGoal) }
        var availInput by remember { mutableStateOf(user.weeklyAvailability) }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = OutlineStrong.copy(alpha = 0.7f),
            focusedContainerColor = SurfaceCard,
            unfocusedContainerColor = SurfaceCard,
        )

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = WarmOffWhite,
            title = {
                Text(
                    text = "Edit profile (demo)",
                    color = ForestGreen,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.testTag("edit_profile_name_input"),
                    )
                    OutlinedTextField(
                        value = expInput,
                        onValueChange = { expInput = it },
                        label = { Text("Experience") },
                        singleLine = true,
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        label = { Text("Primary goal") },
                        singleLine = true,
                        colors = fieldColors,
                    )
                    OutlinedTextField(
                        value = availInput,
                        onValueChange = { availInput = it },
                        label = { Text("Weekly pace") },
                        singleLine = true,
                        colors = fieldColors,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditProfile(nameInput, expInput, goalInput, availInput)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_button"),
                ) {
                    Text("Save", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = InkSecondary)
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
                        text = "Phase 1 Foundation · Local demo data only.",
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
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = InkPrimary,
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
