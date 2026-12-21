package com.pangora.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Accent700
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral200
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
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

enum class BadgeTone { Green, Yellow, Orange, Red, Neutral }

@Composable
fun PangoraBadge(
    text: String,
    tone: BadgeTone = BadgeTone.Green,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        BadgeTone.Green -> Primary50 to Primary700
        BadgeTone.Yellow -> Accent500 to Neutral900
        BadgeTone.Orange -> Secondary100 to Secondary700
        BadgeTone.Red -> SemanticErrorSoft to SemanticError
        BadgeTone.Neutral -> Neutral100 to Neutral500
    }
    Box(
        modifier = modifier
            .clip(PangoraRadius.ShapePill)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun PangoraChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(PangoraRadius.ShapePill)
            .background(if (selected) Primary600 else Neutral0)
            .border(1.dp, if (selected) Primary600 else Neutral200, PangoraRadius.ShapePill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Neutral0 else Neutral900,
            maxLines = 1
        )
    }
}

@Composable
fun PangoraSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeLg)
            .background(Neutral100)
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (active) {
                            Modifier.shadow(2.dp, PangoraRadius.ShapeMd, ambientColor = ShadowColorSmall)
                        } else Modifier
                    )
                    .clip(PangoraRadius.ShapeMd)
                    .background(if (active) Neutral0 else Color.Transparent)
                    .clickable { onOptionSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active) Neutral900 else Neutral500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PangoraToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Neutral0,
            checkedTrackColor = Primary600,
            uncheckedThumbColor = Neutral0,
            uncheckedTrackColor = Neutral200,
            uncheckedBorderColor = Neutral200
        )
    )
}

@Composable
fun PangoraCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
                .clip(PangoraRadius.ShapeSm)
                .background(if (checked) Primary600 else Neutral0)
                .border(1.5.dp, if (checked) Primary600 else Neutral200, PangoraRadius.ShapeSm),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Neutral0,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Neutral500,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun PangoraDayChip(
    dayLabel: String,
    dateNumber: String,
    selected: Boolean,
    hasPlan: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(48.dp)
            .clip(PangoraRadius.ShapeLg)
            .background(if (selected) Primary600 else Neutral0)
            .border(1.dp, if (selected) Primary600 else Neutral200, PangoraRadius.ShapeLg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Neutral0.copy(alpha = 0.85f) else Neutral500
        )
        Text(
            text = dateNumber,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Neutral0 else Neutral900
        )
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    when {
                        selected && hasPlan -> Accent500
                        hasPlan -> Primary600
                        else -> Color.Transparent
                    }
                )
        )
    }
}

@Composable
fun PangoraCategoryTile(
    title: String,
    @DrawableRes imageRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(96.dp)
            .clip(PangoraRadius.ShapeLg)
            .background(if (selected) Primary600 else Neutral0)
            .border(1.dp, if (selected) Primary600 else Neutral200.copy(alpha = 0.7f), PangoraRadius.ShapeLg)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(PangoraRadius.ShapeMd)
                .background(if (selected) Neutral0 else Accent100.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier.size(56.dp),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (selected) Neutral0 else Neutral900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PangoraReactionPill(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(PangoraRadius.ShapePill)
            .background(if (selected) Primary50 else Neutral0)
            .border(1.dp, if (selected) Primary600 else Neutral200, PangoraRadius.ShapePill)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = emoji)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) Primary700 else Neutral900
        )
    }
}

@Composable
fun PangoraBudgetChipSmall(
    priceText: String,
    badgeText: String = "Hemat",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(4.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapePill)
            .background(Neutral0)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = priceText,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Primary700
        )
        PangoraBadge(text = badgeText, tone = BadgeTone.Yellow)
    }
}
