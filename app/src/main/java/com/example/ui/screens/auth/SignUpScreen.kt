package com.example.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.FirstRepsBrandMark
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite
import com.example.viewmodel.state.AuthActionState

@Composable
fun SignUpScreen(
    actionState: AuthActionState,
    onBack: () -> Unit,
    onSignUpWithGoogle: (nameHint: String?) -> Unit,
    onNavigateToLogin: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ForestGreen,
        unfocusedBorderColor = OutlineStrong.copy(alpha = 0.7f),
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard,
        focusedLabelColor = ForestGreen,
        cursorColor = ForestGreen,
    )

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
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
        ) {
            TopBackHeader(title = "", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                FirstRepsBrandMark(darkText = true)
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Start your first six weeks",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ForestGreen,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Create your First Reps account securely using Google Sign-In. We save only your basic account details in Phase 2.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError != null) nameError = null
                        if (actionState.errorMessage != null) onClearError()
                    },
                    label = { Text("Preferred display name (optional)") },
                    placeholder = { Text("e.g. Tushar Jadhav") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } }
                        ?: { Text("Defaults to your Google account name if left blank.") },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_name_input"),
                )

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedVisibility(visible = actionState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRedBg,
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .testTag("signup_error_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Error",
                                tint = ErrorRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = actionState.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val trimmed = name.trim()
                        if (trimmed.isNotEmpty() && trimmed.length < 2) {
                            nameError = "Please enter at least 2 characters or leave blank."
                            return@Button
                        }
                        if (trimmed.length > 80) {
                            nameError = "Display name must be 80 characters or fewer."
                            return@Button
                        }
                        onSignUpWithGoogle(trimmed.takeIf { it.isNotEmpty() })
                    },
                    enabled = !actionState.isSigningIn,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeGreen,
                        contentColor = OnLimeGreen,
                        disabledContainerColor = LimeGreen.copy(alpha = 0.6f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("signup_google_button"),
                ) {
                    if (actionState.isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = OnLimeGreen,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Continue with Google",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                DemoNoticeBanner(
                    text = "Authentication uses Firebase Auth with Google Sign-In (provisioned natively). Email/Password Auth requires manual setup in the Firebase Console.",
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("signup_to_login_button"),
                ) {
                    Text(
                        text = "Already have an account? Log In",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreen,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
