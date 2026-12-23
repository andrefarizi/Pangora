package com.pangora.app.roles.user.budget

import com.pangora.app.core.data.formatRupiahShort
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.util.PangoraDates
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.BannerTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraBudgetRing
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraFab
import com.pangora.app.core.designsystem.components.PangoraIcons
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
    monthlyBudget: Int,
    streakDays: Int,
    history: List<ExpenseItem>,
    pendingCount: Int,
    onBackClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onGuideClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Hari ini, 1 = Minggu ini, 2 = Bulan ini
    val today = PangoraDates.today()
    val expenses = history.filter { it.date == today }
    val spentToday = expenses.sumOf { it.amount }
    val remainingToday = dailyBudget - spentToday
    val percentToday = percentOf(spentToday, dailyBudget)

    val weeklyBudget = dailyBudget * 7
    val weekDates = PangoraDates.weekOf(today)
    val weekTotals = weekDates.map { date -> history.filter { it.date == date }.sumOf { it.amount } }
    val spentWeek = weekTotals.sum()
    val remainingWeek = weeklyBudget - spentWeek
    val percentWeek = percentOf(spentWeek, weeklyBudget)
    val loggedWeekDays = weekTotals.count { it > 0 }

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
                            icon = PangoraIcons.CircleHelp,
                            contentDescription = "Cara kerja budget",
                            onClick = onGuideClick,
                            size = 38.dp
                        )
                        PangoraCircleIconButton(
                            icon = PangoraIcons.Pencil,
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
                MonthlyReportContent(
                    today = today,
                    monthlyBudget = monthlyBudget,
                    dailyBudget = dailyBudget,
                    streakDays = streakDays,
                    expenses = history.filter { it.date.take(7) == today.take(7) },
                    onHistoryClick = onHistoryClick
                )
            } else {
                val isWeek = tabIndex == 1
                val displayPercent = if (isWeek) percentWeek else percentToday
                val displayRemaining = if (isWeek) remainingWeek else remainingToday
                val displaySpent = if (isWeek) spentWeek else spentToday
                val displayTarget = if (isWeek) weeklyBudget else dailyBudget
                val isOver = displaySpent > displayTarget
                val shownExpenses = if (isWeek) history.filter { it.date in weekDates } else expenses

                LazyColumn(
                    contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    if (pendingCount > 0) {
                        item {
                            PangoraInfoBanner(text = "$pendingCount catatan belum terkirim. Dikirim otomatis saat server terhubung.")
                        }
                    }
                    if (!isWeek && percentToday >= 90) {
                        item {
                            PangoraInfoBanner(
                                text = if (remainingToday < 0) {
                                    "Pengeluaran hari ini sudah melebihi budget ${formatRupiah(-remainingToday)}. Pilih menu hemat atau masak sendiri untuk makan berikutnya."
                                } else {
                                    "Peringatan budget: sisa hari ini tinggal ${formatRupiah(remainingToday)}. Pilih menu hemat atau masak sendiri agar tetap aman."
                                },
                                tone = if (remainingToday < 0) BannerTone.Error else BannerTone.Warning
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
                                        isOver -> SemanticError
                                        displayPercent >= 90 -> Accent500
                                        else -> Primary600
                                    }
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        if (isOver) "Melebihi budget" else if (isWeek) "Sisa minggu ini" else "Sisa hari ini",
                                        style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                    Text(
                                        text = formatRupiah(kotlin.math.abs(displayRemaining)),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (isOver) SemanticError else Primary700
                                    )
                                    Text(
                                        text = "Terpakai ${formatRupiah(displaySpent)} dari ${formatRupiah(displayTarget)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Neutral500
                                    )
                                    PangoraBadge(
                                        text = if (isOver) "Melebihi budget" else "Sesuai budget",
                                        tone = if (isOver) BadgeTone.Red else BadgeTone.Green
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)) {
                            PangoraSectionHeader(
                                title = if (isWeek) "Gizi minggu ini" else "Gizi hari ini",
                                actionText = if (isWeek) "${shownExpenses.size} catatan" else "${expenses.count { it.mealSlot != MealSlotType.SNACK }} dari 3 makan",
                                onActionClick = onHistoryClick
                            )
                            PangoraNutritionStatRow(
                                calories = shownExpenses.sumOf { it.calories },
                                proteinG = shownExpenses.sumOf { it.proteinG },
                                carbsG = shownExpenses.sumOf { it.carbsG },
                                fatG = shownExpenses.sumOf { it.fatG }
                            )
                            if (shownExpenses.any { it.calories == 0 }) {
                                Text(
                                    "Catatan yang menunya belum ada di data gizi Pangora tidak ikut dihitung.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Neutral500
                                )
                            }
                        }
                    }

                    item {
                        PangoraSectionHeader(
                            title = if (isWeek) "Pengeluaran minggu ini" else "Pengeluaran hari ini",
                            actionText = "Lihat riwayat ›",
                            onActionClick = onHistoryClick
                        )
                    }
                    if (shownExpenses.isEmpty()) {
                        item {
                            Text(
                                if (isWeek) "Belum ada pengeluaran minggu ini." else "Belum ada pengeluaran hari ini. Ketuk Catat untuk menambah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Neutral500
                            )
                        }
                    }
                    items(shownExpenses, key = { it.id }) { exp ->
                        ExpenseRowCard(exp = exp, showDate = isWeek, onClick = { onExpenseClick(exp.id) })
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
                                    Text(if (loggedWeekDays > 0) "Rata-rata ${formatRupiah(spentWeek / loggedWeekDays)} / hari" else "Belum ada catatan", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                                }
                                Spacer(Modifier.height(PangoraSpace.Md))
                                PangoraWeeklyBarChart(
                                    labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
                                    values = weekTotals.map { it.toFloat() },
                                    highlightedIndex = weekDates.indexOf(today)
                                )
                            }
                        }
                    }
                }
            }
        }

        PangoraFab(
            text = "Catat",
            icon = PangoraIcons.Plus,
            onClick = onAddExpenseClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(PangoraSpace.Lg)
        )
    }
}

private fun percentOf(part: Int, whole: Int): Int = if (whole > 0) (part * 100L / whole).toInt() else 0

/** Figma 7.4 Laporan Bulanan */
@Composable
private fun MonthlyReportContent(
    today: String,
    monthlyBudget: Int,
    dailyBudget: Int,
    streakDays: Int,
    expenses: List<ExpenseItem>,
    onHistoryClick: () -> Unit
) {
    val spent = expenses.sumOf { it.amount }
    val remaining = monthlyBudget - spent
    val dayOfMonth = PangoraDates.dayNumber(today).toIntOrNull() ?: 1
    val daysInMonth = PangoraDates.daysInMonth(today)
    val daysLeft = daysInMonth - dayOfMonth
    val loggedDays = expenses.map { it.date }.distinct().size
    val average = if (loggedDays > 0) spent / loggedDays else 0
    val saved = dailyBudget * loggedDays - spent
    val cooked = expenses.filter { it.mode == EatingMode.COOK }.sumOf { it.amount }
    val bought = spent - cooked
    val cookedPercent = percentOf(cooked, spent)
    // Minggu ke-1 = tanggal 1–7, dan seterusnya sampai akhir bulan.
    val weekTotals = IntArray((daysInMonth + 6) / 7)
    expenses.forEach { exp ->
        val day = PangoraDates.dayNumber(exp.date).toIntOrNull() ?: return@forEach
        weekTotals[(day - 1) / 7] += exp.amount
    }

    LazyColumn(
        contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
    ) {
        // Green Hero Card matching Figma 7.4
        item {
            Surface(
                shape = PangoraRadius.ShapeXl,
                color = Primary600,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pengeluaran makan ${PangoraDates.monthName(today)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral0.copy(alpha = 0.85f)
                    )
                    Text(
                        text = formatRupiah(spent),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Neutral0
                    )
                    Text(
                        text = "dari target ${formatRupiah(monthlyBudget)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Neutral0.copy(alpha = 0.8f)
                    )
                    LinearProgressIndicator(
                        progress = { if (monthlyBudget > 0) (spent.toFloat() / monthlyBudget).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(PangoraRadius.ShapePill),
                        color = Accent500,
                        trackColor = Neutral0.copy(alpha = 0.25f),
                        strokeCap = StrokeCap.Round
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (remaining < 0) "Melebihi ${formatRupiah(-remaining)}" else "Sisa ${formatRupiah(remaining)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Accent500
                        )
                        Text(
                            text = if (daysLeft == 0) "Hari terakhir" else "$daysLeft hari lagi",
                            style = MaterialTheme.typography.labelMedium,
                            color = Neutral0.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // 3 Illustrated Stat Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportStatCard(R.drawable.img_ilustrasi_uang, formatRupiahShort(kotlin.math.abs(saved)), if (saved < 0) "Lebih boros" else "Lebih hemat", Modifier.weight(1f))
                ReportStatCard(R.drawable.img_ilustrasi_api, "$streakDays hari", "Streak", Modifier.weight(1f))
                ReportStatCard(R.drawable.img_ilustrasi_target, formatRupiahShort(average), "Rata-rata/hari", Modifier.weight(1f))
            }
        }

        // Split Green + Yellow bar "Cara makan"
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Text(
                        "Cara makan",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(PangoraRadius.ShapePill)
                            .background(Neutral100)
                    ) {
                        if (cooked > 0) Box(
                            modifier = Modifier
                                .weight(cooked.toFloat())
                                .fillMaxSize()
                                .background(Primary600)
                        )
                        if (bought > 0) Box(
                            modifier = Modifier
                                .weight(bought.toFloat())
                                .fillMaxSize()
                                .background(Accent500)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Masak sendiri · $cookedPercent%", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            Text(formatRupiah(cooked), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Beli jadi · ${if (spent > 0) 100 - cookedPercent else 0}%", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            Text(formatRupiah(bought), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Secondary500)
                        }
                    }
                }
            }
        }

        // Weekly bar chart with topLabels + Lihat riwayat
        item {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Pengeluaran per minggu",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                        Text(
                            "Lihat riwayat ›",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Primary700,
                            modifier = Modifier.clickable(onClick = onHistoryClick)
                        )
                    }
                    Spacer(Modifier.height(PangoraSpace.Md))
                    PangoraWeeklyBarChart(
                        labels = weekTotals.indices.map { "Mgg ${it + 1}" },
                        values = weekTotals.map { it.toFloat() },
                        highlightedIndex = (dayOfMonth - 1) / 7,
                        topLabels = weekTotals.map { if (it == 0) "–" else formatRupiahShort(it) }
                    )
                }
            }
        }
        item {
            PangoraInfoBanner(
                text = when {
                    loggedDays == 0 -> "Belum ada catatan bulan ini. Mulai catat makanmu supaya laporannya terisi."
                    saved < 0 -> "Dari $loggedDays hari yang tercatat, pengeluaranmu ${formatRupiah(-saved)} di atas budget harian."
                    else -> "Dari $loggedDays hari yang tercatat, kamu hemat ${formatRupiah(saved)} dibanding budget harian."
                },
                tone = if (saved < 0) BannerTone.Warning else BannerTone.Success
            )
        }
    }
}

@Composable
private fun ReportStatCard(
    imageRes: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = label,
                modifier = Modifier.size(34.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral900,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Neutral500,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun ExpenseRowCard(
    exp: ExpenseItem,
    showDate: Boolean = false,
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
                Text(listOfNotNull(exp.mealSlot.label, exp.dateLabel.takeIf { showDate }, exp.timeLabel, exp.mode.label).joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = Neutral500)
            }
            Text(formatRupiah(exp.amount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
        }
    }
}
