package com.sisasayang.app.ui.splash

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisasayang.app.R
import com.sisasayang.app.ui.animation.MotionTokens
import com.sisasayang.app.ui.animation.rememberIsReducedMotion

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Branded SisaSayang Splash Screen.
 *
 * Provides a gentle, cohesive brand welcome:
 * - Seamless Warm Cream background matching native window splash
 * - Playful sticker collage surrounding the center logo
 * - Gentle scale & fade-in entrance
 * - Official tagline: "Jangan sampai makanan terbuang sia-sia."
 * - Non-blocking: automatically transitions in ~1.1s or on direct tap
 */
@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isReducedMotion = rememberIsReducedMotion()

    // Animation progress states
    val logoAlpha = remember { Animatable(if (isReducedMotion) 1f else 0f) }
    val logoScale = remember { Animatable(if (isReducedMotion) 1f else 0.82f) }
    val stickersAlpha = remember { Animatable(if (isReducedMotion) 1f else 0f) }
    val taglineAlpha = remember { Animatable(if (isReducedMotion) 1f else 0f) }
    val taglineToY = remember { Animatable(if (isReducedMotion) 0f else 18f) }

    // Subtle breathing float for sticker decorations
    val infiniteTransition = rememberInfiniteTransition(label = "stickerFloatTransition")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stickerFloatOffset"
    )

    LaunchedEffect(Unit) {
        if (!isReducedMotion) {
            // 1. Logo entrance
            launch {
                logoAlpha.animateTo(1f, animationSpec = tween(400, easing = LinearOutSlowInEasing))
            }
            launch {
                logoScale.animateTo(1f, animationSpec = tween(500, easing = MotionTokens.EmphasizedEasing))
            }

            // 2. Stickers reveal (staggered slightly after 180ms)
            delay(180)
            launch {
                stickersAlpha.animateTo(1f, animationSpec = tween(380, easing = LinearOutSlowInEasing))
            }

            // 3. Tagline reveal (staggered after 320ms)
            delay(140)
            launch {
                taglineAlpha.animateTo(1f, animationSpec = tween(350, easing = LinearOutSlowInEasing))
            }
            launch {
                taglineToY.animateTo(0f, animationSpec = tween(350, easing = MotionTokens.EmphasizedEasing))
            }

            // Hold briefly for readable brand impression (total ~1100ms)
            delay(600)
        } else {
            delay(500)
        }

        onSplashComplete()
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Allow tap-to-skip immediately
                onSplashComplete()
            },
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Background subtle radial tint / badge circle
            Box(
                modifier = Modifier
                    .size(310.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )

            // Outer Floating Food Sticker Collage (Surrounding Logo)
            val stickerFloat = if (isReducedMotion) 0f else floatOffset

            // 1. Tomato Sticker (Top Left)
            StickerAccent(
                drawableRes = R.drawable.ic_sticker_tomato,
                modifier = Modifier
                    .offset(x = (-95).dp, y = (-105).dp + stickerFloat.dp)
                    .rotate(-12f)
                    .alpha(stickersAlpha.value),
                size = 52
            )

            // 2. Carrot Sticker (Top Right)
            StickerAccent(
                drawableRes = R.drawable.ic_sticker_carrot,
                modifier = Modifier
                    .offset(x = 98.dp, y = (-95).dp - stickerFloat.dp)
                    .rotate(16f)
                    .alpha(stickersAlpha.value),
                size = 50
            )

            // 3. Egg Sticker (Bottom Left)
            StickerAccent(
                drawableRes = R.drawable.ic_sticker_egg,
                modifier = Modifier
                    .offset(x = (-105).dp, y = 70.dp - stickerFloat.dp)
                    .rotate(8f)
                    .alpha(stickersAlpha.value),
                size = 46
            )

            // 4. Apple Illustration (Bottom Right)
            StickerAccent(
                drawableRes = R.drawable.ic_food_apple,
                modifier = Modifier
                    .offset(x = 100.dp, y = 68.dp + stickerFloat.dp)
                    .rotate(-10f)
                    .alpha(stickersAlpha.value),
                size = 48
            )

            // 5. Sparkle Sticker (Top Center)
            StickerAccent(
                drawableRes = R.drawable.ic_sticker_sparkle,
                modifier = Modifier
                    .offset(x = 0.dp, y = (-135).dp)
                    .alpha(stickersAlpha.value),
                size = 28
            )

            // Center Column: Logo + Brand Name + Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                // Brand Mark Logo
                Box(
                    modifier = Modifier
                        .size(128.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_splash_logo),
                        contentDescription = "Logo SisaSayang",
                        modifier = Modifier.size(120.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Brand Title & Washi Tape Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(taglineAlpha.value)
                        .offset(y = taglineToY.value.dp)
                ) {
                    Text(
                        text = "SisaSayang",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "JURNAL MAKANAN CERDAS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tagline
                    Text(
                        text = "“Jangan sampai makanan\nterbuang sia-sia.”",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom subtle indicator
            Text(
                text = "v1.0 • Offline-First",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp)
                    .alpha(taglineAlpha.value)
            )
        }
    }
}

@Composable
private fun StickerAccent(
    @DrawableRes drawableRes: Int,
    modifier: Modifier = Modifier,
    size: Int = 48
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            modifier = Modifier.size((size - 8).dp)
        )
    }
}
