package com.pangora.app.roles.guest.setup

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextField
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

/**
 * Implements Figma frames:
 * - 3.5 Izin Lokasi
 * - 3.5b Isi Alamat Manual
 */
@Composable
fun LocationPermissionScreen(
    initialAddress: String,
    onBackClick: () -> Unit,
    onLocationConfirmed: (String, String) -> Unit
) {
    var showManualForm by remember { mutableStateOf(false) }
    var street by remember { mutableStateOf("Jl. Melati No. 14") }
    var district by remember { mutableStateOf("Sekitar Kampus · Taman Kota") }
    var landmark by remember { mutableStateOf(initialAddress.ifBlank { "Kos Raka, depan Minimarket" }) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = if (showManualForm) "Isi Alamat Manual" else "Izin Lokasi",
            onBackClick = {
                if (showManualForm) showManualForm = false else onBackClick()
            }
        )

        if (!showManualForm) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = PangoraSpace.Lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(PangoraSpace.Lg))
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(Primary100),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Primary600,
                        modifier = Modifier.size(56.dp)
                    )
                }
                Spacer(Modifier.height(PangoraSpace.Lg))
                Text(
                    text = "Izinkan akses lokasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Neutral900,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Lokasi dipakai untuk mencari warung dan harga makanan di sekitarmu. Tanpa lokasi, kamu tetap bisa memakai fitur lain.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(PangoraSpace.Xl))

                Surface(
                    shape = PangoraRadius.ShapeLg,
                    color = Neutral0,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                    ) {
                        BenefitRow(Icons.Rounded.Storefront, "Warung terdekat", "Lihat jarak, jam buka, dan menu murah")
                        BenefitRow(Icons.Rounded.Payments, "Harga sesuai daerah", "Estimasi harga mengikuti lokasimu")
                        BenefitRow(Icons.Rounded.DirectionsWalk, "Rute ke warung", "Petunjuk jalan kaki atau naik motor")
                    }
                }
            }

            Column(
                modifier = Modifier.padding(PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
            ) {
                PangoraPrimaryButton(
                    text = "Izinkan Lokasi",
                    onClick = { onLocationConfirmed("Kos Raka, Jl. Melati", "Jl. Melati No. 14 · 8 warung hemat sekitar") }
                )
                PangoraOutlinedButton(
                    text = "Isi alamat manual",
                    onClick = { showManualForm = true }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text(
                    text = "Masukkan alamat kos, rumah, atau kampusmu agar rekomendasi warung dan harga tetap akurat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500
                )
                PangoraTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = "Nama jalan / alamat lengkap",
                    placeholder = "Jl. Melati No. 14"
                )
                PangoraTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = "Kecamatan / area",
                    placeholder = "Sekitar Kampus"
                )
                PangoraTextField(
                    value = landmark,
                    onValueChange = { landmark = it },
                    label = "Patokan (opsional)",
                    placeholder = "Depan Minimarket"
                )
            }
            Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
                PangoraPrimaryButton(
                    text = "Simpan Alamat",
                    enabled = street.isNotBlank(),
                    onClick = {
                        onLocationConfirmed(
                            landmark.ifBlank { street },
                            "$street · $district"
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun BenefitRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(PangoraRadius.ShapeMd)
                .background(Primary50),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Primary600, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
        }
    }
}
