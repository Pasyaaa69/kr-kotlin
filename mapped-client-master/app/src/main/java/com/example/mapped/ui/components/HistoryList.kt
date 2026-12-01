package com.example.mapped.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HistoryList(
    history: List<String>,
    onItemClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("История поиска", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onClearHistory) { Text("Очистить историю") }
        }
        LazyColumn {
            items(history) { query ->
                Text(
                    text = query,
                    modifier = Modifier.fillMaxWidth().clickable { onItemClick(query) }.padding(16.dp)
                )
                Divider()
            }
        }
    }
}