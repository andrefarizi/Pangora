package com.pangora.app.roles.guest.splash

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.core.designsystem.components.PangoraLogoFull
import com.pangora.app.core.designsystem.components.PangoraLogoMark
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary800
import kotlinx.coroutines.delay

/**
 * Implements Figma frames:
 * - 1.1 Splash 1 (solid green, small white P mark)
 * - 1.2 Splash 2 (top-left/bottom-right circles, larger white P mark)
 * - 1.3 Splash 3 (bigger circles, white full logo + white tagline)
 * - 1.4 Splash 4 (cream bg, mint circles, colored full logo + grey tagline + 4 loading dots)
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    onLightBackgroundChange: (Boolean) -> Unit = {}
) {
    var stage by remember { mutableIntStateOf(1) }
    var activeDot by remember { mutableIntStateOf(0) }

    LaunchedEffect(stage) {
        onLightBackgroundChange(stage == 4)
    }

    LaunchedEffect(Unit) {
        delay(500)
        stage = 2
        delay(550)
        stage = 3
        delay(700)
        stage = 4
        // Cycle 4 dots smoothly matching Figma 1.4 loading indicator
        repeat(4) { dot ->
            activeDot = dot
            delay(320)
        }
        onFinished()
    }

    val isLight = stage == 4
    val bgColor = if (isLight) Neutral50 else Primary600

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
    ) {
        // Decorative corner circles matching Figma 1.2 / 1.3 / 1.4
        if (stage >= 2) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (stage) {
                    2 -> {
                        drawCircle(
                            color = Primary500,
                            radius = 145.dp.toPx(),
                            center = Offset(10.dp.toPx(), 18.dp.toPx())
                        )
                        drawCircle(
                            color = Primary800.copy(alpha = 0.65f),
                            radius = 140.dp.toPx(),
                            center = Offset(size.width - 10.dp.toPx(), size.height - 18.dp.toPx())
                        )
                    }
                    3 -> {
                        drawCircle(
                            color = Primary500,
                            radius = 210.dp.toPx(),
                            center = Offset(24.dp.toPx(), 42.dp.toPx())
                        )
                        drawCircle(
                            color = Primary800.copy(alpha = 0.7f),
                            radius = 200.dp.toPx(),
                            center = Offset(size.width - 20.dp.toPx(), size.height - 32.dp.toPx())
                        )
                    }
                    4 -> {
                        drawCircle(
                            color = Primary100,
                            radius = 165.dp.toPx(),
                            center = Offset(10.dp.toPx(), 20.dp.toPx())
                        )
                        drawCircle(
                            color = Primary100,
                            radius = 165.dp.toPx(),
                            center = Offset(size.width - 10.dp.toPx(), size.height - 20.dp.toPx())
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = PangoraSpace.Xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (stage) {
                1 -> {
                    PangoraLogoMark(size = 48.dp, white = true)
                }
                2 -> {
                    PangoraLogoMark(size = 108.dp, white = true)
                }
                3 -> {
                    PangoraLogoFull(height = 138.dp, white = true)
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    Text(
                        text = "Makan sehat, sesuai budget.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        color = Neutral0.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    PangoraLogoFull(height = 138.dp, white = false)
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    Text(
                        text = "Makan sehat, sesuai budget.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        color = Neutral500,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom 4 circular loading dots on Stage 4 (Figma 1.4)
        if (stage == 4) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == activeDot) Primary600 else Color(0xFFA8DFCE)
                            )
                    )
                }
            }
        }
    }
}
