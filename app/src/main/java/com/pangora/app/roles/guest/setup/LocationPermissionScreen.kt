package com.pangora.app.roles.guest.setup

import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.util.rememberLocationPermissionRequest
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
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
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

/**
 * Implements Figma frames:
 * - 3.5 Izin Lokasi
 * - 3.5b Isi Alamat Manual
 */
@Composable
fun LocationPermissionScreen(
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onUseGps: () -> Unit,
    onManualAddress: (label: String, detail: String) -> Unit
) {
    var showManualForm by rememberSaveable { mutableStateOf(false) }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    var street by rememberSaveable { mutableStateOf("") }
    var district by rememberSaveable { mutableStateOf("") }
    var landmark by rememberSaveable { mutableStateOf("") }
    val requestLocation = rememberLocationPermissionRequest { granted ->
        permissionDenied = !granted
        if (granted) onUseGps() else showManualForm = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        PangoraTopBar(
            title = if (showManualForm) "Isi Alamat Manual" else "",
            onBackClick = {
                if (showManualForm) showManualForm = false else onBackClick()
            }
        )

        if (!showManualForm) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PangoraSpace.Lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(PangoraSpace.Sm))
                // Map preview matching Figma 3.5 using real Figma base map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(PangoraRadius.ShapeXl),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_peta_dasar),
                        contentDescription = "Pratinjau peta sekitar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Green location halo + dot
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Primary600.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Neutral0),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Primary600)
                            )
                        }
                    }
                    // Floating price pins matching Figma 3.5 (4 white pills)
                    MapPricePin("Rp15rb", Modifier.align(Alignment.TopStart).offset(x = 46.dp, y = 32.dp))
                    MapPricePin("Rp15rb", Modifier.align(Alignment.TopEnd).offset(x = (-22).dp, y = 52.dp))
                    MapPricePin("Rp15rb", Modifier.align(Alignment.BottomStart).offset(x = 92.dp, y = (-36).dp))
                    MapPricePin("Rp15rb", Modifier.align(Alignment.BottomEnd).offset(x = (-14).dp, y = (-16).dp))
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
                Spacer(Modifier.height(PangoraSpace.Lg))

                Surface(
                    shape = PangoraRadius.ShapeXl,
                    color = Neutral0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorSmall)
                ) {
                    Column(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                    ) {
                        BenefitRow(PangoraIcons.Store, "Warung terdekat", "Lihat jarak, jam buka, dan menu murah")
                        BenefitRow(PangoraIcons.Receipt, "Harga sesuai daerah", "Estimasi harga mengikuti lokasimu")
                        BenefitRow(PangoraIcons.Navigation, "Rute ke warung", "Petunjuk jalan kaki atau naik motor")
                    }
                }

                Spacer(Modifier.height(PangoraSpace.Md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PangoraIcon(PangoraIcons.Lock, contentDescription = null, tint = Neutral500, size = 14.dp)
                    Text(
                        text = "Lokasimu tidak dibagikan ke pengguna lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                }
                Spacer(Modifier.height(PangoraSpace.Md))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
            ) {
                PangoraPrimaryButton(
                    text = if (isBusy) "Mencari lokasimu…" else "Izinkan Lokasi",
                    enabled = !isBusy,
                    onClick = requestLocation
                )
                Text(
                    text = "Isi alamat manual",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier
                        .clip(PangoraRadius.ShapePill)
                        .clickable { showManualForm = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                if (permissionDenied) {
                    PangoraInfoBanner(text = "Izin lokasi belum diberikan. Kamu tetap bisa mengisi alamat di sini.")
                }
                Text(
                    text = "Masukkan alamat kos, rumah, atau kampusmu agar rekomendasi warung dan harga tetap akurat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500
                )
                PangoraTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = "Nama jalan / alamat lengkap",
                    placeholder = "Jl. Melati No. 14",
                    leadingIcon = PangoraIcons.MapPin
                )
                PangoraTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = "Kecamatan / area",
                    placeholder = "Contoh: Medan Baru, Medan"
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
                    text = if (isBusy) "Menyimpan…" else "Simpan Alamat",
                    enabled = street.isNotBlank() && !isBusy,
                    onClick = {
                        onManualAddress(
                            landmark.trim().ifBlank { street.trim() },
                            listOf(street, district).map { it.trim() }.filter { it.isNotBlank() }.joinToString(", ")
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun MapPricePin(label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Surface(
            modifier = Modifier.shadow(4.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorSmall),
            shape = PangoraRadius.ShapePill,
            color = Neutral0
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Neutral900)
        )
    }
}

@Composable
private fun BenefitRow(@DrawableRes icon: Int, title: String, subtitle: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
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
