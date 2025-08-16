package com.example.pomodorotimer.viewmodel

import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// --- Updated PomodoroUiState ---
data class PomodoroUiState(
    val timeLeftInMillis: Long = 25 * 60 * 1000,
    val timeLeftFormatted: String = "25:00",
    val isTimerRunning: Boolean = false,
    val isWorkSession: Boolean = true, // To determine default if not custom
    val workTimeMillis: Long = 25 * 60 * 1000,
    val breakTimeMillis: Long = 5 * 60 * 1000,
    val sessionTitle: String = "Pomodoro",

    // --- New fields for custom time input ---
    val customMinutesInput: String = "25", // Default to work session minutes
    val customSecondsInput: String = "00",
    val isCustomTimeDialogVisible: Boolean = false // To control dialog visibility
)

class PomodoroViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var countDownTimer: CountDownTimer? = null

    init {
        // Initialize with default state based on PomodoroUiState defaults
        _uiState.update {
            val initialTime = if (it.isWorkSession) it.workTimeMillis else it.breakTimeMillis
            it.copy(
                timeLeftInMillis = initialTime,
                timeLeftFormatted = formatTime(initialTime),
                sessionTitle = if (it.isWorkSession) "Pomodoro" else "Break",
                customMinutesInput = (initialTime / (60 * 1000)).toString(),
                customSecondsInput = ((initialTime / 1000) % 60).toString().padStart(2, '0')
            )
        }
    }

    fun onStartPauseClick() {
        if (_uiState.value.isTimerRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    // --- Renamed for clarity, or create a new one for custom time ---
    fun onOpenCustomTimeDialog() {
        pauseTimer() // Pause timer when opening dialog
        _uiState.update {
            val currentTotalSeconds = it.timeLeftInMillis / 1000
            it.copy(
                isCustomTimeDialogVisible = true,
                // Pre-fill dialog with current timer values or default work/break
                customMinutesInput = (currentTotalSeconds / 60).toString(),
                customSecondsInput = (currentTotalSeconds % 60).toString().padStart(2,'0')
            )
        }
    }

    fun onCloseCustomTimeDialog() {
        _uiState.update { it.copy(isCustomTimeDialogVisible = false) }
    }

    fun onCustomMinutesChanged(minutes: String) {
        // Allow only numbers and limit length (e.g., 2-3 digits)
        if (minutes.all { it.isDigit() } && minutes.length <= 3) {
            _uiState.update { it.copy(customMinutesInput = minutes) }
        }
    }

    fun onCustomSecondsChanged(seconds: String) {
        // Allow only numbers and limit length to 2 digits
        if (seconds.all { it.isDigit() } && seconds.length <= 2) {
            _uiState.update { it.copy(customSecondsInput = seconds) }
        }
    }

    fun onApplyCustomTime() {
        val minutes = _uiState.value.customMinutesInput.toLongOrNull() ?: 0
        var seconds = _uiState.value.customSecondsInput.toLongOrNull() ?: 0

        if (seconds >= 60) { // Basic validation
            seconds = 59 // Cap seconds
            _uiState.update { it.copy(customSecondsInput = "59") } // Reflect in UI
        }

        val newTimeInMillis = (minutes * 60 + seconds) * 1000

        if (newTimeInMillis <= 0) {
            // Handle invalid input, maybe reset to default or show error
            // For now, let's just reset to default work time
            resetToDefaultSessionTime(isWorkSession = true) // Or current session type
            _uiState.update { it.copy(isCustomTimeDialogVisible = false) }
            return
        }

        countDownTimer?.cancel()
        _uiState.update {
            it.copy(
                timeLeftInMillis = newTimeInMillis,
                timeLeftFormatted = formatTime(newTimeInMillis),
                isTimerRunning = false,
                // Consider if setting a custom time makes it a "work" or "custom" session
                // For simplicity, let's assume it becomes a generic "Timer" session
                sessionTitle = "Custom Timer",
                isWorkSession = true, // Or a new state to indicate it's custom
                isCustomTimeDialogVisible = false
            )
        }
        // Optionally, you might want to start the timer immediately after applying
        // startTimer()
    }


    // Standard reset to predefined work/break session (current behavior)
    fun onStandardResetClick() {
        resetToDefaultSessionTime(isWorkSession = _uiState.value.isWorkSession)
    }

    private fun resetToDefaultSessionTime(isWorkSession: Boolean) {
        countDownTimer?.cancel()
        val newTimeLeftInMillis = if (isWorkSession) _uiState.value.workTimeMillis else _uiState.value.breakTimeMillis
        _uiState.update {
            it.copy(
                timeLeftInMillis = newTimeLeftInMillis,
                timeLeftFormatted = formatTime(newTimeLeftInMillis),
                isTimerRunning = false,
                isWorkSession = isWorkSession,
                sessionTitle = if (isWorkSession) "Pomodoro" else "Break"
            )
        }
    }


    private fun startTimer() {
        val timeToCountDown = _uiState.value.timeLeftInMillis
        if (timeToCountDown <= 0) {
            Log.w("PomodoroViewModel", "Attempted to start timer with invalid time. Resetting to default.")
            resetToDefaultSessionTime(_uiState.value.isWorkSession)
            return
        }

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(timeToCountDown, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _uiState.update { currentState ->
                    currentState.copy(
                        timeLeftInMillis = millisUntilFinished,
                        timeLeftFormatted = formatTime(millisUntilFinished)
                    )
                }
            }

            override fun onFinish() {
                viewModelScope.launch {
                    val previousSessionWasWork = _uiState.value.isWorkSession
                    _uiState.update { currentState ->
                        currentState.copy(
                            isTimerRunning = false,
                            // isWorkSession will be flipped by resetToDefaultSessionTime
                        )
                    }
                    // Switch to the other session type (work to break, break to work)
                    resetToDefaultSessionTime(isWorkSession = !previousSessionWasWork)
                    // TODO: Signal UI for notification
                }
            }
        }.start()

        _uiState.update { currentState ->
            currentState.copy(isTimerRunning = true)
        }
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        _uiState.update { currentState ->
            currentState.copy(isTimerRunning = false)
        }
    }

    private fun formatTime(millis: Long): String {
        val minutes = (millis / 1000) / 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }
}
