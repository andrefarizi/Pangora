package com.pangora.app.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.R
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.PoppinsFontFamily
import com.pangora.app.core.designsystem.theme.Primary500

@Composable
fun PangoraLogoFull(
    modifier: Modifier = Modifier,
    height: Dp = 120.dp,
    white: Boolean = false
) {
    Image(
        painter = painterResource(
            id = if (white) R.drawable.img_pangora_logo_full_white else R.drawable.img_pangora_logo_full
        ),
        contentDescription = "Logo Pangora",
        modifier = modifier.height(height),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun PangoraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    white: Boolean = false
) {
    Image(
        painter = painterResource(
            id = if (white) R.drawable.img_pangora_mark_white else R.drawable.img_pangora_mark
        ),
        contentDescription = "Ikon Pangora",
        modifier = modifier.size(width = size * 0.84f, height = size),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun PangoraWordmarkImage(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    white: Boolean = false
) {
    Image(
        painter = painterResource(
            id = if (white) R.drawable.img_pangora_wordmark_white else R.drawable.img_pangora_wordmark
        ),
        contentDescription = "Pangora",
        modifier = modifier.height(height),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun PangoraWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 28.sp,
    white: Boolean = false
) {
    val text = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = if (white) Neutral0 else Primary500,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize
            )
        ) {
            append("pan")
        }
        withStyle(
            SpanStyle(
                color = if (white) Neutral0 else Accent500,
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize
            )
        ) {
            append("gora")
        }
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = text)
    }
}

@Composable
fun PangoraDecoCircles(
    modifier: Modifier = Modifier,
    topRightColor: Color = Neutral0.copy(alpha = 0.08f),
    bottomLeftColor: Color = Neutral0.copy(alpha = 0.06f)
) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = topRightColor,
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.92f, size.height * 0.08f)
        )
        drawCircle(
            color = bottomLeftColor,
            radius = size.minDimension * 0.38f,
            center = Offset(size.width * 0.08f, size.height * 0.92f)
        )
    }
}
