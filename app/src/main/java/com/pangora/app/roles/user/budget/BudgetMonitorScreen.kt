package com.pangora.app.roles.user.budget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.BannerTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraBudgetRing
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraFab
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraNutritionStatRow
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.components.PangoraWeeklyBarChart
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary500
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.ExpenseItem

/**
 * Implements Figma frames:
 * - 7.3 Pantau Budget (Hari ini)
 * - 7.3b Pantau Budget · Minggu Ini
 * - 7.4 Laporan Bulanan (Bulan ini tab)
 * - 7.10 Peringatan Budget (banner when >= 90% used)
 */
@Composable
fun BudgetMonitorScreen(
    dailyBudget: Int,
    expenses: List<ExpenseItem>,
    onBackClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onGuideClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Hari ini, 1 = Minggu ini, 2 = Bulan ini
    val spentToday = expenses.sumOf { it.amount }
    val remainingToday = (dailyBudget - spentToday).coerceAtLeast(0)
    val percentToday = if (dailyBudget > 0) ((spentToday * 100) / dailyBudget).coerceIn(0, 100) else 0

    val weeklyBudget = dailyBudget * 7
    val spentWeek = 138_000
    val remainingWeek = (weeklyBudget - spentWeek).coerceAtLeast(0)
    val percentWeek = if (weeklyBudget > 0) ((spentWeek * 100) / weeklyBudget).coerceIn(0, 100) else 0

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            PangoraTopBar(
                title = "Pantau Budget",
                onBackClick = onBackClick,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PangoraCircleIconButton(
                            icon = Icons.Rounded.HelpOutline,
                            contentDescription = "Cara kerja budget",
                            onClick = onGuideClick,
                            size = 38.dp
                        )
                        PangoraCircleIconButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Ubah budget",
                            onClick = onEditBudgetClick,
                            size = 38.dp
                        )
                    }
                }
            )
            Box(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
                PangoraSegmentedControl(
                    options = listOf("Hari ini", "Minggu ini", "Bulan ini"),
                    selectedIndex = tabIndex,
                    onOptionSelected = { tabIndex = it }
                )
            }
            Spacer(Modifier.height(PangoraSpace.Sm))

            if (tabIndex == 2) {
                MonthlyReportContent()
            } else {
                val isWeek = tabIndex == 1
                val displayPercent = if (isWeek) percentWeek else percentToday
                val displayRemaining = if (isWeek) remainingWeek else remainingToday
                val displaySpent = if (isWeek) spentWeek else spentToday
                val displayTarget = if (isWeek) weeklyBudget else dailyBudget

                LazyColumn(
                    contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    if (!isWeek && percentToday >= 90) {
                        item {
                            PangoraInfoBanner(
                                text = "Peringatan budget: sisa hari ini tinggal ${formatRupiah(remainingToday)}. Pilih menu hemat atau masak sendiri agar tetap aman.",
                                tone = BannerTone.Warning
                            )
                        }
                    }

                    item {
                        Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(PangoraSpace.Lg),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
                            ) {
                                PangoraBudgetRing(
                                    percentage = displayPercent,
                                    progressColor = when {
                                        displayPercent >= 90 -> Accent500
                                        displayPercent > 100 -> SemanticError
                                        else -> Primary600
                                    }
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(if (isWeek) "Sisa minggu ini" else "Sisa hari ini", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                    Text(
                                        text = formatRupiah(displayRemaining),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Primary700
                                    )
                                    Text(
                                        text = "Terpakai ${formatRupiah(displaySpent)} dari ${formatRupiah(displayTarget)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Neutral500
                                    )
                                    PangoraBadge(
                                        text = if (displayPercent <= 100) "Sesuai budget" else "Melebihi",
                                        tone = if (displayPercent <= 100) BadgeTone.Green else BadgeTone.Red
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)) {
                            PangoraSectionHeader(
                                title = "Gizi hari ini",
                                actionText = "${expenses.size} dari 3 makan",
                                onActionClick = onHistoryClick
                            )
                            PangoraNutritionStatRow(
                                calories = expenses.sumOf { it.calories },
                                proteinG = expenses.sumOf { it.proteinG },
                                carbsG = expenses.sumOf { it.carbsG },
                                fatG = expenses.sumOf { it.fatG }
                            )
                        }
                    }

                    item {
                        PangoraSectionHeader(
                            title = "Pengeluaran hari ini",
                            actionText = "Lihat riwayat ›",
                            onActionClick = onHistoryClick
                        )
                    }
                    items(expenses, key = { it.id }) { exp ->
                        ExpenseRowCard(exp = exp, onClick = { onExpenseClick(exp.id) })
                    }

                    item {
                        Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Minggu ini", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                    Text("Rata-rata Rp22.000 / hari", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                }
                                Spacer(Modifier.height(PangoraSpace.Md))
                                PangoraWeeklyBarChart(
                                    labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
                                    values = listOf(24f, 25f, 18f, 25f, 23f, 23f, 4f),
                                    highlightedIndex = 5
                                )
                            }
                        }
                    }
                }
            }
        }

        PangoraFab(
            text = "Catat",
            icon = Icons.Rounded.Add,
            onClick = onAddExpenseClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(PangoraSpace.Lg)
        )
    }
}

/** Figma 7.4 Laporan Bulanan */
@Composable
private fun MonthlyReportContent() {
    LazyColumn(
        contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
    ) {
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Text("Perbandingan bulan ini", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text("November 2026 · Total Rp560.000", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 0.70f },
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(PangoraRadius.ShapePill),
                        color = Secondary500,
                        trackColor = Primary600,
                        strokeCap = StrokeCap.Round
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Beli jadi", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            Text("Rp392.000 · 70%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Secondary500)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Masak sendiri", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            Text("Rp168.000 · 30%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                    }
                }
            }
        }
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                    Text("Pengeluaran per minggu", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Spacer(Modifier.height(PangoraSpace.Md))
                    PangoraWeeklyBarChart(
                        labels = listOf("Mgg 1", "Mgg 2", "Mgg 3", "Mgg 4"),
                        values = listOf(140f, 152f, 138f, 130f),
                        highlightedIndex = 1
                    )
                }
            }
        }
        item {
            PangoraInfoBanner(
                text = "Keren! Kamu hemat Rp190.000 bulan ini dibanding target Rp750.000 karena rutin masak sendiri.",
                tone = BannerTone.Success
            )
        }
    }
}

@Composable
internal fun ExpenseRowCard(
    exp: ExpenseItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Image(
                painter = painterResource(id = exp.imageRes),
                contentDescription = exp.title,
                modifier = Modifier.size(56.dp).clip(PangoraRadius.ShapeMd),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(exp.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, maxLines = 2)
                Text("${exp.mealSlot.label} · ${exp.timeLabel} · ${exp.mode.label}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
            }
            Text(formatRupiah(exp.amount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
        }
    }
}
