package com.example.dailyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.example.dailyplanner.ui.DailyPlannerApp
import com.example.dailyplanner.ui.theme.DailyPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as DailyPlannerApplication

        setContent {
            DailyPlannerTheme {
                Surface {
                    DailyPlannerApp(repository = app.container.taskRepository)
                }
            }
        }
    }
}
