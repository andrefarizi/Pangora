package com.pangora.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.designsystem.theme.Secondary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.designsystem.theme.SemanticErrorSoft
import com.pangora.app.core.designsystem.theme.ShadowColorLarge
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

enum class BannerTone { Info, Warning, Error, Success }

@Composable
fun PangoraInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: BannerTone = BannerTone.Info,
    icon: ImageVector? = null
) {
    val (bg, fg, defaultIcon) = when (tone) {
        BannerTone.Info -> Triple(Primary50, Primary700, Icons.Rounded.Eco)
        BannerTone.Success -> Triple(Primary50, Primary700, Icons.Rounded.CheckCircle)
        BannerTone.Warning -> Triple(Accent100, Neutral900, Icons.Rounded.WarningAmber)
        BannerTone.Error -> Triple(SemanticErrorSoft, SemanticError, Icons.Rounded.Info)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeLg)
            .background(bg)
            .padding(PangoraSpace.Md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Icon(
            imageVector = icon ?: defaultIcon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (tone == BannerTone.Info || tone == BannerTone.Success) Neutral900 else fg,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun PangoraPromoBanner(
    title: String,
    subtitle: String,
    ctaText: String,
    @DrawableRes imageRes: Int,
    backgroundColor: Color = Secondary100,
    ctaColor: Color = Secondary700,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeXl)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(PangoraSpace.Md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = ctaText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ctaColor
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = ctaColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier.size(84.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun PangoraBudgetRing(
    percentage: Int,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    strokeWidth: Dp = 12.dp,
    progressColor: Color = Accent500,
    trackColor: Color = Neutral100
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (percentage.coerceIn(0, 100) / 100f) * 360f,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral900
            )
            Text(
                text = "terpakai",
                style = MaterialTheme.typography.labelSmall,
                color = Neutral500
            )
        }
    }
}

@Composable
fun PangoraWeeklyBarChart(
    labels: List<String>,
    values: List<Float>,
    highlightedIndex: Int,
    modifier: Modifier = Modifier,
    barHeight: Dp = 96.dp
) {
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { idx, label ->
            val ratio = (values.getOrElse(idx) { 0f } / maxVal).coerceIn(0.08f, 1f)
            val isHighlighted = idx == highlightedIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(barHeight)
                        .width(28.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight * ratio)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(if (isHighlighted) Primary600 else Primary100)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isHighlighted) Neutral900 else Neutral500
                )
            }
        }
    }
}

@Composable
fun PangoraToast(
    message: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    Surface(
        modifier = modifier
            .shadow(10.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorLarge),
        shape = PangoraRadius.ShapePill,
        color = if (isError) SemanticError else Neutral900
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isError) Neutral0 else Accent500,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = Neutral0
            )
        }
    }
}

@Composable
fun PangoraEmptyState(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int? = null,
    ctaText: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(PangoraSpace.Xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(PangoraSpace.Md))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Neutral900,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
            textAlign = TextAlign.Center
        )
        if (!ctaText.isNullOrBlank() && onCtaClick != null) {
            Spacer(Modifier.height(PangoraSpace.Lg))
            PangoraPrimaryButton(
                text = ctaText,
                onClick = onCtaClick,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }
    }
}

@Composable
fun PangoraConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String = "Batal",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    @DrawableRes imageRes: Int? = null,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Neutral0,
        shape = PangoraRadius.ShapeXl,
        icon = if (imageRes != null) {
            {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    contentScale = ContentScale.Fit
                )
            }
        } else null,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Neutral900,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            if (isDestructive) {
                PangoraDangerButton(text = confirmText, onClick = onConfirm, height = 46.dp)
            } else {
                PangoraPrimaryButton(text = confirmText, onClick = onConfirm, height = 46.dp)
            }
        },
        dismissButton = {
            PangoraOutlinedButton(
                text = dismissText,
                onClick = onDismiss,
                borderColor = Neutral100,
                contentColor = Neutral900,
                height = 46.dp
            )
        }
    )
}
