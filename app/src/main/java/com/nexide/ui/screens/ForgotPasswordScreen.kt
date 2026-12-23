package com.nexide.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import com.nexide.ui.theme.SuccessGreen
import com.nexide.utils.ValidationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { showContent = true }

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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Reset Password",
                    color = CyberCyan,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Enter your email to receive a reset link",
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
            Column(modifier = Modifier.fillMaxWidth()) {
                NexTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null; successMessage = null },
                    label = "Email",
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Email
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

                AnimatedVisibility(
                    visible = successMessage != null,
                    enter = fadeIn() + slideInVertically { -20 },
                    exit = fadeOut() + slideOutVertically { -20 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = successMessage ?: "",
                            color = SuccessGreen,
                            fontSize = 13.sp
                        )
                    }
                }

                NexButton(
                    text = "Send Reset Email",
                    onClick = {
                        val emailError = ValidationUtils.getEmailError(email)
                        if (emailError != null) { errorMessage = emailError; return@NexButton }

                        isLoading = true
                        errorMessage = null
                        CoroutineScope(Dispatchers.Main).launch {
                            delay(800)
                            isLoading = false
                            successMessage = "Reset email sent. Check your inbox."
                        }
                    },
                    loading = isLoading
                )

                TextButton(
                    onClick = { navController.navigate(NexRoutes.Login.route) },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(text = "Back to Sign In", color = CyberCyan)
                }
            }
        }
    }
}
