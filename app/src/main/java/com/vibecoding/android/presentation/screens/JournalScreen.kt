package com.vibecoding.android.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.presentation.components.AddPromptDialog
import com.vibecoding.android.presentation.components.GlassCard
import com.vibecoding.android.presentation.components.VibeChip
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.util.rememberHaptics
import com.vibecoding.android.domain.usecase.PromptRecommendations
import com.vibecoding.android.presentation.viewmodel.JournalUiState
import com.vibecoding.android.presentation.viewmodel.JournalViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: JournalViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }

    JournalScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleFavorites = viewModel::toggleFavoritesFilter,
        onStrategySelected = viewModel::selectStrategy,
        onAddClick = viewModel::showAddDialog,
        onEditClick = viewModel::showEditDialog,
        onDeleteClick = viewModel::deletePrompt,
        onFavoriteToggle = viewModel::toggleFavorite,
        onRatePrompt = viewModel::ratePrompt,
        onCopyPrompt = viewModel::copyPrompt,
        onDismissDialog = viewModel::dismissDialog,
        onSavePrompt = viewModel::savePrompt
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun JournalScreenContent(
    uiState: JournalUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onSearchQueryChange: (String) -> Unit = {},
    onToggleFavorites: () -> Unit = {},
    onStrategySelected: (PromptStrategy?) -> Unit = {},
    onAddClick: () -> Unit = {},
    onEditClick: (AiPrompt) -> Unit = {},
    onDeleteClick: (AiPrompt) -> Unit = {},
    onFavoriteToggle: (AiPrompt) -> Unit = {},
    onRatePrompt: (AiPrompt, Int) -> Unit = { _, _ -> },
    onCopyPrompt: (AiPrompt) -> Unit = {},
    onDismissDialog: () -> Unit = {},
    onSavePrompt: (String, String, PromptStrategy, List<String>, Boolean, Int) -> Unit = { _, _, _, _, _, _ -> }
) {
    val haptics = rememberHaptics()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Prompt Journal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptics.lightClick()
                    onAddClick()
                },
                shape = ButtonShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add prompt"
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .padding(bottom = 80.dp)
        ) {
            Text(
                text = "Log and revisit your best prompts.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search prompts, tags...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = uiState.searchQuery.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                shape = ButtonShape,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions.Default
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VibeChip(
                    label = "Favorites",
                    selected = uiState.showFavoritesOnly,
                    onClick = onToggleFavorites
                )
                PromptStrategy.entries.forEach { strategy ->
                    VibeChip(
                        label = strategy.displayName,
                        selected = uiState.selectedStrategy == strategy,
                        onClick = { onStrategySelected(strategy) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.recommendations.recommendedForYou.isNotEmpty()) {
                RecommendationsSection(
                    recommendations = uiState.recommendations,
                    onPromptClick = onEditClick
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (uiState.filteredPrompts.isEmpty()) {
                EmptyJournalState(
                    hasFilters = uiState.searchQuery.isNotEmpty() ||
                        uiState.showFavoritesOnly ||
                        uiState.selectedStrategy != null
                )
            } else {
                Text(
                    text = "${uiState.filteredPrompts.size} prompt${if (uiState.filteredPrompts.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.filteredPrompts,
                        key = { it.id }
                    ) { prompt ->
                        PromptCard(
                            prompt = prompt,
                            onEditClick = {
                                haptics.lightClick()
                                onEditClick(prompt)
                            },
                            onDeleteClick = {
                                haptics.heavyImpact()
                                onDeleteClick(prompt)
                            },
                            onFavoriteToggle = {
                                haptics.lightClick()
                                onFavoriteToggle(prompt)
                            },
                            onRatePrompt = { rating ->
                                haptics.lightClick()
                                onRatePrompt(prompt, rating)
                            },
                            onCopyPrompt = {
                                haptics.lightClick()
                                onCopyPrompt(prompt)
                            }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isAddEditDialogVisible) {
        AddPromptDialog(
            promptToEdit = uiState.promptToEdit,
            onDismiss = onDismissDialog,
            onConfirm = onSavePrompt
        )
    }
}

@Composable
private fun StarRating(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        (1..5).forEach { starIndex ->
            IconButton(
                onClick = { onRatingChange(if (rating == starIndex) 0 else starIndex) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (starIndex <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Rate $starIndex",
                    tint = if (starIndex <= rating) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PromptCard(
    prompt: AiPrompt,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onRatePrompt: (Int) -> Unit = {},
    onCopyPrompt: () -> Unit = {}
) {
    GlassCard(glowColor = if (prompt.isFavorite) MaterialTheme.colorScheme.primary else null) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prompt.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = prompt.strategy.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                IconButton(onClick = onFavoriteToggle) {
                    Icon(
                        imageVector = if (prompt.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = if (prompt.isFavorite) "Unfavorite" else "Favorite",
                        tint = if (prompt.isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = prompt.promptText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )

            StarRating(
                rating = prompt.rating,
                onRatingChange = onRatePrompt,
                modifier = Modifier.padding(top = 10.dp)
            )

            if (prompt.tags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    prompt.tags.forEach { tag ->
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatPromptDate(prompt.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row {
                    IconButton(onClick = onCopyPrompt) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Copy and reuse prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete prompt",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationsSection(
    recommendations: com.vibecoding.android.domain.usecase.PromptRecommendations,
    onPromptClick: (AiPrompt) -> Unit
) {
    GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
        Column {
            Text(
                text = "Recommended for You",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            recommendations.topStrategy?.let { strategy ->
                Text(
                    text = "Your top strategy: ${strategy.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            recommendations.recommendedForYou.take(3).forEach { prompt ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prompt.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StarRating(
                            rating = prompt.rating,
                            onRatingChange = {}
                        )
                    }
                    IconButton(onClick = { onPromptClick(prompt) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Open recommended prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyJournalState(hasFilters: Boolean) {
    GlassCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (hasFilters) "No prompts match your filters." else "No prompts yet.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasFilters) {
                    "Try clearing the search or filters."
                } else {
                    "Tap the + button to save your first AI prompt."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private fun formatPromptDate(instant: Instant): String {
    return instant.atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}

@Preview
@Composable
private fun JournalScreenPreview() {
    VibeCodingTheme {
        JournalScreenContent(
            uiState = JournalUiState(
                isLoading = false,
                prompts = listOf(
                    AiPrompt(
                        id = 1L,
                        title = "Compose lazy list optimization",
                        promptText = "Refactor this LazyColumn to use rememberLazyListState and reduce recompositions.",
                        strategy = PromptStrategy.REFACTORING,
                        tags = listOf("compose", "performance"),
                        isFavorite = true,
                        rating = 5,
                        usesCount = 3
                    ),
                    AiPrompt(
                        id = 2L,
                        title = "Debug ANR in foreground service",
                        promptText = "Analyze this foreground service code for ANR causes and suggest fixes.",
                        strategy = PromptStrategy.DEBUG,
                        tags = listOf("service", "anr"),
                        rating = 4
                    )
                ),
                recommendations = PromptRecommendations(
                    topRated = emptyList(),
                    mostUsed = emptyList(),
                    recommendedForYou = listOf(
                        AiPrompt(
                            id = 1L,
                            title = "Compose lazy list optimization",
                            promptText = "...",
                            strategy = PromptStrategy.REFACTORING,
                            rating = 5,
                            usesCount = 3
                        )
                    ),
                    topStrategy = PromptStrategy.REFACTORING
                )
            )
        )
    }
}
