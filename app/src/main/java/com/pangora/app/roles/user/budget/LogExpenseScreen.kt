package com.pangora.app.roles.user.budget

import com.pangora.app.core.designsystem.theme.SemanticError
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.MealSlotType

/**
 * Implements Figma frames:
 * - 7.1 Catat Pengeluaran (ModalBottomSheet)
 * - 8.11 Catat Pengeluaran (after cooking)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogExpenseSheet(
    defaultTitle: String = "",
    defaultAmount: Int = 0,
    defaultSlot: MealSlotType = MealSlotType.LUNCH,
    defaultMode: EatingMode = EatingMode.BUY,
    defaultNote: String = "",
    isEditing: Boolean = false,
    isBusy: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Int, slot: MealSlotType, mode: EatingMode, note: String) -> Unit
) {
    var title by remember { mutableStateOf(defaultTitle) }
    var rawAmount by remember { mutableStateOf(if (defaultAmount > 0) defaultAmount.toString() else "") }
    var slot by remember { mutableStateOf(defaultSlot) }
    var modeIndex by remember { mutableIntStateOf(if (defaultMode == EatingMode.COOK) 1 else 0) }
    var note by remember { mutableStateOf(defaultNote) }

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
                .padding(bottom = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Text(if (isEditing) "Ubah Catatan" else "Catat Pengeluaran", style = MaterialTheme.typography.titleLarge, color = Neutral900)
            PangoraTextField(value = title, onValueChange = { title = it }, label = "Nama menu", placeholder = "Contoh: Nasi ayam bakar")
            PangoraTextField(
                value = rawAmount,
                onValueChange = { rawAmount = it.filter { c -> c.isDigit() }.take(8) },
                label = "Nominal",
                prefix = "Rp ",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Untuk makan apa?", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealSlotType.entries.forEach { s ->
                        PangoraChip(s.label, selected = slot == s, onClick = { slot = s })
                    }
                }
            }
            PangoraSegmentedControl(
                options = listOf("Beli jadi", "Masak sendiri"),
                selectedIndex = modeIndex,
                onOptionSelected = { modeIndex = it }
            )
            PangoraTextField(value = note, onValueChange = { note = it }, label = "Catatan (opsional)", placeholder = "Misalnya: Warung Bu Sri")
            PangoraPrimaryButton(
                text = if (isBusy) "Menyimpan…" else if (isEditing) "Simpan Perubahan" else "Simpan Catatan",
                enabled = !isBusy && title.isNotBlank() && (rawAmount.toIntOrNull() ?: 0) > 0,
                onClick = {
                    onSave(
                        title.trim(),
                        rawAmount.toIntOrNull() ?: defaultAmount,
                        slot,
                        if (modeIndex == 1) EatingMode.COOK else EatingMode.BUY,
                        note.trim()
                    )
                }
            )
        }
    }
}

/**
 * Implements Figma frames:
 * - 7.2 Pengeluaran Tercatat
 * - 8.12 Pengeluaran Tercatat (after cooking)
 */
@Composable
fun ExpenseLoggedScreen(
    mealSlotLabel: String,
    amount: Int,
    remainingBudget: Int,
    isPending: Boolean,
    onViewBudgetClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(PangoraSpace.Lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(Primary100),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(
                icon = PangoraIcons.CircleCheck,
                contentDescription = null,
                tint = Primary600,
                size = 56.dp
            )
        }
        Spacer(Modifier.height(PangoraSpace.Lg))
        Text(
            text = "$mealSlotLabel beres!",
            style = MaterialTheme.typography.headlineMedium,
            color = Neutral900,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isPending) "${formatRupiah(amount)} tersimpan di HP ini dan akan dikirim saat server terhubung."
            else "${formatRupiah(amount)} sudah masuk ke catatan hari ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(PangoraSpace.Lg))
        Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(PangoraSpace.Lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (remainingBudget < 0) "Melebihi budget hari ini" else "Sisa budget hari ini", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                Text(
                    text = formatRupiah(kotlin.math.abs(remainingBudget)),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (remainingBudget < 0) SemanticError else Primary700
                )
            }
        }
        Spacer(Modifier.weight(1f))
        PangoraPrimaryButton(text = "Lihat Pantau Budget", onClick = onViewBudgetClick)
        Spacer(Modifier.height(PangoraSpace.Xs))
        PangoraOutlinedButton(text = "Kembali ke Beranda", onClick = onBackHomeClick)
    }
}
