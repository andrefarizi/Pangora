package com.pangora.app.roles.user.mealplan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraCheckboxRow
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.ShoppingItem

/** Figma 10.8 Daftar Belanja */
@Composable
fun ShoppingListScreen(
    items: List<ShoppingItem>,
    onToggleItem: (String) -> Unit,
    onBackClick: () -> Unit,
    onFinishShopping: () -> Unit
) {
    val totalEstimate = items.sumOf { it.estimatedPrice }
    val checkedCount = items.count { it.isChecked }
    val grouped = items.groupBy { it.category }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Daftar Belanja", onBackClick = onBackClick)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Estimasi belanja minggu ini", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        Text(formatRupiah(totalEstimate), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
                        LinearProgressIndicator(
                            progress = { if (items.isNotEmpty()) checkedCount.toFloat() / items.size.toFloat() else 0f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
                            color = Primary600,
                            trackColor = Neutral100,
                            strokeCap = StrokeCap.Round
                        )
                        Text("$checkedCount dari ${items.size} bahan sudah dibeli", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                }
            }
            grouped.forEach { (category, groupItems) ->
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(category, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                }
                items(groupItems, key = { it.id }) { item ->
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(PangoraSpace.Md)) {
                            Box(modifier = Modifier.weight(1f)) {
                                PangoraCheckboxRow(
                                    checked = item.isChecked,
                                    onCheckedChange = { onToggleItem(item.id) },
                                    text = "${item.name} · ${item.qty}"
                                )
                            }
                            Text(
                                text = formatRupiah(item.estimatedPrice),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (item.isChecked) Neutral500 else Primary700
                            )
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Selesai Belanja", onClick = onFinishShopping)
        }
    }
}
