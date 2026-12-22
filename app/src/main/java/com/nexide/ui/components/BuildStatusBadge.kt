package com.nexide.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexide.ui.theme.CyberCyan
import com.nexide.ui.theme.ErrorRed
import com.nexide.ui.theme.OnSurface
import com.nexide.ui.theme.SuccessGreen
import com.nexide.ui.theme.WarningAmber

@Composable
fun BuildStatusBadge(status: String) {
    val color = when (status.uppercase()) {
        "COMPLETED" -> SuccessGreen
        "FAILED" -> ErrorRed
        "CANCELLED" -> WarningAmber
        "BUILDING" -> CyberCyan
        "QUEUED", "PREPARING", "VERIFYING" -> WarningAmber
        else -> Color.Gray
    }
    Text(
        text = status,
        color = OnSurface,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(color = color.copy(alpha = 0.3f), shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}