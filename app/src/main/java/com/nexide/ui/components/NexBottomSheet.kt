package com.nexide.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexBottomSheet(content: @Composable () -> Unit) {
    ModalBottomSheet(onDismissRequest = { }, content = { content() })
}