package com.example.mapped.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable

@Composable
fun ThemeSwitch(isDark: Boolean, onToggle: (Boolean) -> Unit) {
    IconButton(onClick = { onToggle(!isDark) }) {
        Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Тема")
    }
}