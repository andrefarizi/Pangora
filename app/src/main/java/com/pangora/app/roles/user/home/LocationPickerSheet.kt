package com.pangora.app.roles.user.home

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import com.pangora.app.core.util.rememberLocationPermissionRequest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.SavedAddress

/** Figma 4.3 Pilih Lokasi */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
    addresses: List<SavedAddress>,
    activeAddressLabel: String,
    onSelectAddress: (SavedAddress) -> Unit,
    onUseCurrentGps: (granted: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val requestGps = rememberLocationPermissionRequest(onUseCurrentGps)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Neutral0,
        shape = PangoraRadius.ShapeXl
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg)
                .padding(bottom = PangoraSpace.Xl),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Text(
                text = "Pilih lokasi makanmu",
                style = MaterialTheme.typography.titleLarge,
                color = Neutral900
            )
            Text(
                text = "Rekomendasi warung dan estimasi harga akan mengikuti lokasi ini.",
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500
            )
            Spacer(Modifier.height(4.dp))

            addresses.forEach { addr ->
                val selected = addr.isSelected || addr.title == activeAddressLabel
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PangoraRadius.ShapeLg)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Primary600 else Neutral100,
                            shape = PangoraRadius.ShapeLg
                        )
                        .clickable { onSelectAddress(addr) },
                    shape = PangoraRadius.ShapeLg,
                    color = if (selected) Primary50 else Neutral0
                ) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (selected) Primary600 else Neutral100),
                            contentAlignment = Alignment.Center
                        ) {
                            PangoraIcon(
                                icon = PangoraIcons.MapPin,
                                contentDescription = null,
                                tint = if (selected) Neutral0 else Neutral500,
                                size = 20.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = addr.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Primary700 else Neutral900
                            )
                            Text(
                                text = addr.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Neutral500
                            )
                        }
                        if (selected) {
                            PangoraIcon(
                                icon = PangoraIcons.CircleCheck,
                                contentDescription = null,
                                tint = Primary600,
                                size = 22.dp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            PangoraOutlinedButton(
                text = "Gunakan Lokasi Saat Ini (GPS)",
                leadingIcon = PangoraIcons.LocateFixed,
                onClick = requestGps
            )
        }
    }
}
