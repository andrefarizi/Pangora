package com.pangora.app.roles.user.scan

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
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
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.IngredientItem

/**
 * Implements Figma frames:
 * - 8.5 Periksa Bahan
 * - 8.5b Periksa Bahan · Ditambah
 * - 8.14 Tambah Bahan Manual (ModalBottomSheet)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReviewIngredientsScreen(
    ingredients: List<IngredientItem>,
    onRemoveIngredient: (String) -> Unit,
    onAddManualIngredient: (String, String) -> Unit,
    onBackClick: () -> Unit,
    onFindRecipesClick: () -> Unit
) {
    var showAddSheet by remember { mutableStateOf(false) }
    val manualCount = ingredients.count { it.isManual }
    val photoCount = ingredients.size - manualCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Periksa Bahan", onBackClick = onBackClick)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Text(
                    text = if (ingredients.isEmpty()) {
                        "Belum ada bahan"
                    } else if (photoCount == 0) {
                        "$manualCount bahan ditambah manual"
                    } else if (manualCount > 0) {
                        "$photoCount dari foto + $manualCount ditambah manual"
                    } else {
                        "${ingredients.size} bahan terbaca dari fotomu"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Neutral900
                )
                Text(
                    text = if (ingredients.isEmpty()) "Tambahkan bahan yang ada di dapurmu, lalu cari resepnya." else "Cek jumlahnya dan hapus yang salah sebelum mencari resep.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500
                )
                Spacer(Modifier.height(PangoraSpace.Sm))
            }

            items(ingredients, key = { it.id }) { ing ->
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    ing.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Neutral900
                                )
                                PangoraBadge(
                                    text = if (ing.isManual) "Manual" else "Yakin ${ing.confidencePercent}%",
                                    tone = if (ing.isManual) BadgeTone.Yellow else BadgeTone.Green
                                )
                            }
                            Text(ing.amount, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                        IconButton(onClick = { onRemoveIngredient(ing.id) }) {
                            PangoraIcon(PangoraIcons.Trash2, contentDescription = "Hapus", tint = SemanticError, size = 20.dp)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(PangoraSpace.Xs))
                PangoraOutlinedButton(
                    text = "Tambah Bahan Manual",
                    leadingIcon = PangoraIcons.Plus,
                    onClick = { showAddSheet = true }
                )
            }
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Cari Resep (${ingredients.size} bahan)",
                enabled = ingredients.isNotEmpty(),
                onClick = onFindRecipesClick
            )
        }
    }

    if (showAddSheet) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("") }
        val quickPicks = listOf("Kangkung", "Tahu", "Wortel", "Cabai merah", "Bawang putih", "Kecap manis")

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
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
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah Bahan Manual", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                PangoraTextField(value = name, onValueChange = { name = it }, label = "Nama bahan", placeholder = "Contoh: Kangkung")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickPicks.forEach { pick ->
                        PangoraChip(pick, selected = name == pick, onClick = { name = pick })
                    }
                }
                PangoraTextField(value = qty, onValueChange = { qty = it }, label = "Jumlah / takaran", placeholder = "1 ikat")
                PangoraPrimaryButton(
                    text = "Simpan Bahan",
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddManualIngredient(name.trim(), qty.ifBlank { "secukupnya" })
                        showAddSheet = false
                    }
                )
            }
        }
    }
}
