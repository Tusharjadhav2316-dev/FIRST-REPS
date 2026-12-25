package com.example.ui.screens.welcome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.FirstRepsBrandMark
import com.example.ui.components.LimeAccentButton
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_welcome_hero)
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
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FirstRepsBrandMark(darkText = true)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = LimeGreenSoft,
                ) {
                    Text(
                        text = "6-Week Starter",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Hero Editorial Illustration
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, OutlineSubtle),
            ) {
                AsyncImage(
                    model = R.drawable.img_welcome_hero,
                    contentDescription = "Two friendly college beginners walking into a bright, welcoming gym studio",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(26.dp)),
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Everyone starts\nat rep one.",
                style = MaterialTheme.typography.displayMedium,
                color = ForestGreen,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "A calm, beginner-first guide for your first six weeks in the gym. Simple workout steps, optional small peer pods, and a guilt-free way back when life gets busy.",
                style = MaterialTheme.typography.bodyLarge,
                color = InkSecondary,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                WelcomeHighlightPill(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "2 days / week",
                    modifier = Modifier.weight(1f),
                )
                WelcomeHighlightPill(
                    icon = Icons.Rounded.Groups,
                    label = "Small pods",
                    modifier = Modifier.weight(1f),
                )
                WelcomeHighlightPill(
                    icon = Icons.Rounded.RestartAlt,
                    label = "Return Pass",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            LimeAccentButton(
                text = "Get Started",
                onClick = onGetStarted,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                testTag = "get_started_button",
            )

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("welcome_login_button"),
            ) {
                Text(
                    text = "Already have an account? Log In",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ForestGreen,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Secured with Firebase Auth & Cloud Firestore.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary.copy(alpha = 0.78f),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WelcomeHighlightPill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ForestGreenContainer,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ForestGreen,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ForestGreen,
                maxLines = 1,
            )
        }
    }
}
