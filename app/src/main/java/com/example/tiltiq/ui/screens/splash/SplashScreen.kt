package com.example.tiltiq.ui.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiltiq.ui.theme.OnPrimaryContainer
import com.example.tiltiq.ui.theme.Primary
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.TertiaryFixed
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Branded splash shown after the system cold-start splash (see Theme.TiltIQ.Splash) hands off
 * to Compose, matching mockups/splash_screen. Dwells for [SPLASH_DURATION_MS] then calls
 * [onFinished]; there's no real sensor calibration happening here (that occurs per-round), the
 * "Calibrating sensors..." line is purely the mockup's brand moment.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val progressFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "progress"
    )
    val taglineAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(PrimaryContainer, Primary))),
        contentAlignment = Alignment.Center
    ) {
        PlusPatternOverlay()
        AmbientParticles()

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(OnPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ScreenRotation,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                "TiltIQ",
                style = MaterialTheme.typography.displayMedium.copy(
                    shadow = Shadow(Color.Black.copy(alpha = 0.3f), blurRadius = 16f)
                ),
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                "HEADS UP. TILT ON.",
                style = MaterialTheme.typography.labelLarge,
                color = OnPrimaryContainer.copy(alpha = 0.8f),
                letterSpacing = 3.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(192.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = (progressFraction * (192 - 56)).dp)
                        .width(56.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50))
                        .background(TertiaryFixed)
                )
            }
            Text(
                "Calibrating sensors…",
                style = MaterialTheme.typography.labelLarge,
                color = OnPrimaryContainer.copy(alpha = taglineAlpha * 0.6f),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun PlusPatternOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val spacing = 30.dp.toPx()
        val armLength = 4.dp.toPx()
        var y = 0f
        while (y < size.height) {
            val fadeAlpha = (1f - y / size.height).coerceIn(0f, 1f) * 0.18f
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = Color.White.copy(alpha = fadeAlpha),
                    start = Offset(x - armLength, y),
                    end = Offset(x + armLength, y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = fadeAlpha),
                    start = Offset(x, y - armLength),
                    end = Offset(x, y + armLength),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                x += spacing
            }
            y += spacing
        }
    }
}

@Composable
private fun AmbientParticles() {
    val particles = remember {
        List(24) {
            Offset(Random.nextFloat(), Random.nextFloat()) to Random.nextInt(2, 5).toFloat()
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { (fraction, radiusDp) ->
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = radiusDp.dp.toPx(),
                center = Offset(fraction.x * size.width, fraction.y * size.height)
            )
        }
    }
}

private const val SPLASH_DURATION_MS = 1400L
