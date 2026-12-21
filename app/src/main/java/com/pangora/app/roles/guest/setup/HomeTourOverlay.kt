package com.pangora.app.roles.guest.setup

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
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.ShadowColorLarge

/**
 * Implements Figma frames:
 * - 3.7 Tur Beranda 1 (Kartu Budget)
 * - 3.8 Tur Beranda 2 (Scan Bahan)
 * - 3.9 Tur Beranda 3 (Rencana & Rekomendasi)
 */
@Composable
fun HomeTourOverlay(
    step: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val (title, description, alignmentPaddingTop) = when (step) {
        0 -> Triple(
            "Pantau sisa budgetmu",
            "Kartu ini menghitung otomatis pengeluaran harianmu agar tidak kebablasan sampai akhir bulan.",
            190.dp
        )
        1 -> Triple(
            "Foto bahan di dapur",
            "Ketuk tombol Scan Bahan untuk mendeteksi isi kulkas dan langsung dapat ide resep hemat.",
            360.dp
        )
        else -> Triple(
            "Menu sesuai budgetmu",
            "Rekomendasi harian, warung terdekat, dan resep kreator selalu disesuaikan dengan profilmu.",
            500.dp
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(enabled = true) {}
            .padding(horizontal = PangoraSpace.Lg)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = alignmentPaddingTop)
                .shadow(12.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorLarge),
            shape = PangoraRadius.ShapeXl,
            color = Neutral0
        ) {
            Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PangoraBadge("Tur ${step + 1} dari 3", BadgeTone.Green)
                    Text(
                        text = "Lewati",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral500,
                        modifier = Modifier.clickable(onClick = onSkip)
                    )
                }
                Spacer(Modifier.height(PangoraSpace.Sm))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Neutral900
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500
                )
                Spacer(Modifier.height(PangoraSpace.Md))
                PangoraPrimaryButton(
                    text = if (step >= 2) "Mulai pakai" else "Lanjut",
                    onClick = onNext,
                    height = 46.dp
                )
            }
        }
    }
}
