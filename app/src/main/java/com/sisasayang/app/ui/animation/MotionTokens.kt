package com.sisasayang.app.ui.animation

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Centralized motion specifications for SisaSayang.
 *
 * Durations:
 * - Micro-interactions (taps, chip selects, ripples): 120-180 ms
 * - Content transitions (cards, dialogs, expanding toggles): 200-280 ms
 * - Screen transitions (route changes, splash exit): 280-350 ms
 */
object MotionTokens {
    // Standard durations in milliseconds (tuned for perceptible, smooth motion)
    const val DurationFast = 180
    const val DurationInteraction = 260
    const val DurationMedium = 300
    const val DurationContent = 320
    const val DurationEntrance = 380
    const val DurationScreen = 320
    const val DurationSplash = 1100

    // Standard easings
    val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val StandardEasing = FastOutSlowInEasing
    val DecelerateEasing = LinearOutSlowInEasing
    val AccelerateEasing = FastOutLinearInEasing

    // Stagger delay calculator for natural sequential reveals
    fun staggerDelay(index: Int, baseDelayMs: Int = 60, maxDelayMs: Int = 360): Int {
        return (index * baseDelayMs).coerceAtMost(maxDelayMs)
    }

    // Tactile bouncy spring for playful sticker aesthetics
    fun <T> tactileSpring(
        dampingRatio: Float = Spring.DampingRatioMediumBouncy,
        stiffness: Float = Spring.StiffnessMediumLow
    ) = spring<T>(
        dampingRatio = dampingRatio,
        stiffness = stiffness
    )

    // Extra playful spring for sticker popped entrances
    fun <T> playfulPopSpring(
        dampingRatio: Float = 0.68f,
        stiffness: Float = 420f
    ) = spring<T>(
        dampingRatio = dampingRatio,
        stiffness = stiffness
    )

    // Gentle spring for card and panel movements
    fun <T> gentleSpring(
        dampingRatio: Float = Spring.DampingRatioNoBouncy,
        stiffness: Float = Spring.StiffnessMedium
    ) = spring<T>(
        dampingRatio = dampingRatio,
        stiffness = stiffness
    )

    // Standard tweens
    fun <T> fastTween() = tween<T>(durationMillis = DurationFast, easing = StandardEasing)
    fun <T> interactionTween() = tween<T>(durationMillis = DurationInteraction, easing = EmphasizedEasing)
    fun <T> mediumTween() = tween<T>(durationMillis = DurationMedium, easing = EmphasizedEasing)
    fun <T> contentTween() = tween<T>(durationMillis = DurationContent, easing = EmphasizedEasing)
    fun <T> entranceTween(delayMillis: Int = 0) = tween<T>(
        durationMillis = DurationEntrance,
        delayMillis = delayMillis,
        easing = DecelerateEasing
    )
    fun <T> screenTween() = tween<T>(durationMillis = DurationScreen, easing = EmphasizedEasing)

    /**
     * Subtle upward slide and fade entrance for new items / cards.
     * Uses a restrained 10-14dp vertical offset rather than jarring full-screen slides.
     */
    fun subtleSlideInVertically(
        offsetY: Int = 24,
        durationMillis: Int = DurationMedium
    ): EnterTransition = fadeIn(
        animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing)
    ) + slideInVertically(
        animationSpec = tween(durationMillis, easing = EmphasizedEasing),
        initialOffsetY = { offsetY }
    )

    /**
     * Subtle downward slide and fade exit.
     */
    fun subtleSlideOutVertically(
        offsetY: Int = 16,
        durationMillis: Int = DurationFast
    ): ExitTransition = fadeOut(
        animationSpec = tween(durationMillis, easing = FastOutLinearInEasing)
    ) + slideOutVertically(
        animationSpec = tween(durationMillis, easing = FastOutLinearInEasing),
        targetOffsetY = { offsetY }
    )

    /**
     * Check whether system reduced motion or 0-scale animation is enabled.
     */
    fun isReducedMotionEnabled(context: Context): Boolean {
        return try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
            scale <= 0.05f
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Convenient Composable helper to query reduced motion state.
 */
@Composable
fun rememberIsReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { MotionTokens.isReducedMotionEnabled(context) }
}
