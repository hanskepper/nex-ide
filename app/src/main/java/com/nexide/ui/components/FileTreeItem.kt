package com.nexide.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexide.data.model.NexFile
import com.nexide.ui.theme.CyberCyan
import com.nexide.ui.theme.OnSurface

@Composable
fun FileTreeItem(
    file: NexFile,
    depth: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = (depth * 12 + 12).dp, top = 6.dp, bottom = 6.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (file.isDirectory) "📁" else "📄",
            fontSize = 14.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = file.filePath.substringAfterLast('/'),
            color = if (file.isDirectory) CyberCyan else OnSurface,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (file.isDirectory) FontWeight.Bold else FontWeight.Normal
        )
    }
}