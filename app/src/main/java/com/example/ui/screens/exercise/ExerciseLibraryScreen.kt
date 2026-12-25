package com.example.ui.screens.exercise

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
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
import com.example.data.model.ExerciseLibraryItem
import com.example.data.sample.SampleData
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.ExerciseCard
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SoftTagChip
import com.example.ui.components.TopBackHeader
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.LimeGreenSoft
import com.example.ui.theme.OnLimeGreen
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.WarmOffWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    searchQuery: String,
    selectedCategory: String,
    exercises: List<ExerciseLibraryItem>,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedExercise by remember { mutableStateOf<ExerciseLibraryItem?>(null) }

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
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            TopBackHeader(
                title = "Exercise Library",
                subtitle = "Simple, approachable starter guides",
                onBack = onBack,
            )

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search exercise, muscle, or machine…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = ForestGreen,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = OutlineStrong.copy(alpha = 0.65f),
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    cursorColor = ForestGreen,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("exercise_search_input"),
            )

            // Category Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SampleData.exerciseCategories) { category ->
                    val selected = category == selectedCategory
                    Surface(
                        onClick = { onCategorySelected(category) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) ForestGreen else SurfaceCard,
                        border = BorderStroke(1.dp, if (selected) ForestGreen else OutlineSubtle),
                        modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) LimeGreen else InkPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "library_demo_notice") {
                    DemoNoticeBanner(
                        text = "Curated demonstration library. Content will be reviewed by a qualified professional before publication.",
                    )
                }

                if (exercises.isEmpty()) {
                    item(key = "empty_search") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, OutlineSubtle),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SearchOff,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(34.dp),
                                )
                                Text(
                                    text = "No matching exercises",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                )
                                Text(
                                    text = "Try a simpler keyword or switch back to the All category.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = exercises,
                        key = { it.id },
                    ) { item ->
                        ExerciseCard(
                            item = item,
                            onClick = { selectedExercise = item },
                        )
                    }
                }
                item(key = "end_pad") { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }

    // Exercise Detail Sheet
    val detail = selectedExercise
    if (detail != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedExercise = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WarmOffWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SoftTagChip(
                        label = detail.category,
                        containerColor = LimeGreenSoft,
                        contentColor = OnLimeGreen,
                    )
                    SoftTagChip(
                        label = detail.difficulty,
                        containerColor = SurfaceCard,
                        contentColor = ForestGreen,
                    )
                }
                Text(
                    text = detail.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestGreen,
                )
                Text(
                    text = "${detail.targetMuscle} · Equipment: ${detail.equipment}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkSecondary,
                )
                Text(
                    text = detail.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Beginner-friendly cues (demo)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                )
                detail.beginnerTips.forEach { tip ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = "Close Guide",
                    onClick = { selectedExercise = null },
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
