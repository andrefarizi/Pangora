package com.pangora.app.roles.user.mealplan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral300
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
        PangoraTopBar(
            title = "Daftar Belanja",
            onBackClick = onBackClick,
            trailing = {
                PangoraCircleIconButton(
                    icon = PangoraIcons.Share2,
                    contentDescription = "Bagikan daftar belanja",
                    onClick = onFinishShopping,
                    size = 38.dp
                )
            }
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estimasi belanja minggu ini", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        Text(
                            formatRupiah(totalEstimate),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Primary700
                        )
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

            if (items.isEmpty()) {
                item {
                    Text(
                        "Daftar belanja masih kosong. Isi rencana makanmu dulu, bahannya akan muncul di sini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500
                    )
                }
            }
            grouped.forEach { (category, groupItems) ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                        Surface(
                            shape = PangoraRadius.ShapeXl,
                            color = Neutral0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
                                groupItems.forEachIndexed { idx, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleItem(item.id) }
                                            .padding(vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                                    ) {
                                        // Circular checkbox matching Figma 10.8
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (item.isChecked) Primary600 else Neutral0)
                                                .border(
                                                    width = if (item.isChecked) 0.dp else 1.5.dp,
                                                    color = if (item.isChecked) Primary600 else Neutral300,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (item.isChecked) {
                                                PangoraIcon(
                                                    icon = PangoraIcons.Check,
                                                    contentDescription = "Sudah dibeli",
                                                    tint = Neutral0,
                                                    size = 14.dp
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                                ),
                                                color = if (item.isChecked) Neutral500 else Neutral900
                                            )
                                            Text(
                                                text = item.qty,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Neutral500
                                            )
                                        }
                                        Text(
                                            text = formatRupiah(item.estimatedPrice),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (item.isChecked) Neutral500 else Neutral900
                                        )
                                    }
                                    if (idx < groupItems.lastIndex) {
                                        HorizontalDivider(color = Neutral100)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Bagikan Daftar",
                leadingIcon = PangoraIcons.Share2,
                onClick = onFinishShopping
            )
        }
    }
}
