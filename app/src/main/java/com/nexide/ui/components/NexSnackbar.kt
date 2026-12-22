package com.nexide.ui.components

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import com.nexide.ui.theme.OnSurface
import com.nexide.ui.theme.SurfaceDark

@Composable
fun NexSnackbar(hostState: SnackbarHostState) {
    SnackbarHost(hostState = hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = SurfaceDark,
            contentColor = OnSurface
        )
    }
}