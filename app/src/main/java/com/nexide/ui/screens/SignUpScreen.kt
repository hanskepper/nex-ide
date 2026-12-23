package com.nexide.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.nexide.navigation.NexRoutes
import com.nexide.ui.components.NexButton
import com.nexide.ui.components.NexTextField
import com.nexide.ui.theme.CyberCyan
import com.nexide.ui.theme.ErrorRed
import com.nexide.ui.theme.MidnightNavy
import com.nexide.ui.theme.OnSurface
import com.nexide.utils.ValidationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showContent by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) { showContent = true }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            for (i in 0..3) {
                shakeOffset.animateTo(-10f, tween(40))
                shakeOffset.animateTo(10f, tween(40))
            }
            shakeOffset.animateTo(0f, tween(40))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -100 }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { translationX = shakeOffset.value }
            ) {
                Text(
                    text = "Create Account",
                    color = CyberCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Join NEX IDE today",
                    color = OnSurface.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 40.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(tween(600, delayMillis = 200)) + slideInVertically(tween(600, delayMillis = 200)) { 100 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shakeOffset.value }
            ) {
                NexTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = "Email",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(12.dp))

                NexTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = "Password (8+ chars)",
                    modifier = Modifier.fillMaxWidth(),
                    isPassword = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                NexTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMessage = null },
                    label = "Confirm Password",
                    modifier = Modifier.fillMaxWidth(),
                    isPassword = true
                )
                Spacer(modifier = Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn() + slideInVertically { -20 },
                    exit = fadeOut() + slideOutVertically { -20 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = ErrorRed,
                            fontSize = 13.sp
                        )
                    }
                }

                NexButton(
                    text = "Create Account",
                    onClick = {
                        val emailError = ValidationUtils.getEmailError(email)
                        if (emailError != null) { errorMessage = emailError; return@NexButton }
                        val passwordError = ValidationUtils.getPasswordError(password)
                        if (passwordError != null) { errorMessage = passwordError; return@NexButton }
                        if (password != confirmPassword) {
                            errorMessage = "Passwords do not match"
                            return@NexButton
                        }

                        isLoading = true
                        errorMessage = null
                        CoroutineScope(Dispatchers.Main).launch {
                            delay(800)
                            isLoading = false
                            navController.navigate(NexRoutes.Dashboard.route) {
                                popUpTo(NexRoutes.Login.route) { inclusive = true }
                            }
                        }
                    },
                    loading = isLoading
                )

                TextButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = "Already have an account? ",
                        color = OnSurface.copy(alpha = 0.7f)
                    )
                    Text(text = "Sign In", color = CyberCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
