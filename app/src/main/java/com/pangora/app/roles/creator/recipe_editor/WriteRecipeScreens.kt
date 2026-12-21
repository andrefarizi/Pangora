package com.pangora.app.roles.creator.recipe_editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraStepIndicator
import com.pangora.app.core.designsystem.components.PangoraStepper
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.components.PangoraUploadBox
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.IngredientItem

/** Figma 12.3 Tulis Resep – Info */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WriteRecipeInfoScreen(
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onNextClick: (title: String, duration: Int) -> Unit
) {
    var title by remember { mutableStateOf("Tumis Bayam Tempe + Telur Dadar") }
    var story by remember { mutableStateOf("Resep andalan akhir bulan yang super gampang dan bergizi.") }
    var category by remember { mutableStateOf("Hemat") }
    var difficulty by remember { mutableStateOf("Mudah") }
    var durationText by remember { mutableStateOf("20") }
    var hasPhoto by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Tulis Resep (1/4)",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    "Simpan draf",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable(onClick = onSaveDraftClick)
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 0)
            PangoraUploadBox(
                label = "Foto utama masakan",
                subtitle = "Foto terang dan jelas",
                previewImage = if (hasPhoto) R.drawable.img_menu_tumis_bayam_tempe_telur else null,
                onClick = { hasPhoto = !hasPhoto }
            )
            PangoraTextField(value = title, onValueChange = { title = it }, label = "Judul resep", placeholder = "Contoh: Cah Kangkung Bawang")
            PangoraTextField(value = story, onValueChange = { story = it }, label = "Cerita singkat", singleLine = false, minLines = 3)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Hemat", "Tinggi Protein", "Sayur", "Sarapan").forEach { c ->
                        PangoraChip(c, category == c, { category = c })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                PangoraTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { c -> c.isDigit() } },
                    label = "Waktu masak (mnt)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tingkat", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Mudah", "Sedang").forEach { d ->
                            PangoraChip(d, difficulty == d, { difficulty = d })
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Lanjut ke Bahan",
                onClick = { onNextClick(title.ifBlank { "Resep Baru" }, durationText.toIntOrNull() ?: 20) }
            )
        }
    }
}

/**
 * Implements Figma frames:
 * - 12.4 Tulis Resep – Bahan
 * - 12.4s Sheet · Tambah Bahan
 * - 12.4k Sheet · Tambah Kelompok
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteRecipeIngredientsScreen(
    onBackClick: () -> Unit,
    onNextClick: (totalCost: Int, portions: Int) -> Unit
) {
    var portions by remember { mutableIntStateOf(2) }
    val groups = remember { mutableStateListOf("Bahan utama", "Bumbu") }
    val ingredients = remember {
        mutableStateListOf(
            IngredientItem("wi1", "Bayam segar", "1 ikat", 3_000, "Bahan utama"),
            IngredientItem("wi2", "Tempe", "1/2 papan", 3_000, "Bahan utama"),
            IngredientItem("wi3", "Telur ayam", "2 butir", 5_000, "Bahan utama"),
            IngredientItem("wi4", "Bawang & cabai", "secukupnya", 2_000, "Bumbu")
        )
    }
    var showAddIngredient by remember { mutableStateOf(false) }
    var showAddGroup by remember { mutableStateOf(false) }
    val totalCost = ingredients.sumOf { it.estimatedPrice }
    val costPerPortion = if (portions > 0) totalCost / portions else totalCost

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Tulis Resep (2/4)", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bahan untuk", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                PangoraStepper(value = portions, onValueChange = { portions = it })
            }

            groups.forEach { groupName ->
                val groupItems = ingredients.filter { it.group == groupName }
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(groupName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        groupItems.forEach { ing ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ing.name, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                                    Text("${ing.amount} · ${formatRupiah(ing.estimatedPrice)}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                }
                                IconButton(onClick = { ingredients.remove(ing) }) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = SemanticError, modifier = Modifier.size(18.dp))
                                }
                            }
                            HorizontalDivider(color = Neutral100)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                PangoraOutlinedButton(
                    text = "Tambah Bahan",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = { showAddIngredient = true },
                    modifier = Modifier.weight(1f)
                )
                PangoraOutlinedButton(
                    text = "Tambah Kelompok",
                    onClick = { showAddGroup = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(shape = PangoraRadius.ShapeXl, color = Primary50, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total belanja", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                        Text(formatRupiah(totalCost), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Perkiraan per porsi", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                        Text(formatRupiah(costPerPortion, approx = true), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
                    }
                    if (costPerPortion <= 10_000) {
                        PangoraBadge("Masuk kategori di bawah Rp10rb", BadgeTone.Green)
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut ke Langkah", onClick = { onNextClick(totalCost, portions) })
        }
    }

    // 12.4s Sheet · Tambah Bahan
    if (showAddIngredient) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("2000") }
        ModalBottomSheet(onDismissRequest = { showAddIngredient = false }, containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Xl),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah bahan", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Isi nama bahan, takaran, dan perkiraan harganya.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(name, { name = it }, label = "Nama bahan", placeholder = "Contoh: Tahu putih")
                PangoraTextField(qty, { qty = it }, label = "Takaran", placeholder = "Contoh: 2 potong")
                PangoraTextField(price, { price = it.filter { c -> c.isDigit() } }, label = "Perkiraan harga", prefix = "Rp ", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PangoraPrimaryButton(
                    text = "Simpan Bahan",
                    enabled = name.isNotBlank(),
                    onClick = {
                        ingredients.add(IngredientItem("wi_${ingredients.size + 1}", name.trim(), qty.ifBlank { "secukupnya" }, price.toIntOrNull() ?: 2000, groups.first()))
                        showAddIngredient = false
                    }
                )
            }
        }
    }

    // 12.4k Sheet · Tambah Kelompok
    if (showAddGroup) {
        var groupName by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddGroup = false }, containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Xl),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah kelompok bahan", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Pisahkan bahan per kelompok supaya resep lebih mudah diikuti.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(groupName, { groupName = it }, label = "Nama kelompok", placeholder = "Contoh: Bahan sambal")
                PangoraPrimaryButton(
                    text = "Tambah Kelompok",
                    enabled = groupName.isNotBlank(),
                    onClick = {
                        groups.add(groupName.trim())
                        showAddGroup = false
                    }
                )
            }
        }
    }
}

/**
 * Implements Figma frames:
 * - 12.5 Tulis Resep – Langkah
 * - 12.5s Sheet · Tambah Langkah
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteRecipeStepsScreen(
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val steps = remember {
        mutableStateListOf(
            "Potong tempe dadu dan siangi bayam segar.",
            "Goreng tempe sampai kecokelatan lalu tiriskan.",
            "Tumis bawang, masukkan bayam, tempe, dan kecap manis."
        )
    }
    var showAddStep by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Tulis Resep (3/4)",
            onBackClick = onBackClick,
            trailing = {
                Text(
                    "Simpan draf",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Primary700,
                    modifier = Modifier.clickable(onClick = onSaveDraftClick)
                )
            }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 2)
            Spacer(Modifier.height(PangoraSpace.Xs))
            steps.forEachIndexed { idx, txt ->
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(Primary600),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral0)
                        }
                        Text(txt, style = MaterialTheme.typography.bodyMedium, color = Neutral900, modifier = Modifier.weight(1f))
                        if (steps.size > 1) {
                            IconButton(onClick = { steps.removeAt(idx) }) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = SemanticError, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            PangoraOutlinedButton(
                text = "Tambah Langkah",
                leadingIcon = Icons.Rounded.Add,
                onClick = { showAddStep = true }
            )
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Pratinjau Resep", onClick = onNextClick)
        }
    }

    // 12.5s Sheet · Tambah Langkah
    if (showAddStep) {
        var newStep by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddStep = false }, containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Xl),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah langkah ${steps.size + 1}", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Tulis satu langkah singkat. Kamu bisa menambahkan foto setelah disimpan.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(newStep, { newStep = it }, placeholder = "Contoh: Sajikan hangat bersama nasi putih", singleLine = false, minLines = 3)
                PangoraPrimaryButton(
                    text = "Simpan Langkah",
                    enabled = newStep.isNotBlank(),
                    onClick = {
                        steps.add(newStep.trim())
                        showAddStep = false
                    }
                )
            }
        }
    }
}

/** Figma 12.6 Pratinjau & Terbitkan */
@Composable
fun PreviewPublishRecipeScreen(
    draftTitle: String,
    draftDuration: Int,
    draftCostPerPortion: Int,
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onPublishClick: (isPublic: Boolean) -> Unit
) {
    var isPublic by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Pratinjau & Terbitkan", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 3)
            Text("Tampilan di beranda pengguna", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral500)
            PangoraMenuCard(
                title = draftTitle,
                priceFormatted = formatRupiah(draftCostPerPortion, approx = true),
                metaText = "$draftDuration mnt · Mudah · Oleh Raka Pratama",
                badgeText = "Hemat",
                badgeTone = BadgeTone.Green,
                imageRes = R.drawable.img_menu_tumis_bayam_tempe_telur,
                onClick = {}
            )

            Text("Visibilitas resep", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            VisibilityOption("Publik", "Semua pengguna Pangora bisa melihat dan memasak ulang.", isPublic) { isPublic = true }
            VisibilityOption("Privat", "Hanya kamu. Tersimpan di Resepku.", !isPublic) { isPublic = false }
        }
        Column(
            modifier = Modifier.padding(PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraPrimaryButton(text = if (isPublic) "Terbitkan Resep" else "Simpan Privat", onClick = { onPublishClick(isPublic) })
            PangoraOutlinedButton(text = "Simpan Draf", onClick = onSaveDraftClick)
        }
    }
}

@Composable
private fun VisibilityOption(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeLg)
            .border(if (selected) 2.dp else 1.dp, if (selected) Primary600 else Neutral200, PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = if (selected) Primary50 else Neutral0
    ) {
        Column(modifier = Modifier.padding(PangoraSpace.Md)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (selected) Primary700 else Neutral900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
        }
    }
}

/** Figma 12.7 Resep Dikirim */
@Composable
fun RecipeSubmittedScreen(
    onBackToDashboardClick: () -> Unit,
    onWriteAnotherClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(PangoraSpace.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(104.dp).clip(CircleShape).background(Primary100),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Primary600, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(PangoraSpace.Lg))
        Text("Resepmu sedang ditinjau", style = MaterialTheme.typography.headlineMedium, color = Neutral900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tim Pangora memeriksa foto, bahan, dan harganya dulu. Biasanya selesai kurang dari 24 jam.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.weight(1f))
        PangoraPrimaryButton(text = "Kembali ke Dasbor Kreator", onClick = onBackToDashboardClick)
        Spacer(Modifier.height(PangoraSpace.Xs))
        PangoraOutlinedButton(text = "Tulis Resep Lagi", onClick = onWriteAnotherClick)
    }
}
