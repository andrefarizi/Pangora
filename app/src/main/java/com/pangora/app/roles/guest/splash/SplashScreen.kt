package com.pangora.app.roles.guest.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraDecoCircles
import com.pangora.app.core.designsystem.components.PangoraLogoFull
import com.pangora.app.core.designsystem.components.PangoraLogoMark
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import kotlinx.coroutines.delay

/**
 * Implements Figma frames:
 * - 1.1 Splash 1 (mark reveal)
 * - 1.2 Splash 2 (mark scale & glow)
 * - 1.3 Splash 3 (full wordmark)
 * - 1.4 Splash 4 (tagline reveal -> auto advance to Welcome)
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    var stage by remember { mutableIntStateOf(1) }
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0.3f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, animationSpec = tween(300))
        stage = 2
        delay(450)
        stage = 3
        delay(550)
        stage = 4
        delay(950)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary600)
            .clickable { onFinished() }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraDecoCircles(
            modifier = Modifier.fillMaxSize(),
            topRightColor = Neutral0.copy(alpha = 0.09f),
            bottomLeftColor = Neutral0.copy(alpha = 0.07f)
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = PangoraSpace.Xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (stage <= 2) {
                PangoraLogoMark(
                    size = if (stage == 1) 56.dp else 88.dp,
                    white = true,
                    modifier = Modifier
                        .scale(scale.value)
                        .alpha(alpha.value)
                )
            } else {
                PangoraLogoFull(
                    height = 132.dp,
                    white = true
                )
            }

            Spacer(Modifier.height(PangoraSpace.Md))

            AnimatedVisibility(
                visible = stage >= 4,
                enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 3 }
            ) {
                Text(
                    text = "Makan sehat, nggak harus mahal",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = Neutral0.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Text(
            text = "Ketuk untuk lewati",
            style = MaterialTheme.typography.labelSmall,
            color = Neutral0.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = PangoraSpace.Xl)
        )
    }
}
