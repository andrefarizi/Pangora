package com.pangora.app.roles.guest.setup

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.BudgetSettings
import com.pangora.app.core.model.UserProfile

/** Figma 3.6 Semua Siap */
@Composable
fun SetupCompleteScreen(
    profile: UserProfile,
    budget: BudgetSettings,
    onEditProfile: () -> Unit,
    onEditBudget: () -> Unit,
    onEditRestrictions: () -> Unit,
    onEditLocation: () -> Unit,
    onFinishClick: () -> Unit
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
                    .height(180.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(PangoraSpace.Md))
            Text(
                text = "Semua siap, ${profile.name.substringBefore(" ")}!",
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
            Spacer(Modifier.height(PangoraSpace.Xl))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    SummaryRow(
                        label = "Profil",
                        value = "${profile.profileType.label} · ${profile.livingPlace}",
                        onEdit = onEditProfile
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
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
                        label = "Pantangan",
                        value = profile.dietaryPreferences.joinToString(", ").ifBlank { "Tidak ada" },
                        onEdit = onEditRestrictions
                    )
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    SummaryRow(
                        label = "Lokasi",
                        value = profile.addressLabel,
                        onEdit = onEditLocation
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Masuk ke Beranda",
                onClick = onFinishClick
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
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
