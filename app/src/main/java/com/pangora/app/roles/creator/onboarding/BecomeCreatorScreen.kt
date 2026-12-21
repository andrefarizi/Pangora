package com.pangora.app.roles.creator.onboarding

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600

/** Figma 12.1 Jadi Kreator */
@Composable
fun BecomeCreatorScreen(
    onBackClick: () -> Unit,
    onStartCreatorClick: () -> Unit
) {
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
            Spacer(Modifier.height(PangoraSpace.Xs))
            Box(
                modifier = Modifier.size(104.dp).clip(CircleShape).background(Primary100),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, tint = Primary600, modifier = Modifier.size(50.dp))
            }
            Text("Bagikan resep hematmu", style = MaterialTheme.typography.headlineMedium, color = Neutral900, textAlign = TextAlign.Center)
            Text(
                "Unggah masakan dan resep andalanmu, lalu bantu pengguna lain makan enak sesuai budget.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                textAlign = TextAlign.Center
            )

            CreatorBenefitCard(Icons.Rounded.MenuBook, "Unggah masakan & resep", "Foto, bahan, langkah, dan perkiraan biaya.")
            CreatorBenefitCard(Icons.Rounded.Group, "Punya pengikut", "Resep barumu muncul di beranda pengikut.")
            CreatorBenefitCard(Icons.Rounded.BarChart, "Lihat statistik", "Pantau resep yang dilihat, disimpan, dan dimasak ulang.")

            PangoraInfoBanner(
                text = "Setiap resep publik ditinjau tim Pangora kurang dari 24 jam untuk memastikan estimasi harga akurat."
            )
            Spacer(Modifier.height(PangoraSpace.Sm))
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Mulai Jadi Kreator", onClick = onStartCreatorClick)
        }
    }
}

@Composable
private fun CreatorBenefitCard(icon: ImageVector, title: String, subtitle: String) {
    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(PangoraRadius.ShapeMd).background(Primary50),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Primary600)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
            }
        }
    }
}
