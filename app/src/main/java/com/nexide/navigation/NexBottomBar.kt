package com.nexide.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun NexBottomBar() {
    BottomAppBar {
        Text(text = "Dashboard | Projects | Build | Settings")
    }
}