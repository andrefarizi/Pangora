package com.pangora.app.roles.creator.onboarding

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraCheckboxRow
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600

/** Figma 12.1 Jadi Kreator */
@Composable
fun BecomeCreatorScreen(
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onStartCreatorClick: () -> Unit
) {
    var agreed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Jadi Kreator", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_jadi_kreator),
                contentDescription = "Ilustrasi jadi kreator",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = "Bagikan resep hematmu",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Unggah masakan dan resep andalanmu, lalu bantu pengguna lain makan enak sesuai budget.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                textAlign = TextAlign.Center
            )

            // Single white card with 3 rows matching Figma 12.1
            Surface(
                shape = PangoraRadius.ShapeXl,
                color = Neutral0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
                    CreatorBenefitRow(
                        icon = PangoraIcons.Upload,
                        title = "Unggah masakan & resep",
                        subtitle = "Foto, bahan, langkah, dan perkiraan biaya."
                    )
                    HorizontalDivider(color = Neutral100)
                    CreatorBenefitRow(
                        icon = PangoraIcons.Users,
                        title = "Punya pengikut",
                        subtitle = "Resep barumu muncul di beranda pengikut."
                    )
                    HorizontalDivider(color = Neutral100)
                    CreatorBenefitRow(
                        icon = PangoraIcons.ChartColumn,
                        title = "Lihat statistik",
                        subtitle = "Pantau resep yang dilihat, disimpan, dan dimasak ulang."
                    )
                }
            }

            PangoraCheckboxRow(
                checked = agreed,
                onCheckedChange = { agreed = it },
                text = "Saya setuju dengan Panduan Komunitas Pangora."
            )
            Spacer(Modifier.height(PangoraSpace.Sm))
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Mulai Jadi Kreator",
                enabled = agreed && !isBusy,
                onClick = onStartCreatorClick
            )
        }
    }
}

@Composable
private fun CreatorBenefitRow(@DrawableRes icon: Int, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Primary50),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(icon, contentDescription = null, tint = Primary600, size = 20.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
        }
    }
}
