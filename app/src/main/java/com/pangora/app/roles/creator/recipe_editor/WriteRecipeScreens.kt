package com.pangora.app.roles.creator.recipe_editor

import androidx.compose.material3.rememberModalBottomSheetState
import com.pangora.app.data.mapper.resolveDrawableKey
import com.pangora.app.data.mapper.drawableKeyForTitle
import com.pangora.app.core.model.DraftStep
import com.pangora.app.core.model.DraftIngredient
import com.pangora.app.core.model.RecipeDraft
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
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
    draft: RecipeDraft,
    isBusy: Boolean,
    onDraftChange: (RecipeDraft) -> Unit,
    onPickPhoto: () -> Unit,
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onNextClick: () -> Unit
) {
    // Teks disimpan lokal supaya kursor tidak melompat, lalu diteruskan ke draf di setiap ketikan.
    var title by remember { mutableStateOf(draft.title) }
    var story by remember { mutableStateOf(draft.story) }
    var durationText by remember { mutableStateOf(if (draft.durationMinutes > 0) draft.durationMinutes.toString() else "") }
    val duration = durationText.toIntOrNull() ?: 0
    val missing = when {
        title.trim().length < 2 -> "Isi judul resep dulu"
        duration !in 1..300 -> "Isi waktu masak 1–300 menit"
        else -> null
    }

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 0)
            PangoraUploadBox(
                label = "Foto utama masakan",
                subtitle = "Foto terang dan jelas",
                photoUrl = draft.photoUrl,
                onClick = onPickPhoto
            )
            PangoraTextField(value = title, onValueChange = {
                title = it.take(160)
                onDraftChange(draft.copy(title = title))
            }, label = "Judul resep", placeholder = "Contoh: Cah Kangkung Bawang")
            PangoraTextField(value = story, onValueChange = {
                story = it
                onDraftChange(draft.copy(story = it))
            }, label = "Cerita singkat", singleLine = false, minLines = 3)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Hemat", "Tinggi Protein", "Sayur", "Sarapan").forEach { c ->
                        PangoraChip(c, draft.category == c, { onDraftChange(draft.copy(category = c)) })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                PangoraTextField(
                    value = durationText,
                    onValueChange = {
                        durationText = it.filter { c -> c.isDigit() }.take(3)
                        onDraftChange(draft.copy(durationMinutes = durationText.toIntOrNull() ?: 0))
                    },
                    label = "Waktu masak (mnt)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tingkat", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Mudah", "Sedang").forEach { d ->
                            PangoraChip(d, draft.difficulty == d, { onDraftChange(draft.copy(difficulty = d)) })
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = missing ?: "Lanjut ke Bahan",
                enabled = missing == null && !isBusy,
                onClick = onNextClick
            )
        }
    }
}

/**
 * Implements Figma frames:
 * - 12.4 Tulis Resep – Bahan
 * - 12.4s Sheet · Tambah Bahan
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteRecipeIngredientsScreen(
    draft: RecipeDraft,
    onDraftChange: (RecipeDraft) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val portions = draft.portions
    val ingredients = draft.filledIngredients
    var showAddIngredient by remember { mutableStateOf(false) }
    val totalCost = draft.totalCost
    val costPerPortion = draft.costPerPortion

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
                .imePadding()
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
                PangoraStepper(value = portions, onValueChange = { onDraftChange(draft.copy(portions = it.coerceIn(1, 20))) })
            }

            if (ingredients.isEmpty()) {
                Text("Belum ada bahan. Tambahkan bahan pertama resepmu.", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
            } else {
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ingredients.forEachIndexed { idx, ing ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ing.name, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                                    Text("${ing.amount.ifBlank { "secukupnya" }} · ${formatRupiah(ing.price)}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                }
                                IconButton(onClick = { onDraftChange(draft.copy(ingredients = ingredients.filterIndexed { i, _ -> i != idx })) }) {
                                    PangoraIcon(PangoraIcons.Trash2, "Hapus ${ing.name}", tint = SemanticError, size = 18.dp)
                                }
                            }
                            if (idx < ingredients.lastIndex) HorizontalDivider(color = Neutral100)
                        }
                    }
                }
            }

            PangoraOutlinedButton(
                text = "Tambah Bahan",
                leadingIcon = PangoraIcons.Plus,
                onClick = { showAddIngredient = true }
            )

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
                    if (ingredients.isNotEmpty() && costPerPortion <= 10_000) {
                        PangoraBadge("Masuk kategori di bawah Rp10rb", BadgeTone.Green)
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = if (ingredients.isEmpty()) "Tambahkan bahan dulu" else "Lanjut ke Langkah",
                enabled = ingredients.isNotEmpty(),
                onClick = onNextClick
            )
        }
    }

    // 12.4s Sheet · Tambah Bahan
    if (showAddIngredient) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddIngredient = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah bahan", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Isi nama bahan, takaran, dan perkiraan harganya.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(name, { name = it }, label = "Nama bahan", placeholder = "Contoh: Tahu putih")
                PangoraTextField(qty, { qty = it }, label = "Takaran", placeholder = "Contoh: 2 potong")
                PangoraTextField(price, { price = it.filter { c -> c.isDigit() }.take(7) }, label = "Perkiraan harga", prefix = "Rp ", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PangoraPrimaryButton(
                    text = "Simpan Bahan",
                    enabled = name.isNotBlank(),
                    onClick = {
                        onDraftChange(draft.copy(ingredients = ingredients + DraftIngredient(name.trim(), qty.trim().ifBlank { "secukupnya" }, price.toIntOrNull() ?: 0)))
                        showAddIngredient = false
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
    draft: RecipeDraft,
    onDraftChange: (RecipeDraft) -> Unit,
    onBackClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val steps = draft.filledSteps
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 2)
            Spacer(Modifier.height(PangoraSpace.Xs))
            if (steps.isEmpty()) {
                Text("Belum ada langkah. Tulis langkah pertamanya.", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
            }
            steps.forEachIndexed { idx, step ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.instruction, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                            if (step.minutes > 0) Text("Timer ${step.minutes} menit", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        }
                        IconButton(onClick = { onDraftChange(draft.copy(steps = steps.filterIndexed { i, _ -> i != idx })) }) {
                            PangoraIcon(PangoraIcons.Trash2, "Hapus langkah ${idx + 1}", tint = SemanticError, size = 18.dp)
                        }
                    }
                }
            }
            PangoraOutlinedButton(
                text = "Tambah Langkah",
                leadingIcon = PangoraIcons.Plus,
                onClick = { showAddStep = true }
            )
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = if (steps.isEmpty()) "Tambahkan langkah dulu" else "Pratinjau Resep",
                enabled = steps.isNotEmpty(),
                onClick = onNextClick
            )
        }
    }

    // 12.5s Sheet · Tambah Langkah
    if (showAddStep) {
        var newStep by remember { mutableStateOf("") }
        var minutes by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddStep = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Tambah langkah ${steps.size + 1}", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Tulis satu langkah singkat. Isi menit kalau langkah ini perlu timer.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(newStep, { newStep = it }, placeholder = "Contoh: Sajikan hangat bersama nasi putih", singleLine = false, minLines = 3)
                PangoraTextField(minutes, { minutes = it.filter { c -> c.isDigit() }.take(3) }, label = "Durasi timer dalam menit (opsional)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PangoraPrimaryButton(
                    text = "Simpan Langkah",
                    enabled = newStep.isNotBlank(),
                    onClick = {
                        onDraftChange(draft.copy(steps = steps + DraftStep(newStep.trim(), minutes.toIntOrNull() ?: 0)))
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
    draft: RecipeDraft,
    authorName: String,
    isBusy: Boolean,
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
                title = draft.title,
                priceFormatted = formatRupiah(draft.costPerPortion, approx = true),
                metaText = "${draft.durationMinutes} mnt · ${draft.difficulty} · Oleh $authorName",
                badgeText = draft.category,
                badgeTone = BadgeTone.Green,
                imageRes = resolveDrawableKey(drawableKeyForTitle(draft.title)),
                photoUrl = draft.photoUrl,
                onClick = {}
            )
            Text(
                "${draft.portions} porsi · ${draft.filledIngredients.size} bahan · ${draft.filledSteps.size} langkah",
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500
            )

            Text("Visibilitas resep", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            VisibilityOption("Publik", "Semua pengguna Pangora bisa melihat dan memasak ulang.", isPublic) { isPublic = true }
            VisibilityOption("Privat", "Hanya kamu. Tersimpan di Resepku.", !isPublic) { isPublic = false }
        }
        Column(
            modifier = Modifier.padding(PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraPrimaryButton(text = if (isBusy) "Mengirim…" else if (isPublic) "Terbitkan Resep" else "Simpan Privat", enabled = !isBusy, onClick = { onPublishClick(isPublic) })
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
    isPublic: Boolean,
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
            PangoraIcon(PangoraIcons.CircleCheck, contentDescription = null, tint = Primary600, size = 56.dp)
        }
        Spacer(Modifier.height(PangoraSpace.Lg))
        Text(if (isPublic) "Resepmu sedang ditinjau" else "Resep privat tersimpan", style = MaterialTheme.typography.headlineMedium, color = Neutral900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            if (isPublic) "Tim Pangora memeriksa foto, bahan, dan harganya dulu. Biasanya selesai kurang dari 24 jam."
            else "Hanya kamu yang bisa melihatnya. Buka lagi kapan saja dari Dasbor Kreator.",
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
