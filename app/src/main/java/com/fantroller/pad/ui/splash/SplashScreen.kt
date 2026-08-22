package com.fantroller.pad.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantroller.pad.R
import com.fantroller.pad.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Animated Splash Screen.
 *
 * Displays the dark monochrome gamepad icon initially, which smoothly fills/transitions
 * into full vibrant colors strictly inside the logo shape as loading completes.
 */
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animate color fill progress from 0% to 100% over 2.0 seconds
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
        )
        delay(250)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E14)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Icon Container (Stationary Black Base with Stationary Color Overlay clipped from bottom to top)
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // 1. Base Layer: Black Monochrome Gamepad Icon
                Image(
                    painter = painterResource(id = R.drawable.ic_app_icon_black),
                    contentDescription = "Fantroller Icon Black",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                // 2. Overlay Layer: Stationary Full Color Gamepad Icon clipped strictly inside bounds
                Image(
                    painter = painterResource(id = R.drawable.ic_app_icon_color),
                    contentDescription = "Fantroller Icon Color",
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            val clipTop = size.height * (1f - progress.value)
                            clipRect(
                                left = 0f,
                                top = clipTop,
                                right = size.width,
                                bottom = size.height
                            ) {
                                this@drawWithContent.drawContent()
                            }
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Title & Subtitle
            Text(
                text = "FANTROLLER",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Bluetooth HID Gamepad Emulation",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}
