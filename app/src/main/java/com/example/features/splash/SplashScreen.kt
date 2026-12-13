package com.example.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ui.GeliYorLogo
import com.example.core.ui.MysticalBackground
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldLight
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftPink
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.84f) }
    val sloganAlpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "splash_glow")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_scale",
    )

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        sloganAlpha.animateTo(1f, animationSpec = tween(650))
        delay(950)
        onFinished()
    }

    MysticalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(210.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(haloScale)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Gold.copy(alpha = 0.32f),
                                RoyalPurple.copy(alpha = 0.28f),
                                Color.Transparent,
                            )
                        )
                    )
                    drawCircle(
                        color = Gold.copy(alpha = 0.35f),
                        radius = size.minDimension * 0.42f,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }

                GeliYorLogo(
                    size = 128.dp,
                    modifier = Modifier
                        .alpha(logoAlpha.value)
                        .scale(logoScale.value),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "گلیور | GeliYor",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = GoldLight,
                modifier = Modifier.alpha(logoAlpha.value),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.brand_slogan),
                style = MaterialTheme.typography.titleLarge,
                color = SoftPink,
                modifier = Modifier.alpha(sloganAlpha.value),
            )
        }
    }
}
