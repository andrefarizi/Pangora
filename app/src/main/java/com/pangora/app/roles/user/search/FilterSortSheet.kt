package com.pangora.app.roles.user.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700

/** Figma 5.3 Filter & Urutkan */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSortSheet(
    onDismiss: () -> Unit,
    onApply: (String, String, String) -> Unit
) {
    var sort by remember { mutableStateOf("Paling pas budget") }
    var mode by remember { mutableStateOf("Semua") }
    var maxPrice by remember { mutableStateOf("≤ Rp15rb") }

    val sortOptions = listOf("Paling pas budget", "Termurah", "Terdekat", "Rating tertinggi")
    val modeOptions = listOf("Semua", "Beli Jadi", "Masak Sendiri")
    val priceOptions = listOf("≤ Rp10rb", "≤ Rp15rb", "≤ Rp25rb", "Semua harga")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Neutral0,
        shape = PangoraRadius.ShapeXl
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg)
                .padding(bottom = PangoraSpace.Xl),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter & Urutkan", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable {
                        sort = "Paling pas budget"
                        mode = "Semua"
                        maxPrice = "≤ Rp15rb"
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Urutkan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortOptions.forEach { opt ->
                        PangoraChip(opt, selected = sort == opt, onClick = { sort = opt })
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mode makan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    modeOptions.forEach { opt ->
                        PangoraChip(opt, selected = mode == opt, onClick = { mode = opt })
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Rentang harga", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    priceOptions.forEach { opt ->
                        PangoraChip(opt, selected = maxPrice == opt, onClick = { maxPrice = opt })
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            PangoraPrimaryButton(
                text = "Terapkan Filter",
                onClick = { onApply(sort, mode, maxPrice) }
            )
        }
    }
}
