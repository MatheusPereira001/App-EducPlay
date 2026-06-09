package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EduPlayColorScheme = lightColorScheme(
    primary = Color(0xFF7000FF),
    secondary = Color(0xFF7000FF),
    tertiary = Color(0xFF7000FF)
)

@Composable
fun EduPlayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EduPlayColorScheme,
        content = content
    )
}