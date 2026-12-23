package com.pangora.app.roles.user.warung

import com.pangora.app.core.util.formatDistance
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.WarungItem

/** Figma 6.2 Detail Warung */
@Composable
fun WarungDetailScreen(
    warung: WarungItem,
    menus: List<MenuItem>,
    onBackClick: () -> Unit,
    onMenuClick: (String) -> Unit,
    onRouteClick: () -> Unit
) {
    val warungMenus = menus.filter { it.warungId == warung.id }

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Primary100)
            ) {
                Image(
                    painter = painterResource(id = warung.imageRes),
                    contentDescription = warung.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                PangoraCircleIconButton(
                    icon = PangoraIcons.ArrowLeft,
                    contentDescription = "Kembali",
                    onClick = onBackClick,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(PangoraSpace.Md)
                )
            }

            Column(
                modifier = Modifier.padding(PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PangoraBadge(
                        text = warung.openStatus,
                        tone = if (warung.isOpen) BadgeTone.Green else BadgeTone.Neutral
                    )
                    Text(warung.name, style = MaterialTheme.typography.headlineMedium, color = Neutral900)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PangoraIcon(PangoraIcons.Star, contentDescription = null, tint = Accent500, size = 16.dp)
                        Text(
                            "${warung.rating} (${warung.reviewCount} ulasan) · ${formatDistance(warung.distanceMeters)} · ${warung.priceRange}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                    Text(warung.description, style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                }

                // Opening hours table
                if (warung.hours.isNotEmpty()) Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                        Text("Jam buka", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        Spacer(Modifier.height(8.dp))
                        warung.hours.forEachIndexed { idx, (day, time) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(day, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                Text(time, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            }
                            if (idx < warung.hours.lastIndex) HorizontalDivider(color = Neutral100)
                        }
                    }
                }

                Text("Daftar menu", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                if (warungMenus.isEmpty()) {
                    Text("Menu warung ini belum terdaftar.", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                }
                warungMenus.forEach { menu ->
                    PangoraMenuCard(
                        title = menu.title,
                        priceFormatted = formatRupiah(menu.price),
                        metaText = "${menu.calories} kkal · ${menu.proteinG} g protein",
                        badgeText = menu.badgeLabel,
                        badgeTone = if (menu.isHemat) BadgeTone.Yellow else BadgeTone.Green,
                        imageRes = menu.imageRes,
                        onClick = { onMenuClick(menu.id) }
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = Neutral50,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Sm)
            ) {
                PangoraPrimaryButton(
                    text = "Petunjuk Rute (${warung.walkMinutes} mnt jalan)",
                    leadingIcon = PangoraIcons.Navigation,
                    onClick = onRouteClick
                )
            }
        }
    }
}
