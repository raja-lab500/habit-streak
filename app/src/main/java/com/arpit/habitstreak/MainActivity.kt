package com.arpit.habitstreak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arpit.habitstreak.ui.AppRoot
import com.arpit.habitstreak.ui.HabitStreakTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitStreakTheme {
                AppRoot()
            }
        }
    }
}
