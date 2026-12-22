package com.pangora.app.roles.guest.setup

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.pangora.app.core.designsystem.components.PangoraDropdownField
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraStepIndicator
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.ProfileType

/** Figma 3.1 Pilih Profil */
@Composable
fun SelectProfileScreen(
    selectedType: ProfileType,
    livingPlace: String,
    onSelectType: (ProfileType) -> Unit,
    onLivingPlaceChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val places = listOf("Kos / asrama", "Kontrakan", "Rumah bersama keluarga", "Apartemen")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Langkah 1 dari 4", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 0)
            Spacer(Modifier.height(PangoraSpace.Lg))

            Text(
                text = "Kamu makan sebagai siapa?",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Rekomendasi menu dan porsi akan menyesuaikan profilmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Xl))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                ProfileTypeCard(
                    title = "Anak Kos",
                    subtitle = "Tinggal sendiri,\nbudget ketat",
                    imageRes = R.drawable.img_profile_anak_kos,
                    selected = selectedType == ProfileType.ANAK_KOS,
                    onClick = { onSelectType(ProfileType.ANAK_KOS) },
                    modifier = Modifier.weight(1f)
                )
                ProfileTypeCard(
                    title = "Keluarga",
                    subtitle = "Ikut mengatur menu rumah",
                    imageRes = R.drawable.img_profile_keluarga,
                    selected = selectedType == ProfileType.KELUARGA,
                    onClick = { onSelectType(ProfileType.KELUARGA) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(PangoraSpace.Xl))

            Box {
                PangoraDropdownField(
                    label = "Tempat tinggal",
                    value = livingPlace,
                    onClick = { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Neutral0)
                ) {
                    places.forEach { place ->
                        DropdownMenuItem(
                            text = { Text(place, style = MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                onLivingPlaceChange(place)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(PangoraSpace.Lg))
            PangoraInfoBanner(
                text = "Tenang, profil bisa kamu ganti kapan saja lewat menu Profil.",
                icon = PangoraIcons.Leaf
            )
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut", onClick = onNextClick)
        }
    }
}

@Composable
private fun ProfileTypeCard(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(PangoraRadius.ShapeXl)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Primary600 else Neutral200,
                shape = PangoraRadius.ShapeXl
            )
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeXl,
        color = Neutral0
    ) {
        Column(
            modifier = Modifier.padding(PangoraSpace.Sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(PangoraRadius.ShapeLg)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Primary600),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(
                            icon = PangoraIcons.Check,
                            contentDescription = null,
                            tint = Neutral0,
                            size = 16.dp
                        )
                    }
                }
            }
            Spacer(Modifier.height(PangoraSpace.Sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Primary700 else Neutral900
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
