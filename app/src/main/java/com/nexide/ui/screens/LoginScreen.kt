package com.nexide.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nexide.ui.components.NexButton
import com.nexide.ui.components.NexTextField

@Composable
fun LoginScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        NexTextField(label = "Email")
        NexTextField(label = "Password")
        NexButton(text = "Login", onClick = {})
    }
}