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
import androidx.compose.material3.AlertDialog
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
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.designsystem.theme.Secondary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.designsystem.theme.SemanticErrorSoft
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.designsystem.theme.ShadowColorLarge

enum class BannerTone { Info, Warning, Error, Success }

@Composable
fun PangoraInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: BannerTone = BannerTone.Info,
    @DrawableRes icon: Int? = null
) {
    val (bg, fg, defaultIcon) = when (tone) {
        BannerTone.Info -> Triple(Primary50, Primary700, PangoraIcons.Leaf)
        BannerTone.Success -> Triple(Primary50, Primary700, PangoraIcons.CircleCheck)
        BannerTone.Warning -> Triple(Accent100, Neutral900, PangoraIcons.CircleAlert)
        BannerTone.Error -> Triple(SemanticErrorSoft, SemanticError, PangoraIcons.Info)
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
        PangoraIcon(
            iconRes = icon ?: defaultIcon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(19.dp)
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
                PangoraIcon(
                    iconRes = PangoraIcons.ArrowRight,
                    contentDescription = null,
                    tint = ctaColor,
                    modifier = Modifier.size(15.dp)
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

/** 3-segment macro donut matching Figma 5.5 Info Gizi */
@Composable
fun PangoraMacroDonutChart(
    centerValue: String,
    centerLabel: String,
    carbsPercent: Float = 0.51f,
    proteinPercent: Float = 0.23f,
    fatPercent: Float = 0.26f,
    modifier: Modifier = Modifier,
    size: Dp = 124.dp,
    strokeWidth: Dp = 16.dp
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
            val gap = 4f
            val carbsSweep = (carbsPercent * 360f) - gap
            val proteinSweep = (proteinPercent * 360f) - gap
            val fatSweep = (fatPercent * 360f) - gap
            var start = -90f
            drawArc(Accent500, start, carbsSweep.coerceAtLeast(1f), false, style = stroke)
            start += carbsSweep + gap
            drawArc(Primary500, start, proteinSweep.coerceAtLeast(1f), false, style = stroke)
            start += proteinSweep + gap
            drawArc(SemanticInfo, start, fatSweep.coerceAtLeast(1f), false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral900
            )
            Text(
                text = centerLabel,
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
    barHeight: Dp = 96.dp,
    topLabels: List<String>? = null
) {
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { idx, label ->
            val value = values.getOrElse(idx) { 0f }
            val ratio = if (value <= 0f) 0.03f else (value / maxVal).coerceIn(0.1f, 1f)
            val isHighlighted = idx == highlightedIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (topLabels != null && idx < topLabels.size) {
                    Text(
                        text = topLabels[idx],
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isHighlighted) Neutral900 else Neutral500
                    )
                }
                Box(
                    modifier = Modifier
                        .height(barHeight)
                        .width(if (labels.size <= 4) 54.dp else 28.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight * ratio)
                            .clip(RoundedCornerShape(10.dp))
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
            PangoraIcon(
                iconRes = if (isError) PangoraIcons.CircleAlert else PangoraIcons.CircleCheck,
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
                modifier = Modifier.size(150.dp),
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
