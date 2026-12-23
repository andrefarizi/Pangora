package com.pangora.app.roles.user.scan

import com.pangora.app.core.designsystem.components.PangoraTextButton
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
import com.pangora.app.core.designsystem.components.PangoraConfirmDialog
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700

/**
 * Implements Figma frames:
 * - 8.1 Cara Scan Bahan
 * - 8.2 Izin Kamera (dialog before launching camera)
 */
@Composable
fun ScanGuideScreen(
    onBackClick: () -> Unit,
    onCameraAllowed: () -> Unit,
    onAddManualClick: () -> Unit
) {
    var showPermissionDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Cara Scan Bahan", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Contoh foto yang mudah dibaca",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    Image(
                        painter = painterResource(id = R.drawable.img_onboarding_kangkung),
                        contentDescription = "Contoh bahan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(PangoraRadius.ShapeLg)
                            .background(Primary100.copy(alpha = 0.4f)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Text(
                "3 tips biar bahan terbaca",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
            ScanTipCard("1", "Cari tempat terang", "Dekat jendela atau lampu. Hindari bayangan di atas bahan.")
            ScanTipCard("2", "Jajarkan bahan", "Letakkan berdampingan, jangan ditumpuk atau masih di kantong.")
            ScanTipCard("3", "Jarak sekitar 30 cm", "Pastikan semua bahan masuk ke bingkai hijau, lalu tahan 2 detik.")
            Spacer(Modifier.height(PangoraSpace.Md))
        }
        Column(
            modifier = Modifier.padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PangoraPrimaryButton(
                text = "Mulai Scan",
                leadingIcon = PangoraIcons.Camera,
                onClick = { showPermissionDialog = true }
            )
            PangoraTextButton(text = "Tulis bahan tanpa kamera", onClick = onAddManualClick)
        }
    }

    if (showPermissionDialog) {
        PangoraConfirmDialog(
            title = "Izinkan akses kamera",
            message = "Pangora memerlukan kamera untuk mengenali bahan masakan di dapurmu. Foto dikirim ke layanan AI Google Gemini untuk dibaca, jadi pastikan hanya bahan makanan yang terlihat.",
            confirmText = "Izinkan Kamera",
            dismissText = "Nanti Saja",
            onConfirm = {
                showPermissionDialog = false
                onCameraAllowed()
            },
            onDismiss = { showPermissionDialog = false }
        )
    }
}

@Composable
private fun ScanTipCard(number: String, title: String, subtitle: String) {
    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Primary600),
                contentAlignment = Alignment.Center
            ) {
                Text(number, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral0)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
            }
        }
    }
}
