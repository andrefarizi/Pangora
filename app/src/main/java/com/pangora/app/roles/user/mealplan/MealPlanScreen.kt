package com.pangora.app.roles.user.mealplan

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.saveable.rememberSaveable
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.util.PangoraDates
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraDayChip
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPromoBanner
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Accent500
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
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.model.MealPlanDay
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.PlannedMeal

/**
 * Implements Figma frames:
 * - 10.1 Rencana Kosong (Minggu depan tab)
 * - 10.5 Rencana Makan (Sabtu default with empty dinner slot)
 * - 10.6 Pilih Menu (ModalBottomSheet)
 * - 10.7 Rencana Terisi (after dinner menu picked)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(
    planWeek: (weekOffset: Int) -> List<MealPlanDay>,
    dailyBudget: Int,
    menus: List<MenuItem>,
    onAssignMeal: (date: String, slot: MealSlotType, menu: MenuItem) -> Unit,
    onCopyWeek: (onSuccess: () -> Unit) -> Unit,
    onAutoPlanClick: () -> Unit,
    onShoppingListClick: () -> Unit,
    onMenuClick: (String) -> Unit
) {
    val today = PangoraDates.today()
    val todayIndex = PangoraDates.weekOf(today).indexOf(today).coerceAtLeast(0)
    var weekIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Minggu ini, 1 = Minggu depan
    var selectedDayIndex by rememberSaveable { mutableIntStateOf(todayIndex) }
    var manualNextWeek by rememberSaveable { mutableStateOf(false) }
    val days = planWeek(weekIndex)
    val thisWeek = planWeek(0)
    var pickerSlot by remember { mutableStateOf<MealSlotType?>(null) }

    val selectedDay = days.getOrElse(selectedDayIndex) { days.first() }
    val remaining = dailyBudget - selectedDay.totalCost
    val allFilled = selectedDay.breakfast != null && selectedDay.lunch != null && selectedDay.dinner != null
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, top = PangoraSpace.Sm, bottom = 112.dp + navBottom),
        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Rencana Makan", style = MaterialTheme.typography.headlineMedium, color = Neutral900)
                    Text(
                        (if (weekIndex == 0) "Minggu ini · " else "Minggu depan · ") + PangoraDates.rangeLabel(days.first().date, days.last().date),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                }
                PangoraCircleIconButton(
                    icon = PangoraIcons.ShoppingBasket,
                    contentDescription = "Daftar belanja",
                    onClick = onShoppingListClick
                )
            }
        }

        // Week switcher
        item {
            PangoraSegmentedControl(
                options = listOf("Minggu ini", "Minggu depan"),
                selectedIndex = weekIndex,
                onOptionSelected = {
                    weekIndex = it
                    selectedDayIndex = if (it == 0) todayIndex else 0
                }
            )
        }

        if (weekIndex == 1 && !manualNextWeek && days.none { it.hasAnyMeal }) {
            // 10.1 Rencana Kosong
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    items(days, key = { it.id }) { d ->
                        PangoraDayChip(
                            dayLabel = d.dayShort,
                            dateNumber = d.dateNumber,
                            selected = d.id == selectedDay.id,
                            hasPlan = false,
                            onClick = {
                                selectedDayIndex = days.indexOf(d)
                                manualNextWeek = true
                            }
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = PangoraSpace.Sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_rencana),
                        contentDescription = "Belum ada rencana",
                        modifier = Modifier.size(148.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        "Belum ada rencana minggu depan",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Pilih cara paling praktis untuk mengisi 7 hari ke depan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500,
                        textAlign = TextAlign.Center
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PlanOptionCard(
                        icon = PangoraIcons.WandSparkles,
                        title = "Buat otomatis",
                        badge = "Disarankan",
                        subtitle = "Pangora menyusun menu mulai besok sesuai budget, selera, dan bahan di dapurmu.",
                        highlighted = true,
                        onClick = onAutoPlanClick
                    )
                    PlanOptionCard(
                        icon = PangoraIcons.Pencil,
                        title = "Susun sendiri",
                        badge = null,
                        subtitle = "Pilih menu untuk tiap waktu makan satu per satu.",
                        onClick = { manualNextWeek = true }
                    )
                    PlanOptionCard(
                        icon = PangoraIcons.RefreshCw,
                        title = "Salin minggu ini",
                        badge = null,
                        subtitle = "Gunakan ulang jadwal makan ${PangoraDates.rangeLabel(thisWeek.first().date, thisWeek.last().date)}.",
                        onClick = { onCopyWeek { selectedDayIndex = 0 } }
                    )
                }
            }
        } else {
            // 7-day selector strip
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    items(days.indices.toList()) { idx ->
                        val d = days[idx]
                        PangoraDayChip(
                            dayLabel = d.dayShort,
                            dateNumber = d.dateNumber,
                            selected = idx == selectedDayIndex,
                            hasPlan = d.hasAnyMeal,
                            onClick = { selectedDayIndex = idx }
                        )
                    }
                }
            }

            // Daily Budget Progress Card
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (selectedDay.date == today) "Estimasi hari ini" else "Estimasi ${selectedDay.fullDateLabel}", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                            Text(
                                "${formatRupiah(selectedDay.totalCost)} dari ${formatRupiah(dailyBudget)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Neutral900
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (selectedDay.totalCost.toFloat() / dailyBudget.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
                            color = if (remaining < 0) SemanticError else if (allFilled) Primary600 else Accent500,
                            trackColor = Neutral100,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = when {
                                remaining < 0 -> "Melebihi budget ${formatRupiah(-remaining)}. Ganti salah satu menu supaya pas."
                                allFilled && remaining == 0 -> "Pas di budget. Semua jadwal makan terisi."
                                allFilled -> "Semua jadwal makan terisi, masih sisa ${formatRupiah(remaining)}."
                                else -> "Sisa ${formatRupiah(remaining)} untuk mengisi slot kosong."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (remaining < 0) SemanticError else if (allFilled) Primary700 else Neutral500
                        )
                    }
                }
            }

            item {
                PangoraOutlinedButton(
                    text = "Buat Rencana Otomatis",
                    leadingIcon = PangoraIcons.WandSparkles,
                    onClick = onAutoPlanClick
                )
            }

            // Meal Slots
            item {
                MealSlotCard(
                    slotType = MealSlotType.BREAKFAST,
                    meal = selectedDay.breakfast,
                    onAddClick = { pickerSlot = MealSlotType.BREAKFAST },
                    onMealClick = { selectedDay.breakfast?.let { onMenuClick(it.menuId) } }
                )
            }
            item {
                MealSlotCard(
                    slotType = MealSlotType.LUNCH,
                    meal = selectedDay.lunch,
                    onAddClick = { pickerSlot = MealSlotType.LUNCH },
                    onMealClick = { selectedDay.lunch?.let { onMenuClick(it.menuId) } }
                )
            }
            item {
                MealSlotCard(
                    slotType = MealSlotType.DINNER,
                    meal = selectedDay.dinner,
                    onAddClick = { pickerSlot = MealSlotType.DINNER },
                    onMealClick = { selectedDay.dinner?.let { onMenuClick(it.menuId) } }
                )
            }

            item {
                PangoraPromoBanner(
                    title = "Belanja sekali untuk seminggu",
                    subtitle = "Daftar belanja otomatis dari rencana makanmu.",
                    ctaText = "Buat daftar belanja",
                    imageRes = R.drawable.img_ilustrasi_wortel,
                    backgroundColor = Secondary100,
                    onClick = onShoppingListClick
                )
            }
        }
    }

    // 10.6 Pilih Menu ModalBottomSheet
    pickerSlot?.let { slot ->
        ModalBottomSheet(
            onDismissRequest = { pickerSlot = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Neutral0,
            shape = PangoraRadius.ShapeXl
        ) {
            // Harga menu yang sedang diganti dikembalikan dulu ke sisa budget.
            val replaced = when (slot) {
                MealSlotType.BREAKFAST -> selectedDay.breakfast
                MealSlotType.LUNCH -> selectedDay.lunch
                else -> selectedDay.dinner
            }
            val slotBudget = remaining + (replaced?.price ?: 0)
            val options = menus.filter { it.id != replaced?.menuId }
                .sortedWith(compareBy<MenuItem> { it.price > slotBudget }.thenByDescending { it.rating })
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = PangoraSpace.Lg)
                    .padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                Text(
                    "Pilih menu ${slot.label.lowercase()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Neutral900
                )
                Text(
                    if (slotBudget > 0) "${selectedDay.fullDateLabel} · sisa budget ${formatRupiah(slotBudget)}" else "${selectedDay.fullDateLabel} · budget hari ini sudah habis",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500
                )
                options.forEach { menu ->
                    PangoraMenuCard(
                        title = menu.title,
                        priceFormatted = formatRupiah(menu.price),
                        metaText = "${menu.calories} kkal · ${menu.proteinG} g protein",
                        badgeText = if (menu.price <= slotBudget) "Pas budget" else "Melebihi budget",
                        badgeTone = if (menu.price <= slotBudget) BadgeTone.Green else BadgeTone.Yellow,
                        imageRes = menu.imageRes,
                        onClick = {
                            onAssignMeal(selectedDay.date, slot, menu)
                            pickerSlot = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MealSlotCard(
    slotType: MealSlotType,
    meal: PlannedMeal?,
    onAddClick: () -> Unit,
    onMealClick: () -> Unit
) {
    if (meal != null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PangoraRadius.ShapeLg)
                .clickable(onClick = onMealClick),
            shape = PangoraRadius.ShapeLg,
            color = Neutral0
        ) {
            Row(
                modifier = Modifier.padding(PangoraSpace.Sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                Image(
                    painter = painterResource(id = meal.imageRes),
                    contentDescription = meal.title,
                    modifier = Modifier.size(60.dp).clip(PangoraRadius.ShapeMd),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("${slotType.label} · ${slotType.time}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                    Text(meal.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, maxLines = 2)
                    Text("${formatRupiah(meal.price, approx = true)} · ${meal.calories} kkal", style = MaterialTheme.typography.labelSmall, color = Primary700)
                }
                if (meal.isDone) {
                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(Primary600),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(PangoraIcons.Check, contentDescription = "Selesai", tint = Neutral0, size = 16.dp)
                    }
                } else {
                    Text(
                        "Ganti",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Primary700,
                        modifier = Modifier.clip(PangoraRadius.ShapePill).clickable(onClick = onAddClick).padding(10.dp)
                    )
                }
            }
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PangoraRadius.ShapeLg)
                .border(1.5.dp, Neutral200, PangoraRadius.ShapeLg)
                .clickable(onClick = onAddClick),
            shape = PangoraRadius.ShapeLg,
            color = Neutral50
        ) {
            Row(
                modifier = Modifier.padding(PangoraSpace.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(PangoraRadius.ShapeMd).background(Accent100),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = when (slotType) {
                                MealSlotType.BREAKFAST -> R.drawable.img_pengingat_sarapan
                                MealSlotType.LUNCH -> R.drawable.img_pengingat_siang
                                else -> R.drawable.img_pengingat_malam
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${slotType.label} · ${slotType.time}", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                    Text("Belum ada menu", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text("Ketuk untuk pilih menu", style = MaterialTheme.typography.labelSmall, color = Primary700)
                }
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Primary50),
                    contentAlignment = Alignment.Center
                ) {
                    PangoraIcon(PangoraIcons.Plus, contentDescription = "Tambah menu", tint = Primary700, size = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun PlanOptionCard(
    @DrawableRes icon: Int,
    title: String,
    badge: String?,
    subtitle: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeXl)
            .border(
                width = if (highlighted) 1.5.dp else 0.dp,
                color = if (highlighted) Primary600 else Neutral0,
                shape = PangoraRadius.ShapeXl
            )
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeXl,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(PangoraRadius.ShapeMd).background(Primary100),
                contentAlignment = Alignment.Center
            ) {
                PangoraIcon(icon, contentDescription = null, tint = Primary700, size = 22.dp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    if (badge != null) PangoraBadge(badge, BadgeTone.Green)
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
            }
            PangoraIcon(PangoraIcons.ChevronRight, contentDescription = null, tint = Neutral500, size = 20.dp)
        }
    }
}
