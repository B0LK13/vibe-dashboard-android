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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TaskAlt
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
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.presentation.components.AddObjectiveDialog
import com.vibecoding.android.presentation.components.GlassCard
import com.vibecoding.android.presentation.components.ProjectSelector
import com.vibecoding.android.presentation.components.VibeChip
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.util.rememberHaptics
import com.vibecoding.android.presentation.viewmodel.ObjectivesUiState
import com.vibecoding.android.presentation.viewmodel.ObjectivesViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjectivesScreen(
    viewModel: ObjectivesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }

    ObjectivesScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStatusSelected = viewModel::selectStatus,
        onProjectSelected = viewModel::selectProject,
        onAddClick = viewModel::showAddDialog,
        onEditClick = viewModel::showEditDialog,
        onDeleteClick = viewModel::deleteObjective,
        onUpdateStatus = viewModel::updateStatus,
        onDismissDialog = viewModel::dismissDialog,
        onSaveObjective = viewModel::saveObjective
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ObjectivesScreenContent(
    uiState: ObjectivesUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onSearchQueryChange: (String) -> Unit = {},
    onStatusSelected: (ObjectiveStatus?) -> Unit = {},
    onProjectSelected: (Long?) -> Unit = {},
    onAddClick: () -> Unit = {},
    onEditClick: (Objective) -> Unit = {},
    onDeleteClick: (Objective) -> Unit = {},
    onUpdateStatus: (Objective, ObjectiveStatus) -> Unit = { _, _ -> },
    onDismissDialog: () -> Unit = {},
    onSaveObjective: (String, String, ObjectivePriority, Long?, ObjectiveStatus) -> Unit = { _, _, _, _, _ -> }
) {
    val haptics = rememberHaptics()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Objectives",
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
                    contentDescription = "Add objective"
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
                text = "Track features and milestones for each Android project.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            ProjectSelector(
                projects = uiState.projects,
                selectedProjectId = uiState.selectedProjectId,
                onProjectSelected = onProjectSelected,
                onCreateProjectClick = onAddClick,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search objectives...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.TaskAlt,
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
                ObjectiveStatus.entries.forEach { status ->
                    VibeChip(
                        label = status.displayName,
                        selected = uiState.selectedStatus == status,
                        color = Color(status.color),
                        onClick = { onStatusSelected(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (uiState.filteredObjectives.isEmpty()) {
                EmptyObjectivesState(
                    hasFilters = uiState.searchQuery.isNotEmpty() ||
                        uiState.selectedStatus != null ||
                        uiState.selectedProjectId != null
                )
            } else {
                Text(
                    text = "${uiState.filteredObjectives.size} objective${if (uiState.filteredObjectives.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.filteredObjectives,
                        key = { it.id }
                    ) { objective ->
                        ObjectiveCard(
                            objective = objective,
                            onEditClick = {
                                haptics.lightClick()
                                onEditClick(objective)
                            },
                            onDeleteClick = {
                                haptics.heavyImpact()
                                onDeleteClick(objective)
                            },
                            onStatusClick = { status ->
                                haptics.lightClick()
                                onUpdateStatus(objective, status)
                            }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isAddEditDialogVisible) {
        AddObjectiveDialog(
            objectiveToEdit = uiState.objectiveToEdit,
            onDismiss = onDismissDialog,
            onConfirm = onSaveObjective
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectiveCard(
    objective: Objective,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onStatusClick: (ObjectiveStatus) -> Unit
) {
    GlassCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = objective.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VibeChip(
                            label = objective.priority.displayName,
                            color = Color(objective.priority.color),
                            selected = false,
                            onClick = {}
                        )
                        StatusChip(
                            status = objective.status,
                            onClick = { onStatusClick(nextStatus(objective.status)) }
                        )
                    }
                }
                Icon(
                    imageVector = if (objective.status == ObjectiveStatus.DONE) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.TaskAlt
                    },
                    contentDescription = null,
                    tint = Color(objective.status.color),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (objective.description.isNotBlank()) {
                Text(
                    text = objective.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            objective.targetDate?.let { target ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatObjectiveDate(target),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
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
                    text = formatObjectiveDate(objective.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit objective",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete objective",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    status: ObjectiveStatus,
    onClick: () -> Unit
) {
    VibeChip(
        label = status.displayName,
        color = Color(status.color),
        selected = false,
        onClick = onClick
    )
}

private fun nextStatus(current: ObjectiveStatus): ObjectiveStatus {
    return when (current) {
        ObjectiveStatus.NOT_STARTED -> ObjectiveStatus.IN_PROGRESS
        ObjectiveStatus.IN_PROGRESS -> ObjectiveStatus.DONE
        ObjectiveStatus.DONE -> ObjectiveStatus.NOT_STARTED
        ObjectiveStatus.BLOCKED -> ObjectiveStatus.IN_PROGRESS
    }
}

@Composable
private fun EmptyObjectivesState(hasFilters: Boolean) {
    GlassCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (hasFilters) "No objectives match your filters." else "No objectives yet.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasFilters) {
                    "Try clearing the search or filters."
                } else {
                    "Tap the + button to track your first Android feature or milestone."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private fun formatObjectiveDate(instant: Instant): String {
    return instant.atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}

@Preview
@Composable
private fun ObjectivesScreenPreview() {
    VibeCodingTheme {
        ObjectivesScreenContent(
            uiState = ObjectivesUiState(
                isLoading = false,
                projects = listOf(
                    Project(id = 1L, name = "Vibe Dashboard")
                ),
                objectives = listOf(
                    Objective(
                        id = 1L,
                        projectId = 1L,
                        title = "Room migration 10→11",
                        description = "Add objectives table and wire the feature end-to-end.",
                        status = ObjectiveStatus.IN_PROGRESS,
                        priority = ObjectivePriority.HIGH,
                        targetDate = Instant.now(),
                        updatedAt = Instant.EPOCH
                    ),
                    Objective(
                        id = 2L,
                        projectId = 1L,
                        title = "Dashboard objectives card",
                        description = "Show completion percentage and status counts.",
                        status = ObjectiveStatus.NOT_STARTED,
                        priority = ObjectivePriority.MEDIUM,
                        updatedAt = Instant.EPOCH
                    )
                )
            )
        )
    }
}
