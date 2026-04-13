package com.example.dailyplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DailyPlannerColors = lightColorScheme()

@Composable
fun DailyPlannerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DailyPlannerColors,
        content = content,
    )
}
