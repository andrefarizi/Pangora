package com.pangora.app.roles.user.budget

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.BudgetSettings

/** Figma 7.5 Cara Kerja Budget */
@Composable
fun BudgetGuideScreen(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Cara Kerja Budget", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Contoh budget harian", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    Text("Rp25.000", style = MaterialTheme.typography.headlineLarge, color = Primary700)
                    HorizontalDivider(color = Neutral100)
                    GuideSplitRow("Sarapan", "30%", "Rp7.500")
                    GuideSplitRow("Makan siang", "40%", "Rp10.000")
                    GuideSplitRow("Makan malam", "30%", "Rp7.500")
                }
            }
            PangoraInfoBanner(
                text = "Sisa budget makan pagi otomatis ditambahkan ke jatah makan siang atau makan malam, sehingga kamu tidak perlu menghitung manual."
            )
            Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mode Hemat Akhir Bulan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text(
                        "Saat aktif, mulai tanggal 25 setiap bulan Pangora otomatis menampilkan rekomendasi menu di bawah Rp10.000 dan resep masak sendiri.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideSplitRow(label: String, pct: String, amount: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label ($pct)", style = MaterialTheme.typography.bodyMedium, color = Neutral900)
        Text(amount, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
    }
}

/**
 * Implements Figma frames:
 * - 7.6 Ubah Budget (Per Hari)
 * - 7.6b Ubah Budget · Per Bulan
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditBudgetScreen(
    settings: BudgetSettings,
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onSave: (BudgetSettings) -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(if (settings.isMonthly) 1 else 0) }
    val isMonthly = modeIndex == 1
    var draft by remember { mutableStateOf(settings) }
    var rawText by remember(isMonthly) {
        mutableStateOf((if (isMonthly) draft.monthlyBudget else draft.dailyBudget).toString())
    }
    val presets = if (isMonthly) listOf(500_000, 750_000, 1_000_000, 1_500_000) else listOf(15_000, 25_000, 35_000, 50_000)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Ubah Budget", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            PangoraSegmentedControl(
                options = listOf("Per Hari", "Per Bulan"),
                selectedIndex = modeIndex,
                onOptionSelected = { idx ->
                    modeIndex = idx
                    draft = draft.copy(isMonthly = idx == 1)
                }
            )
            PangoraTextField(
                value = rawText,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }.take(9)
                    rawText = digits
                    val amount = digits.toIntOrNull() ?: 0
                    draft = if (isMonthly) {
                        draft.copy(monthlyBudget = amount, dailyBudget = amount / 30)
                    } else {
                        draft.copy(dailyBudget = amount, monthlyBudget = amount * 30)
                    }
                },
                label = if (isMonthly) "Budget makan per bulan" else "Budget makan per hari",
                prefix = "Rp ",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = draft.validationError != null,
                helperText = draft.validationError ?: if (isMonthly) {
                    "Setara ${formatRupiah(draft.monthlyBudget / 30)} per hari (30 hari)."
                } else {
                    "Setara ${formatRupiah(draft.dailyBudget * 30)} per bulan (30 hari)."
                }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    val currentVal = if (isMonthly) draft.monthlyBudget else draft.dailyBudget
                    PangoraChip(formatRupiah(preset), selected = currentVal == preset, onClick = {
                        rawText = preset.toString()
                        draft = if (isMonthly) {
                            draft.copy(monthlyBudget = preset, dailyBudget = preset / 30)
                        } else {
                            draft.copy(dailyBudget = preset, monthlyBudget = preset * 30)
                        }
                    })
                }
            }
            Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pembagian per waktu makan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text("Bagi otomatis: ${draft.breakfastPercent}% · ${draft.lunchPercent}% · ${draft.dinnerPercent}%", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                    GuideSplitRow("Sarapan", "${draft.breakfastPercent}%", formatRupiah(draft.breakfastAmount))
                    GuideSplitRow("Makan siang", "${draft.lunchPercent}%", formatRupiah(draft.lunchAmount))
                    GuideSplitRow("Makan malam", "${draft.dinnerPercent}%", formatRupiah(draft.dinnerAmount))
                }
            }
            Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Hemat Akhir Bulan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        Text("Otomatis aktif setiap tanggal 25.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                    PangoraToggle(checked = draft.endOfMonthMode, onCheckedChange = { draft = draft.copy(endOfMonthMode = it) })
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = if (isBusy) "Menyimpan…" else "Simpan Perubahan",
                enabled = draft.validationError == null && !isBusy,
                onClick = { onSave(draft) }
            )
        }
    }
}
