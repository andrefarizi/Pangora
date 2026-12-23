package com.pangora.app.roles.user.budget

import com.pangora.app.core.util.PangoraDates
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraConfirmDialog
import com.pangora.app.core.designsystem.components.PangoraDangerButton
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.ExpenseItem

/**
 * Implements Figma frames:
 * - 7.7 Riwayat Pengeluaran (Semua)
 * - 7.7b Riwayat · Beli Jadi
 * - 7.7c Riwayat · Masak
 */
@Composable
fun ExpenseHistoryScreen(
    expenses: List<ExpenseItem>,
    dailyBudget: Int,
    onBackClick: () -> Unit,
    onExpenseClick: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Semua, 1 = Beli Jadi, 2 = Masak
    val filtered = when (tabIndex) {
        1 -> expenses.filter { it.mode == EatingMode.BUY }
        2 -> expenses.filter { it.mode == EatingMode.COOK }
        else -> expenses
    }
    val today = PangoraDates.today()
    val thisMonth = filtered.filter { it.date.take(7) == today.take(7) }
    val loggedDays = thisMonth.map { it.date }.distinct().size
    val totalOut = thisMonth.sumOf { it.amount }
    val avgDaily = if (loggedDays > 0) totalOut / loggedDays else 0
    val avgPerMeal = if (thisMonth.isNotEmpty()) totalOut / thisMonth.size else 0
    val grouped = filtered.groupBy { it.dateLabel }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Riwayat Pengeluaran", onBackClick = onBackClick)
        Box(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
            PangoraSegmentedControl(
                options = listOf("Semua", "Beli jadi", "Masak"),
                selectedIndex = tabIndex,
                onOptionSelected = { tabIndex = it }
            )
        }
        Spacer(Modifier.height(PangoraSpace.Sm))

        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        Text("${PangoraDates.monthName(today)} ${PangoraDates.year(today)} · $loggedDays hari tercatat", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MiniSummary("Total keluar", formatRupiah(totalOut), Neutral900)
                            MiniSummary("Rata-rata/hari", formatRupiah(avgDaily), Neutral900)
                            if (tabIndex == 0) {
                                val diff = dailyBudget * loggedDays - totalOut
                                MiniSummary(if (diff < 0) "Melebihi budget" else "Lebih hemat", formatRupiah(kotlin.math.abs(diff)), if (diff < 0) SemanticError else Primary700)
                            } else {
                                MiniSummary("Rata-rata/makan", formatRupiah(avgPerMeal), Primary700)
                            }
                        }
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Text(
                        "Belum ada pengeluaran tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500,
                        modifier = Modifier.padding(vertical = PangoraSpace.Lg)
                    )
                }
            }
            grouped.forEach { (date, itemsInDate) ->
                item {
                    Text(date, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral500)
                }
                items(itemsInDate, key = { it.id }) { exp ->
                    ExpenseRowCard(exp = exp, onClick = { onExpenseClick(exp.id) })
                }
            }
        }
    }
}

@Composable
private fun MiniSummary(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Neutral500)
    }
}

/**
 * Implements Figma frames:
 * - 7.8 Detail Pengeluaran
 * - 7.9 Hapus Catatan (confirmation dialog)
 */
@Composable
fun ExpenseDetailScreen(
    expense: ExpenseItem,
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteConfirmed: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val diff = expense.amount - expense.budgetAllocation

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Detail Pengeluaran", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Image(
                painter = painterResource(id = expense.imageRes),
                contentDescription = expense.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(PangoraRadius.ShapeXl),
                contentScale = ContentScale.Crop
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PangoraBadge(expense.mealSlot.label, BadgeTone.Green)
                    PangoraBadge(expense.mode.label, BadgeTone.Neutral)
                }
                Text(expense.title, style = MaterialTheme.typography.headlineSmall, color = Neutral900)
                Text(
                    text = formatRupiah(expense.amount),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Primary700
                )
                Text("${expense.dateLabel} · ${expense.timeLabel} · ${expense.note.ifBlank { "Tanpa catatan" }}", style = MaterialTheme.typography.bodySmall, color = Neutral500)
            }

            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dampak ke budget", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    if (expense.budgetAllocation == 0) {
                        Text("Camilan tidak punya jatah sendiri; biayanya mengurangi sisa budget harian.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    } else ImpactRow("Jatah ${expense.mealSlot.label.lowercase()}", formatRupiah(expense.budgetAllocation), Neutral900)
                    ImpactRow("Yang kamu bayar", formatRupiah(expense.amount), Neutral900)
                    if (expense.budgetAllocation > 0) HorizontalDivider(color = Neutral100)
                    if (expense.budgetAllocation > 0) ImpactRow(
                        label = if (diff > 0) "Melebihi jatah" else "Sisa jatah",
                        value = formatRupiah(kotlin.math.abs(diff)),
                        color = if (diff > 0) SemanticError else Primary700
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraOutlinedButton(text = "Edit Catatan", enabled = !isBusy, onClick = onEditClick)
            PangoraDangerButton(text = if (isBusy) "Memproses…" else "Hapus Catatan", enabled = !isBusy, onClick = { showDeleteDialog = true })
        }
    }

    if (showDeleteDialog) {
        PangoraConfirmDialog(
            title = "Hapus catatan ini?",
            message = "Pengeluaran ${formatRupiah(expense.amount)} akan dihapus dan sisa budgetmu dihitung ulang.",
            confirmText = "Hapus",
            dismissText = "Batal",
            imageRes = R.drawable.img_dialog_delete,
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun ImpactRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Neutral500)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
    }
}
