package com.balaadithya123.app1.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.balaadithya123.app1.ui.theme.BuilderTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/*
 * Every animation in the app goes through these helpers. All of them stop when
 * the phone has "Remove animations" turned on (BuilderTheme.reducedMotion).
 */

/** Springy squeeze while a control is held down. Interruptible by design. */
@Composable
fun Modifier.pressScale(
    source: MutableInteractionSource,
    scale: Float = BuilderTheme.motion.pressScale
): Modifier {
    val pressed by source.collectIsPressedAsState()
    val reduced = BuilderTheme.reducedMotion
    val value by animateFloatAsState(
        targetValue = if (pressed && !reduced) scale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "press"
    )
    return graphicsLayer {
        scaleX = value
        scaleY = value
    }
}

/** Fade and rise once, staggered by [index]. Does not replay on scroll or back. */
@Composable
fun Modifier.entrance(index: Int, staggerMs: Int = BuilderTheme.motion.entranceStaggerMs): Modifier {
    val motion = BuilderTheme.motion
    val reduced = BuilderTheme.reducedMotion
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (reduced || played) 1f else 0f) }
    val rise = with(LocalDensity.current) { motion.entranceTranslateY.toPx() }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index.toLong() * staggerMs)
            progress.animateTo(1f, tween(motion.entranceDurationMs, easing = motion.easing))
        }
        played = true
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * rise
    }
}

/** Small bouncy pop for icon tiles, staggered by [index]. */
@Composable
fun Modifier.popIn(index: Int, staggerMs: Int = 45): Modifier {
    val reduced = BuilderTheme.reducedMotion
    var played by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (reduced || played) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(120L + index.toLong() * staggerMs)
            progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
        }
        played = true
    }
    return graphicsLayer {
        val s = 0.6f + 0.4f * progress.value
        scaleX = s
        scaleY = s
        alpha = progress.value.coerceIn(0f, 1f)
    }
}

/**
 * A 0..1 value that loops while the screen is visible. Stays at 0 when
 * animations are off or the app is in the background.
 */
@Composable
fun rememberLoop(durationMs: Int, delayMs: Int = 0, reverse: Boolean = true): State<Float> {
    val reduced = BuilderTheme.reducedMotion
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value
    if (reduced || lifecycle != Lifecycle.State.RESUMED) {
        return remember { mutableStateOf(0f) }
    }
    val transition = rememberInfiniteTransition(label = "loop")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = if (reverse) FastOutSlowInEasing else LinearEasing),
            repeatMode = if (reverse) RepeatMode.Reverse else RepeatMode.Restart,
            initialStartOffset = StartOffset(delayMs)
        ),
        label = "loopValue"
    )
}

/** Counts up to [target] the first time it is shown. */
@Composable
fun rememberCountUp(target: Int, durationMs: Int = 800): Int {
    val reduced = BuilderTheme.reducedMotion
    var played by rememberSaveable(target) { mutableStateOf(false) }
    val value = remember(target) {
        Animatable(if (reduced || played) target.toFloat() else target * 0.4f)
    }
    LaunchedEffect(target) {
        value.animateTo(target.toFloat(), tween(durationMs, easing = FastOutSlowInEasing))
        played = true
    }
    return value.value.roundToInt()
}
