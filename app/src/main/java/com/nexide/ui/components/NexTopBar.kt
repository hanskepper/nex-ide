package com.nexide.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.nexide.ui.theme.MidnightNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexTopBar(title: String) {
    TopAppBar(
        title = { Text(text = title) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightNavy)
    )
}