package com.pangora.app.roles.user.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.data.formatRupiahShort
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraConfirmDialog
import com.pangora.app.core.designsystem.components.PangoraSettingsRow
import com.pangora.app.core.designsystem.components.PangoraStatCard
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.designsystem.theme.SemanticErrorSoft
import com.pangora.app.core.model.BudgetSettings
import com.pangora.app.core.model.UserProfile

/** Figma 11.1 Profil */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    budget: BudgetSettings,
    remindersEnabled: Boolean,
    onToggleReminders: (Boolean) -> Unit,
    onEditProfileClick: () -> Unit,
    onCreatorDashboardClick: () -> Unit,
    onBecomeCreatorClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onHelpClick: () -> Unit,
    onLogoutConfirmed: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, top = PangoraSpace.Sm, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
    ) {
        // User Header Card
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_anak_kos),
                        contentDescription = profile.name,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, Primary600.copy(alpha = 0.25f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Neutral900)
                        Text(
                            "${profile.profileType.label} · ${formatRupiah(budget.dailyBudget)}/hari",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                    PangoraCircleIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Edit profil",
                        onClick = onEditProfileClick
                    )
                }
            }
        }

        // 3 Illustrated Stat Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                PangoraStatCard(
                    value = "${profile.streakDays} hari",
                    label = "Streak",
                    imageRes = R.drawable.img_ilustrasi_api,
                    onClick = onAchievementsClick,
                    modifier = Modifier.weight(1f)
                )
                PangoraStatCard(
                    value = formatRupiahShort(profile.monthlySaved),
                    label = "Hemat bulan ini",
                    imageRes = R.drawable.img_ilustrasi_uang,
                    onClick = onEditBudgetClick,
                    modifier = Modifier.weight(1f)
                )
                PangoraStatCard(
                    value = "${profile.badgeCount}",
                    label = "Lencana",
                    imageRes = R.drawable.img_ilustrasi_piala,
                    onClick = onAchievementsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Primary Settings Group
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column {
                    PangoraSettingsRow(
                        icon = Icons.Rounded.RestaurantMenu,
                        title = "Dasbor Kreator",
                        subtitle = "4 resep",
                        onClick = onCreatorDashboardClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.StarOutline,
                        title = "Jadi Kreator",
                        subtitle = "Info & syarat",
                        onClick = onBecomeCreatorClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.Restaurant,
                        title = "Preferensi makan",
                        subtitle = profile.dietaryPreferences.joinToString(", ").ifBlank { "Semua" },
                        onClick = onPreferencesClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.Wallet,
                        title = "Budget makan",
                        subtitle = "${formatRupiah(budget.dailyBudget)}/hari",
                        onClick = onEditBudgetClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = "Favorit",
                        onClick = onFavoritesClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Pencapaian",
                        onClick = onAchievementsClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.Rounded.NotificationsNone,
                        title = "Pengingat makan",
                        onClick = onRemindersClick,
                        trailing = {
                            PangoraToggle(checked = remindersEnabled, onCheckedChange = onToggleReminders)
                        }
                    )
                }
            }
        }

        // Secondary Group: Help & Logout
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column {
                    PangoraSettingsRow(
                        icon = Icons.Rounded.HelpOutline,
                        title = "Bantuan",
                        onClick = onHelpClick
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(horizontal = PangoraSpace.Md))
                    PangoraSettingsRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        title = "Keluar",
                        titleColor = SemanticError,
                        iconTint = SemanticError,
                        iconBg = SemanticErrorSoft,
                        onClick = { showLogoutDialog = true }
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Sm))
        }
    }

    if (showLogoutDialog) {
        PangoraConfirmDialog(
            title = "Keluar dari akun?",
            message = "Kamu tetap bisa masuk kembali kapan saja menggunakan email ${profile.email}.",
            confirmText = "Keluar",
            dismissText = "Batal",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogoutConfirmed()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}
