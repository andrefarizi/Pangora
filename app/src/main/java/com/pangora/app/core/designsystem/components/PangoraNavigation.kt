package com.pangora.app.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorMedium

enum class PangoraTab(
    val label: String,
    @param:DrawableRes val icon: Int
) {
    Beranda("Beranda", PangoraIcons.House),
    Rencana("Rencana", PangoraIcons.CalendarDays),
    Resep("Resep", PangoraIcons.ChefHat),
    Profil("Profil", PangoraIcons.UserRound)
}

/** Figma "Bottom Nav Scrim": fades scrolling content out behind the floating navbar. */
private val BottomNavScrim = Brush.verticalGradient(
    0f to Neutral50.copy(alpha = 0f),
    0.32f to Neutral50.copy(alpha = 0.92f),
    0.55f to Neutral50,
    1f to Neutral50
)

/**
 * Floating pill navbar (Figma "Navbar"): 68 dp high, 22 dp side margins and 6 dp above the
 * system navigation area, for both gesture and 3-button navigation.
 */
@Composable
fun PangoraBottomBar(
    activeTab: PangoraTab,
    onTabSelected: (PangoraTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(BottomNavScrim)
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = PangoraRadius.ShapePill,
                    ambientColor = ShadowColorMedium,
                    spotColor = ShadowColorMedium
                ),
            shape = PangoraRadius.ShapePill,
            color = Neutral0
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PangoraTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    if (selected) {
                        // Same 64 dp slot as the other tabs, so nothing shifts between pages
                        Box(
                            modifier = Modifier.width(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Primary600)
                                    .clickable { onTabSelected(tab) },
                                contentAlignment = Alignment.Center
                            ) {
                                PangoraIcon(
                                    iconRes = tab.icon,
                                    contentDescription = tab.label,
                                    tint = Neutral0,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .width(64.dp)
                                .heightIn(min = 52.dp)
                                .clip(PangoraRadius.ShapeLg)
                                .clickable { onTabSelected(tab) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                        ) {
                            PangoraIcon(
                                iconRes = tab.icon,
                                contentDescription = tab.label,
                                tint = Neutral500,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Neutral500,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PangoraTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    @DrawableRes backIcon: Int = PangoraIcons.ArrowLeft,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            PangoraCircleIconButton(
                icon = backIcon,
                contentDescription = "Kembali",
                onClick = onBackClick
            )
        } else {
            Spacer(Modifier.size(42.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Neutral900,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = PangoraSpace.Xs),
            maxLines = 1
        )
        if (trailing != null) {
            trailing()
        } else {
            Spacer(Modifier.size(42.dp))
        }
    }
}

@Composable
fun PangoraSectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Neutral900
        )
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Primary700,
                modifier = Modifier
                    .clip(PangoraRadius.ShapeSm)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun PangoraStepIndicator(
    totalSteps: Int,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val active = index <= currentStep
            val isCurrent = index == currentStep
            Box(
                modifier = Modifier
                    .height(5.dp)
                    .width(if (isCurrent) 24.dp else 14.dp)
                    .clip(PangoraRadius.ShapePill)
                    .background(if (active) Primary600 else Neutral200)
            )
        }
    }
}

@Composable
fun PangoraPageDots(
    total: Int,
    current: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val selected = index == current
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(if (selected) 26.dp else 8.dp)
                    .clip(PangoraRadius.ShapePill)
                    .background(if (selected) Primary600 else Neutral200)
            )
        }
    }
}
