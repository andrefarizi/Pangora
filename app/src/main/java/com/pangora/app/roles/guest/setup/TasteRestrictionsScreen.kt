package com.pangora.app.roles.guest.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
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

/** Figma 3.3 Selera & Pantangan */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasteRestrictionsScreen(
    selectedRestrictions: Set<String>,
    selectedAllergies: Set<String>,
    spiceLevel: String,
    onToggleRestriction: (String) -> Unit,
    onToggleAllergy: (String) -> Unit,
    onSpiceLevelChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val restrictions = listOf("Halal", "Vegetarian", "Tanpa seafood", "Tanpa santan")
    val allergies = listOf("Udang", "Kacang", "Susu", "Telur", "Gluten", "Tidak ada")
    val spiceLevels = listOf("Tidak pedas", "Sedang", "Pedas")
    val spiceIndex = spiceLevels.indexOf(spiceLevel).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Langkah 3 dari 4",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    text = "Lewati",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable(onClick = onNextClick)
                )
            }
        )
        // Full-width 4-segment progress bar (3 filled) matching Figma 3.3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(PangoraRadius.ShapePill)
                        .background(if (idx < 3) Primary600 else Neutral200)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Spacer(Modifier.height(PangoraSpace.Xs))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ada makanan yang kamu hindari?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Neutral900
                )
                Text(
                    text = "Menu berisi bahan ini tidak akan kami sarankan. Bisa diubah nanti di Profil.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500
                )
            }

            // Card 1: Pantangan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    Text(
                        "Pantangan",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Text(
                        "Aturan makan yang kamu ikuti",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        restrictions.forEach { item ->
                            PangoraChip(
                                text = item,
                                selected = item in selectedRestrictions,
                                onClick = { onToggleRestriction(item) }
                            )
                        }
                    }
                }
            }

            // Card 2: Alergi
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    Text(
                        "Alergi",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Text(
                        "Bahan yang membuatmu tidak nyaman",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allergies.forEach { item ->
                            PangoraChip(
                                text = item,
                                selected = item in selectedAllergies,
                                onClick = { onToggleAllergy(item) }
                            )
                        }
                    }
                }
            }

            // Card 3: Tingkat pedas (Segmented Control)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    Text(
                        "Tingkat pedas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Spacer(Modifier.height(PangoraSpace.Sm))
                    PangoraSegmentedControl(
                        options = spiceLevels,
                        selectedIndex = spiceIndex,
                        onOptionSelected = { idx -> onSpiceLevelChange(spiceLevels[idx]) }
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Sm))
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut", onClick = onNextClick)
        }
    }
}
