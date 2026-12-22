package com.nexide.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexide.ui.theme.OnSurface
import com.nexide.ui.theme.SuccessGreen

@Composable
fun SyncIndicator(
    isSyncing: Boolean,
    lastSyncText: String = ""
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(8.dp)
    ) {
        if (isSyncing) {
            CircularProgressIndicator(strokeWidth = 2.dp)
        } else {
            Text(
                text = "●",
                color = SuccessGreen,
                fontSize = 12.sp
            )
        }
        if (lastSyncText.isNotBlank()) {
            Text(
                text = lastSyncText,
                color = OnSurface.copy(alpha = 0.7f),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}