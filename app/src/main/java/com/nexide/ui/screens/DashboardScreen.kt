package com.nexide.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nexide.ui.components.ProjectCard

@Composable
fun DashboardScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        ProjectCard(name = "Weather App")
        ProjectCard(name = "Pay Gateway")
    }
}