package com.sisasayang.app.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Adds a responsive, playful tactile spring press scale effect (default down to 0.94f) on touch/press.
 * Respects system reduced-motion settings.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    pressedScale: Float = 0.94f,
    hasIndication: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isReducedMotion = rememberIsReducedMotion()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isReducedMotion) pressedScale else 1f,
        animationSpec = MotionTokens.tactileSpring(dampingRatio = 0.72f, stiffness = 480f),
        label = "tactileClickableScale"
    )

    val indication = if (hasIndication) LocalIndication.current else null

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = indication,
            enabled = enabled,
            onClickLabel = onClickLabel,
            onClick = onClick
        )
}

/**
 * Applies tactile spring press scale to an existing clickable element (e.g., Surface or Button)
 * using its [InteractionSource], keeping frame-rate animated reads in the drawing phase.
 */
fun Modifier.tactilePressOnly(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f,
    enabled: Boolean = true
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isReducedMotion = rememberIsReducedMotion()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isReducedMotion) pressedScale else 1f,
        animationSpec = MotionTokens.tactileSpring(dampingRatio = 0.72f, stiffness = 480f),
        label = "tactilePressOnlyScale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Staggered entrance animation that softly slides and fades in an item during its first appearance.
 * All per-frame reads occur inside [graphicsLayer] so composition is never re-triggered.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    baseDelayMs: Int = 50,
    initialOffsetY: Dp = 16.dp,
    durationMs: Int = MotionTokens.DurationEntrance
): Modifier = composed {
    val isReducedMotion = rememberIsReducedMotion()
    val density = LocalDensity.current
    val initialOffsetPx = with(density) { initialOffsetY.toPx() }

    val alphaAnim = remember { Animatable(if (isReducedMotion) 1f else 0f) }
    val translationYAnim = remember { Animatable(if (isReducedMotion) 0f else initialOffsetPx) }

    LaunchedEffect(Unit) {
        if (!isReducedMotion) {
            val delayMs = MotionTokens.staggerDelay(index, baseDelayMs)
            delay(delayMs.toLong())
            launch {
                alphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = androidx.compose.animation.core.tween(
                        durationMillis = durationMs,
                        easing = MotionTokens.DecelerateEasing
                    )
                )
            }
            launch {
                translationYAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = MotionTokens.playfulPopSpring(
                        dampingRatio = 0.78f,
                        stiffness = 380f
                    )
                )
            }
        }
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = translationYAnim.value
    }
}
