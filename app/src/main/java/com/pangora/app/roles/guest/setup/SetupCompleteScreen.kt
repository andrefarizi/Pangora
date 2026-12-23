package com.pangora.app.roles.guest.setup

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
import com.pangora.app.core.model.BudgetSettings
import com.pangora.app.core.model.UserProfile

/** Figma 3.6 Semua Siap */
@Composable
fun SetupCompleteScreen(
    profile: UserProfile,
    budget: BudgetSettings,
    activeReminderCount: Int,
    isBusy: Boolean,
    onEditProfile: () -> Unit,
    onEditBudget: () -> Unit,
    onEditRestrictions: () -> Unit,
    onEditLocation: () -> Unit,
    onEditReminder: () -> Unit = onEditLocation,
    onFinishClick: () -> Unit,
    onSkipTour: () -> Unit = onFinishClick
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(PangoraSpace.Lg))
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_ready),
                contentDescription = "Semua siap",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(PangoraSpace.Md))
            Text(
                text = "Semua siap, ${profile.firstName}!",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ini pengaturan awalmu. Rekomendasi menu di Beranda sudah disesuaikan.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(PangoraSpace.Lg))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorSmall),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    SummaryRow(
                        icon = PangoraIcons.UserRound,
                        label = "Profil",
                        value = "${profile.profileType.label} · ${profile.livingPlace}",
                        onEdit = onEditProfile
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
                        icon = PangoraIcons.Wallet,
                        label = "Budget",
                        value = if (budget.isMonthly) {
                            "${formatRupiah(budget.monthlyBudget)} per bulan"
                        } else {
                            "${formatRupiah(budget.dailyBudget)} per hari"
                        },
                        onEdit = onEditBudget
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
                        icon = PangoraIcons.Leaf,
                        label = "Pantangan",
                        value = buildString {
                            val diet = profile.dietaryPreferences.joinToString(", ").ifBlank { "Tidak ada" }
                            append(diet)
                            val realAllergies = profile.allergies.filter { !it.equals("Tidak ada", ignoreCase = true) }
                            if (realAllergies.isNotEmpty()) {
                                append(" · alergi ")
                                append(realAllergies.joinToString(", ") { it.lowercase() })
                            }
                        },
                        onEdit = onEditRestrictions
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
                        icon = PangoraIcons.Bell,
                        label = "Pengingat",
                        value = if (activeReminderCount > 0) "$activeReminderCount pengingat aktif" else "Tidak aktif",
                        onEdit = onEditReminder
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
                        icon = PangoraIcons.MapPin,
                        label = "Lokasi",
                        value = profile.addressLabel,
                        onEdit = onEditLocation
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraPrimaryButton(
                text = if (isBusy) "Menyimpan pengaturan…" else "Mulai Tur Singkat (30 detik)",
                enabled = !isBusy,
                onClick = onFinishClick
            )
            Text(
                text = "Langsung ke Beranda",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Primary700,
                modifier = Modifier
                    .clip(PangoraRadius.ShapePill)
                    .clickable(enabled = !isBusy, onClick = onSkipTour)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SummaryRow(
    @DrawableRes icon: Int,
    label: String,
    value: String,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PangoraIcon(
            icon = icon,
            contentDescription = null,
            tint = Primary600,
            size = 20.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Neutral500)
            Text(
                value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
        }
        Text(
            text = "Ubah",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Primary700,
            modifier = Modifier
                .clickable(onClick = onEdit)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
