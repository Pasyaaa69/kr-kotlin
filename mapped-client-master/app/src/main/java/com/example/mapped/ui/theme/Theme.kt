package com.example.mapped.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

val LocalDarkTheme = compositionLocalOf { mutableStateOf(false) }

@Composable
fun MappedTheme(content: @Composable () -> Unit) {
    val darkTheme = LocalDarkTheme.current.value
    val colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = colorScheme, typography = Typography(), content = content)
}