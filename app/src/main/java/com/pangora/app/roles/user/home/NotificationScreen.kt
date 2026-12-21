package com.pangora.app.roles.user.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraEmptyState
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Accent700
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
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
import com.pangora.app.core.model.NotificationEntry

/**
 * Implements Figma frames:
 * - 4.2 Notifikasi (Semua)
 * - 4.2b Notifikasi · Belum Dibaca
 */
@Composable
fun NotificationScreen(
    notifications: List<NotificationEntry>,
    onBackClick: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (NotificationEntry) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val filtered = if (tabIndex == 1) notifications.filter { it.isUnread } else notifications
    val grouped = filtered.groupBy { it.group }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Notifikasi",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    text = "Baca semua",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable(onClick = onMarkAllRead)
                )
            }
        )
        Box(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
            val unreadCount = notifications.count { it.isUnread }
            PangoraSegmentedControl(
                options = listOf("Semua", "Belum dibaca ($unreadCount)"),
                selectedIndex = tabIndex,
                onOptionSelected = { tabIndex = it }
            )
        }
        Spacer(Modifier.height(PangoraSpace.Sm))

        if (filtered.isEmpty()) {
            PangoraEmptyState(
                title = "Semua sudah dibaca",
                subtitle = "Tidak ada notifikasi baru saat ini."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(PangoraSpace.Md),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                grouped.forEach { (group, itemsInGroup) ->
                    item {
                        Text(
                            text = group,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral500,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(itemsInGroup, key = { it.id }) { entry ->
                        val (icon, bg, tint) = when (entry.type) {
                            "budget" -> Triple(Icons.Rounded.Wallet, Accent100, Accent700)
                            "recipe" -> Triple(Icons.Rounded.RestaurantMenu, Primary100, Primary700)
                            "streak" -> Triple(Icons.Rounded.LocalFireDepartment, Secondary100, Secondary700)
                            else -> Triple(Icons.Rounded.NotificationsActive, Primary50, Primary600)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PangoraRadius.ShapeLg)
                                .clickable { onNotificationClick(entry) },
                            shape = PangoraRadius.ShapeLg,
                            color = if (entry.isUnread) Primary50.copy(alpha = 0.7f) else Neutral0
                        ) {
                            Row(
                                modifier = Modifier.padding(PangoraSpace.Md),
                                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Neutral900,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (entry.isUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Primary600)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(entry.body, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                    Spacer(Modifier.height(4.dp))
                                    Text(entry.timeLabel, style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
