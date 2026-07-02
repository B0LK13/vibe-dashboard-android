package com.vibecoding.android.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.presentation.theme.BottomSheetShape
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddObjectiveDialog(
    objectiveToEdit: Objective? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, ObjectivePriority, Long?, ObjectiveStatus) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var title by remember(objectiveToEdit) { mutableStateOf(objectiveToEdit?.title ?: "") }
    var description by remember(objectiveToEdit) {
        mutableStateOf(objectiveToEdit?.description ?: "")
    }
    var selectedPriority by remember(objectiveToEdit) {
        mutableStateOf(objectiveToEdit?.priority ?: ObjectivePriority.MEDIUM)
    }
    var selectedStatus by remember(objectiveToEdit) {
        mutableStateOf(objectiveToEdit?.status ?: ObjectiveStatus.NOT_STARTED)
    }
    var targetDate by remember(objectiveToEdit) {
        mutableStateOf(objectiveToEdit?.targetDate)
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d, yyyy").withZone(ZoneId.systemDefault())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = BottomSheetShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (objectiveToEdit == null) "New Objective" else "Edit Objective",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.TaskAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Track Android features and milestones for your project.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = ButtonShape,
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                shape = ButtonShape,
                minLines = 3,
                maxLines = 6
            )

            Text(
                text = "Priority",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ObjectivePriority.entries.forEach { priority ->
                    VibeChip(
                        label = priority.displayName,
                        selected = selectedPriority == priority,
                        color = androidx.compose.ui.graphics.Color(priority.color),
                        onClick = { selectedPriority = priority }
                    )
                }
            }

            Text(
                text = "Status",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ObjectiveStatus.entries.forEach { status ->
                    VibeChip(
                        label = status.displayName,
                        selected = selectedStatus == status,
                        color = androidx.compose.ui.graphics.Color(status.color),
                        onClick = { selectedStatus = status }
                    )
                }
            }

            OutlinedTextField(
                value = targetDate?.let { dateFormatter.format(it) } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Target date") },
                placeholder = { Text("No target date") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .noRippleClickable { showDatePicker = true },
                shape = ButtonShape,
                singleLine = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onConfirm(
                            title,
                            description,
                            selectedPriority,
                            targetDate?.toEpochMilli(),
                            selectedStatus
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    enabled = title.isNotBlank()
                ) {
                    Text(if (objectiveToEdit == null) "Save Objective" else "Update Objective")
                }
            }
        }
    }

    if (showDatePicker) {
        ObjectiveDatePicker(
            initialDate = targetDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { instant ->
                targetDate = instant
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObjectiveDatePicker(
    initialDate: Instant?,
    onDismiss: () -> Unit,
    onDateSelected: (Instant?) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= System.currentTimeMillis() - 86_400_000
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    onDateSelected(millis?.let { Instant.ofEpochMilli(it) })
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AddObjectiveDialogPreview() {
    VibeCodingTheme {
        AddObjectiveDialog(
            onDismiss = {},
            onConfirm = { _, _, _, _, _ -> }
        )
    }
}
