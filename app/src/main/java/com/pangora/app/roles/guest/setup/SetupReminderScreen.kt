package com.pangora.app.roles.guest.setup

import com.pangora.app.core.util.rememberNotificationPermissionRequest
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
import com.pangora.app.core.model.MealReminderEntry

/** Figma 3.4 Pengingat Makan */
@Composable
fun SetupReminderScreen(
    reminders: List<MealReminderEntry>,
    onToggleReminder: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: (remindersEnabled: Boolean) -> Unit
) {
    // Izin yang ditolak tetap boleh lanjut; pengingat dimatikan sampai izinnya diberikan.
    val requestNotifications = rememberNotificationPermissionRequest(onNextClick)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Langkah 4 dari 4",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    text = "Lewati",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable { onNextClick(false) }
                )
            }
        )
        // Full-width 4-segment progress bar (all 4 filled) matching Figma 3.4
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(PangoraRadius.ShapePill)
                        .background(Primary600)
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg)
        ) {
            Spacer(Modifier.height(PangoraSpace.Md))

            Text(
                text = "Mau diingatkan waktu makan?",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kami kirim notifikasi singkat berisi menu yang masih pas dengan sisa budgetmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Lg))

            // Unified white card matching Figma 3.4
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorSmall),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md, vertical = 6.dp)) {
                    reminders.forEachIndexed { idx, entry ->
                        val imageRes = when (entry.id) {
                            "rm1" -> R.drawable.img_pengingat_sarapan
                            "rm2" -> R.drawable.img_pengingat_siang
                            "rm3" -> R.drawable.img_pengingat_malam
                            else -> R.drawable.img_pengingat_catat
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = entry.title,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(PangoraRadius.ShapeMd),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Neutral900
                                )
                                Text(
                                    text = entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Neutral500,
                                    maxLines = 1
                                )
                            }
                            // Time pill matching Figma 3.4
                            Surface(
                                shape = PangoraRadius.ShapeMd,
                                color = Neutral100
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = entry.time,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Neutral900
                                    )
                                }
                            }
                            PangoraToggle(
                                checked = entry.enabled,
                                onCheckedChange = { onToggleReminder(entry.id) }
                            )
                        }
                        if (idx < reminders.lastIndex) {
                            HorizontalDivider(color = Neutral100)
                        }
                    }
                }
            }

            Spacer(Modifier.height(PangoraSpace.Lg))
            Text(
                text = "Contoh notifikasi",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Xs))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
                shape = PangoraRadius.ShapeLg,
                color = Neutral0
            ) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Md),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(PangoraRadius.ShapeMd)
                            .background(Primary500),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(
                            icon = PangoraIcons.Utensils,
                            contentDescription = "Pangora",
                            tint = Neutral0,
                            size = 20.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PANGORA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = Neutral500
                            )
                            Text(
                                text = "12.00",
                                style = MaterialTheme.typography.labelSmall,
                                color = Neutral500
                            )
                        }
                        Text(
                            text = "Waktunya makan siang",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                        Text(
                            text = "Nasi + Sayur Sop Rp12.000 di Warung Bu Sri masih pas dengan sisa budgetmu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                }
            }
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Aktifkan Pengingat",
                enabled = reminders.any { it.enabled },
                onClick = requestNotifications
            )
        }
    }
}
