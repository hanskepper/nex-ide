package com.nexide.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.nexide.R
import com.nexide.navigation.NexRoutes
import com.nexide.ui.theme.CyberCyan
import com.nexide.ui.theme.ElectricBlue
import com.nexide.ui.theme.MidnightNavy
import com.nexide.ui.theme.OnSurface
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.8f) }
    val slideY = remember { Animatable(40f) }

    LaunchedEffect(Unit) {
        // Animation d'entrée : fade in + scale up + slide up
        alpha.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        slideY.animateTo(0f, tween(1000, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        delay(1800)
        navController.navigate(NexRoutes.Login.route) {
            popUpTo(NexRoutes.Splash.route) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        // Image de fond avec effet de scale
        Image(
            painter = painterResource(id = R.drawable.splash_bg),
            contentDescription = "NEX IDE",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
        )

        // Overlay gradient pour la lisibilité
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MidnightNavy.copy(alpha = 0.7f),
                            MidnightNavy
                        )
                    )
                )
        )

        // Contenu texte animé
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp, start = 24.dp, end = 24.dp)
                .graphicsLayer {
                    this.alpha = alpha.value
                    translationY = slideY.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "NEX IDE",
                color = CyberCyan,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Android-first, cloud-native IDE",
                color = OnSurface.copy(alpha = 0.8f),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Barre de progression élégante en bas
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .graphicsLayer { alpha = alpha.value }
        ) {
            androidx.compose.material3.LinearProgressIndicator(
                color = ElectricBlue,
                trackColor = ElectricBlue.copy(alpha = 0.2f),
                modifier = Modifier.padding(horizontal = 64.dp)
            )
        }
    }
}
