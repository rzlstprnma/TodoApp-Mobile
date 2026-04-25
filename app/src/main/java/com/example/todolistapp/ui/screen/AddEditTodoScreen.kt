package com.example.todolistapp.ui.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import android.util.Log
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import com.example.todolistapp.data.Todo
import com.example.todolistapp.utils.PermissionHelper
import com.example.todolistapp.viewmodel.TodoViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTodoScreen(
    viewModel: TodoViewModel,
    todo: Todo? = null,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(todo?.title ?: "") }
    var description by remember { mutableStateOf(todo?.description ?: "") }
    var selectedAlarmTime by remember { mutableLongStateOf(todo?.alarmTime ?: 0L) }
    var shouldShowDatePicker by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val hasNotificationPermission = PermissionHelper.hasNotificationPermission(context)

    val requestAlarmPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d("AddEditTodoScreen", "Alarm permission request result: $isGranted")
        if (isGranted) {
            shouldShowDatePicker = true
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Permission denied - alarms will be inexact",
                    duration = SnackbarDuration.Long
                )
            }
            shouldShowDatePicker = true
        }
    }

    fun openDateTimePicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!PermissionHelper.hasScheduleExactAlarmPermission(context)) {
                Log.d("AddEditTodoScreen", "Requesting SCHEDULE_EXACT_ALARM permission")
                requestAlarmPermissionLauncher.launch(Manifest.permission.SCHEDULE_EXACT_ALARM)
                return
            }
        }
        shouldShowDatePicker = true
    }

    LaunchedEffect(shouldShowDatePicker) {
        if (shouldShowDatePicker) {
            val calendar = Calendar.getInstance()
            if (selectedAlarmTime > 0) {
                calendar.timeInMillis = selectedAlarmTime
            }

            val datePickerDialog = DatePickerDialog(
                context,
                { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                    val timePickerDialog = TimePickerDialog(
                        context,
                        { _: TimePicker, hourOfDay: Int, minute: Int ->
                            calendar.set(year, month, dayOfMonth, hourOfDay, minute, 0)
                            selectedAlarmTime = calendar.timeInMillis
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    )
                    timePickerDialog.show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
            shouldShowDatePicker = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (todo != null) "Edit Todo" else "Add Todo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                maxLines = 5
            )

            if (!hasNotificationPermission) {
                Text(
                    text = "Notification permission required for alarms",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    )
                    .clickable(enabled = hasNotificationPermission) { openDateTimePicker() }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedAlarmTime > 0) {
                        formatAlarmTime(selectedAlarmTime)
                    } else {
                        "Set alarm (optional)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hasNotificationPermission) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        Log.d("AddEditTodoScreen", "Save button clicked: title=$title, selectedAlarmTime=$selectedAlarmTime, currentTime=${System.currentTimeMillis()}")
                        when {
                            title.isBlank() -> {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Title cannot be empty",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                            selectedAlarmTime > 0 && selectedAlarmTime <= System.currentTimeMillis() -> {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Alarm time must be in the future",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                            else -> {
                                Log.d("AddEditTodoScreen", "Saving todo with alarm time: ${if (selectedAlarmTime > 0) selectedAlarmTime else "null"}")
                                if (todo != null) {
                                    viewModel.updateTodo(
                                        todo.copy(
                                            title = title,
                                            description = description,
                                            alarmTime = if (selectedAlarmTime > 0) selectedAlarmTime else null
                                        )
                                    )
                                } else {
                                    viewModel.addTodo(
                                        title = title,
                                        description = description,
                                        alarmTime = if (selectedAlarmTime > 0) selectedAlarmTime else null
                                    )
                                }
                                onBack()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

private fun formatAlarmTime(alarmTime: Long): String {
    val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return formatter.format(Date(alarmTime))
}
