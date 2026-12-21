package com.pangora.app.roles.guest.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraStepIndicator
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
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
    val restrictions = listOf("Halal", "Vegetarian", "Vegan", "Rendah Gula", "Rendah Garam", "Tanpa Gorengan")
    val allergies = listOf("Kacang", "Seafood", "Telur", "Susu", "Gluten", "Tidak ada")
    val spiceLevels = listOf("Tidak pedas", "Sedang", "Pedas", "Super pedas")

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
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 2)
            Spacer(Modifier.height(PangoraSpace.Lg))

            Text(
                text = "Ada makanan yang kamu hindari?",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Menu berisi bahan ini tidak akan kami sarankan. Bisa diubah nanti di Profil.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Xl))

            Text("Pantangan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text("Aturan makan yang kamu ikuti", style = MaterialTheme.typography.bodySmall, color = Neutral500)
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

            Spacer(Modifier.height(PangoraSpace.Xl))
            Text("Alergi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text("Bahan yang membuatmu tidak nyaman", style = MaterialTheme.typography.bodySmall, color = Neutral500)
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

            Spacer(Modifier.height(PangoraSpace.Xl))
            Text("Tingkat pedas", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Spacer(Modifier.height(PangoraSpace.Sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spiceLevels.forEach { level ->
                    PangoraChip(
                        text = level,
                        selected = spiceLevel == level,
                        onClick = { onSpiceLevelChange(level) }
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut", onClick = onNextClick)
        }
    }
}
