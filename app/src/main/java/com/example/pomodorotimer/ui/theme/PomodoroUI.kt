package com.example.pomodorotimer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pomodorotimer.viewmodel.PomodoroViewModel
import com.example.pomodorotimer.viewmodel.PomodoroUiState
import com.example.pomodorotimer.ui.theme.PomodoroTimerTheme

@Composable
fun PomodoroScreen(
    modifier: Modifier = Modifier,
    viewModel: PomodoroViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        PomodoroContent(
            uiState = uiState,
            onStartPauseClick = { viewModel.onStartPauseClick() },
            onOpenCustomTimeDialog = { viewModel.onOpenCustomTimeDialog() }, // Changed from onResetClick
            onStandardResetClick = { viewModel.onStandardResetClick() } // New handler for old reset behavior
        )

        // Show dialog if visible
        if (uiState.isCustomTimeDialogVisible) {
            CustomTimeDialog(
                uiState = uiState,
                onDismiss = { viewModel.onCloseCustomTimeDialog() },
                onMinutesChanged = { viewModel.onCustomMinutesChanged(it) },
                onSecondsChanged = { viewModel.onCustomSecondsChanged(it) },
                onApplyCustomTime = { viewModel.onApplyCustomTime() }
            )
        }
    }
}

@Composable
fun PomodoroContent(
    uiState: PomodoroUiState,
    onStartPauseClick: () -> Unit,
    onOpenCustomTimeDialog: () -> Unit,
    onStandardResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround // Adjust as needed
    ) {
        Text(
            text = uiState.sessionTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = uiState.timeLeftFormatted,
            fontSize = 72.sp, // Consider using MaterialTheme.typography.displayLarge
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onStartPauseClick) {
                Text(if (uiState.isTimerRunning) "Pause" else "Start")
            }
            // This button now opens the dialog
            Button(
                onClick = onOpenCustomTimeDialog,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Set Time") // Changed text
            }
        }
        // Optional: Keep the old reset behavior with a different button
        // Button(onClick = onStandardResetClick) {
        //     Text("Reset Session")
        // }
    }
}

@Composable
fun CustomTimeDialog(
    uiState: PomodoroUiState,
    onDismiss: () -> Unit,
    onMinutesChanged: (String) -> Unit,
    onSecondsChanged: (String) -> Unit,
    onApplyCustomTime: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Set Custom Time", style = MaterialTheme.typography.titleLarge)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = uiState.customMinutesInput,
                        onValueChange = onMinutesChanged,
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Text(" : ", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(
                        value = uiState.customSecondsInput,
                        onValueChange = onSecondsChanged,
                        label = { Text("Sec") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onApplyCustomTime()
                        // onDismiss() // ViewModel now handles closing the dialog
                    }) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PomodoroScreenPreview() {
    PomodoroTimerTheme {
        PomodoroContent(
            uiState = PomodoroUiState(
                timeLeftFormatted = "10:00",
                sessionTitle = "Break",
                customMinutesInput = "10",
                customSecondsInput = "00"
            ),
            onStartPauseClick = {},
            onOpenCustomTimeDialog = {},
            onStandardResetClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CustomTimeDialogPreview() {
    PomodoroTimerTheme {
        CustomTimeDialog(
            uiState = PomodoroUiState(customMinutesInput = "05", customSecondsInput = "30"),
            onDismiss = { },
            onMinutesChanged = {},
            onSecondsChanged = {},
            onApplyCustomTime = {}
        )
    }
}
