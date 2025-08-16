package com.example.pomodorotimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme // Keep this for the MaterialTheme wrapper
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.pomodorotimer.ui.PomodoroScreen // Import your Composable screen
import com.example.pomodorotimer.ui.theme.PomodoroTimerTheme // Import your app's theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PomodoroTimerTheme { // Apply your app's theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background // Use background from theme
                ) {
                    PomodoroScreen()
                }
            }
        }
    }
}