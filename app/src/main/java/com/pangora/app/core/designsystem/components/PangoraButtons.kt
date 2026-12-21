package com.pangora.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.designsystem.theme.ShadowColorMedium
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

@Composable
fun PangoraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    containerColor: Color = Primary600,
    contentColor: Color = Neutral0,
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = PangoraRadius.ShapeLg,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = Neutral200,
            disabledContentColor = Neutral500
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = PangoraSpace.Lg)
    ) {
        if (leadingIcon != null) {
            PangoraIcon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (enabled) contentColor else Neutral500)
            Spacer(Modifier.width(PangoraSpace.Xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
        if (trailingIcon != null) {
            Spacer(Modifier.width(PangoraSpace.Xs))
            PangoraIcon(trailingIcon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (enabled) contentColor else Neutral500)
        }
    }
}

@Composable
fun PangoraYellowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes trailingIcon: Int? = null,
    height: Dp = 52.dp
) {
    PangoraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        trailingIcon = trailingIcon,
        containerColor = Accent500,
        contentColor = Neutral900,
        height = height
    )
}

@Composable
fun PangoraDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 52.dp
) {
    PangoraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = SemanticError,
        contentColor = Neutral0,
        height = height
    )
}

@Composable
fun PangoraOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    borderColor: Color = Primary600,
    contentColor: Color = Primary700,
    containerColor: Color = Neutral0,
    height: Dp = 50.dp
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = PangoraRadius.ShapeLg,
        border = BorderStroke(1.5.dp, if (enabled) borderColor else Neutral200),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContentColor = Neutral500
        ),
        contentPadding = PaddingValues(horizontal = PangoraSpace.Md)
    ) {
        if (leadingIcon != null) {
            PangoraIcon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (enabled) contentColor else Neutral500)
            Spacer(Modifier.width(PangoraSpace.Xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun PangoraTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Primary700
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
fun PangoraCircleIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    containerColor: Color = Neutral0,
    iconTint: Color = Neutral900,
    showBadge: Boolean = false
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .size(size)
                .shadow(2.dp, CircleShape, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
                .clip(CircleShape)
                .border(1.dp, Neutral200.copy(alpha = 0.6f), CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = containerColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                PangoraIcon(
                    iconRes = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(SemanticError)
                    .border(1.5.dp, Neutral0, CircleShape)
            )
        }
    }
}

@Composable
fun PangoraFab(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Primary600,
    contentColor: Color = Neutral0
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorMedium, spotColor = ShadowColorMedium)
            .clip(PangoraRadius.ShapePill)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapePill,
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraIcon(
                iconRes = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor
            )
        }
    }
}
