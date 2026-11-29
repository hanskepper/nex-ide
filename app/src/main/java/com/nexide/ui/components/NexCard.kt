package com.nexide.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NexCard(content: @Composable () -> Unit) {
    Card(modifier = Modifier.padding(8.dp)) {
        content()
    }
}