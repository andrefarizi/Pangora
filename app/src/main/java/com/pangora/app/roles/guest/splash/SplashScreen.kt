package com.pangora.app.roles.guest.splash

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraLogoMark
import com.pangora.app.core.designsystem.components.PangoraWordmarkImage
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary200
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max

// Prototype timings (Figma "After delay" starts once the previous transition has ended).
private const val HoldSplash1 = 300L
private const val HoldSplash2 = 500L
private const val HoldSplash3 = 700L
private const val HoldSplash4 = 1200L
private const val SpringTransition = 700L
private const val RevealTransition = 800
private const val LoadingHold = 300L
private const val LoadingTransition = 250

// Figma spring presets: mass 1, damping 15 -> dampingRatio = 15 / (2 * sqrt(stiffness)).
private val FigmaBouncy = spring<Float>(dampingRatio = 0.306f, stiffness = 600f)
private val FigmaGentle = spring<Float>(dampingRatio = 0.75f, stiffness = 100f)

private val MarkMaxHeight = 128.dp

/** Reveal progress at which the cream circle has reached the status bar icons. */
private const val RevealCoversStatusBar = 0.7f

/**
 * Splash 1.1 - 1.4 as one continuous animation, mirroring the Figma prototype (Smart Animate):
 * - 1.1 -> 1.2: mark pops from 40 to 128 dp while the corner circles slide in (Bouncy, 700 ms)
 * - 1.2 -> 1.3: mark shrinks and moves up, wordmark + tagline rise and fade in (Gentle, 700 ms)
 * - 1.3 -> 1.4: cream circle expands from the center and the logo turns colored (Ease in-out, 800 ms)
 * - 1.4: loading dots cycle until the screen dissolves into the next one
 *
 * All positions come from the 402 x 874 frame, anchored to the nearest corner or to the center.
 *
 * @param onFinished called once; `skipped` is true when the user tapped to skip.
 */
@Composable
fun SplashScreen(
    onFinished: (skipped: Boolean) -> Unit,
    onLightBackgroundChange: (Boolean) -> Unit = {}
) {
    val toSplash2 = remember { Animatable(0f) }
    val toSplash3 = remember { Animatable(0f) }
    val toSplash4 = remember { Animatable(0f) }
    var activeDot by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    val currentOnLightBackgroundChange by rememberUpdatedState(onLightBackgroundChange)

    // The splash stays composed while it dissolves, so guard against navigating twice.
    fun finish(skipped: Boolean) {
        if (finished) return
        finished = true
        currentOnFinished(skipped)
    }

    LaunchedEffect(Unit) {
        // Start counting only once the first frame is on screen, not during cold start.
        withFrameNanos { }
        withFrameNanos { }

        delay(HoldSplash1)
        launch { toSplash2.animateTo(1f, FigmaBouncy) }
        delay(SpringTransition + HoldSplash2)
        launch { toSplash3.animateTo(1f, FigmaGentle) }
        delay(SpringTransition + HoldSplash3)
        toSplash4.animateTo(1f, tween(RevealTransition, easing = EaseInOut))
        launch {
            while (true) {
                delay(LoadingHold)
                activeDot = (activeDot + 1) % 4
                delay(LoadingTransition.toLong())
            }
        }
        delay(HoldSplash4)
        finish(skipped = false)
    }

    LaunchedEffect(Unit) {
        currentOnLightBackgroundChange(false)
        snapshotFlow { toSplash4.value >= RevealCoversStatusBar }.first { it }
        currentOnLightBackgroundChange(true)
    }

    // Value of a property across frames 1.1, 1.2 and 1.3 (1.4 keeps the 1.3 layout).
    fun keyframes(first: Float, second: Float, third: Float): Float =
        first + (second - first) * toSplash2.value + (third - second) * toSplash3.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary600)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = { finish(skipped = true) }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Deco 1, anchored top-left
            drawCircle(
                color = Primary500,
                radius = 210.dp.toPx(),
                center = Offset(
                    x = keyframes(-210f, -60f, 20f).dp.toPx(),
                    y = keyframes(-220f, -50f, 40f).dp.toPx()
                )
            )
            // Deco 2, anchored bottom-right
            drawCircle(
                color = Primary700,
                radius = 190.dp.toPx(),
                center = Offset(
                    x = size.width + keyframes(190f, 58f, -22f).dp.toPx(),
                    y = size.height + keyframes(190f, 46f, -44f).dp.toPx()
                )
            )

            val reveal = toSplash4.value
            if (reveal > 0f) {
                val startRadius = 4.dp.toPx()
                // 620 dp in Figma; larger only when needed to cover tablets.
                val endRadius = max(620.dp.toPx(), hypot(size.width, size.height) / 2f)
                drawCircle(
                    color = Neutral50,
                    radius = startRadius + (endRadius - startRadius) * reveal,
                    center = center,
                    alpha = reveal
                )
                // "Deco terang" 1 and 2
                drawCircle(
                    color = Primary100,
                    radius = 150.dp.toPx(),
                    center = Offset(20.dp.toPx(), 30.dp.toPx()),
                    alpha = reveal
                )
                drawCircle(
                    color = Primary100,
                    radius = 140.dp.toPx(),
                    center = Offset(size.width - 12.dp.toPx(), size.height - 24.dp.toPx()),
                    alpha = reveal
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val scale = keyframes(40f, 128f, 104f) / MarkMaxHeight.value
                    scaleX = scale
                    scaleY = scale
                    translationY = keyframes(0f, 0f, -93f).dp.toPx()
                }
        ) {
            PangoraLogoMark(
                modifier = Modifier.graphicsLayer { alpha = if (toSplash4.value < 1f) 1f else 0f },
                size = MarkMaxHeight,
                white = true
            )
            PangoraLogoMark(
                modifier = Modifier
                    .graphicsLayer { alpha = toSplash4.value }
                    .clearAndSetSemantics { },
                size = MarkMaxHeight
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationY = keyframes(35f, 35f, -3f).dp.toPx()
                    alpha = toSplash3.value.coerceIn(0f, 1f)
                }
        ) {
            PangoraWordmarkImage(
                modifier = Modifier.graphicsLayer { alpha = if (toSplash4.value < 1f) 1f else 0f },
                height = 40.dp,
                white = true
            )
            PangoraWordmarkImage(
                modifier = Modifier
                    .graphicsLayer { alpha = toSplash4.value }
                    .clearAndSetSemantics { },
                height = 40.dp
            )
        }

        Text(
            text = "Makan sehat, sesuai budget.",
            style = MaterialTheme.typography.bodyLarge,
            color = lerp(Neutral0, Neutral500, toSplash4.value),
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationY = keyframes(87f, 87f, 53f).dp.toPx()
                    alpha = toSplash3.value.coerceIn(0f, 1f)
                }
        )

        LoadingDots(
            activeDot = activeDot,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 98.dp)
                .graphicsLayer { alpha = toSplash4.value }
        )
    }
}

/** Figma component "Loading": the active dot is 16 dp, the others 12 dp, 10 dp apart. */
@Composable
private fun LoadingDots(activeDot: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val isActive = index == activeDot
            val size by animateDpAsState(
                targetValue = if (isActive) 16.dp else 12.dp,
                animationSpec = tween(LoadingTransition, easing = EaseOut),
                label = "loadingDotSize"
            )
            val color by animateColorAsState(
                targetValue = if (isActive) Primary600 else Primary200,
                animationSpec = tween(LoadingTransition, easing = EaseOut),
                label = "loadingDotColor"
            )
            Box(
                modifier = Modifier
                    .size(size)
                    .background(color, CircleShape)
            )
        }
    }
}
