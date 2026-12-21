package com.pangora.app.roles.guest.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BannerTone
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraStepIndicator
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.BudgetSettings

/**
 * Implements Figma frames:
 * - 3.2 Atur Budget (Per Hari)
 * - 3.2b Atur Budget · Per Bulan
 */
@Composable
fun SetupBudgetScreen(
    settings: BudgetSettings,
    onUpdate: (BudgetSettings) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    var modeIndex by remember { mutableStateOf(if (settings.isMonthly) 1 else 0) }
    val isMonthly = modeIndex == 1
    val currentAmount = if (isMonthly) settings.monthlyBudget else settings.dailyBudget
    var rawText by remember(isMonthly) { mutableStateOf(currentAmount.toString()) }

    val presets = if (isMonthly) {
        listOf(450_000 to "Rp450rb", 600_000 to "Rp600rb", 750_000 to "Rp750rb", 900_000 to "Rp900rb")
    } else {
        listOf(15_000 to "Rp15rb", 20_000 to "Rp20rb", 25_000 to "Rp25rb", 30_000 to "Rp30rb")
    }
    val effectiveDaily = if (isMonthly) settings.monthlyBudget / 30 else settings.dailyBudget
    val avgPerMeal = (effectiveDaily / 300) * 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        PangoraTopBar(title = "Langkah 2 dari 4", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg)
        ) {
            PangoraStepIndicator(totalSteps = 4, currentStep = 1)
            Spacer(Modifier.height(PangoraSpace.Lg))

            Text(
                text = "Berapa budget makanmu?",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Pangora hanya merekomendasikan menu yang muat di budget ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Spacer(Modifier.height(PangoraSpace.Lg))

            PangoraSegmentedControl(
                options = listOf("Per Hari", "Per Bulan"),
                selectedIndex = modeIndex,
                onOptionSelected = { idx ->
                    modeIndex = idx
                    onUpdate(settings.copy(isMonthly = idx == 1))
                }
            )
            Spacer(Modifier.height(PangoraSpace.Lg))

            PangoraTextField(
                value = rawText,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }
                    rawText = digits
                    val amount = digits.toIntOrNull() ?: 0
                    if (isMonthly) {
                        onUpdate(settings.copy(monthlyBudget = amount, dailyBudget = amount / 30))
                    } else {
                        onUpdate(settings.copy(dailyBudget = amount, monthlyBudget = amount * 30))
                    }
                },
                label = if (isMonthly) "Budget makan per bulan" else "Budget makan per hari",
                prefix = "Rp ",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                helperText = if (isMonthly) {
                    "Rata-rata mahasiswa: Rp600.000–900.000 per bulan"
                } else {
                    "Rata-rata mahasiswa: Rp20.000–30.000 per hari"
                }
            )

            Spacer(Modifier.height(PangoraSpace.Md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (amount, shortLabel) ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        PangoraChip(
                            text = shortLabel,
                            selected = currentAmount == amount,
                            onClick = {
                                rawText = amount.toString()
                                if (isMonthly) {
                                    onUpdate(settings.copy(monthlyBudget = amount, dailyBudget = amount / 30))
                                } else {
                                    onUpdate(settings.copy(dailyBudget = amount, monthlyBudget = amount * 30))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(PangoraSpace.Md))
            PangoraInfoBanner(
                text = "Dengan ${formatRupiah(effectiveDaily)} kamu bisa makan 3 kali sehari, rata-rata ${formatRupiah(avgPerMeal)} per makan.",
                tone = BannerTone.Success
            )

            Spacer(Modifier.height(PangoraSpace.Lg))
            Surface(
                shape = PangoraRadius.ShapeLg,
                color = Neutral0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pembagian otomatis (30% · 40% · 30%)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    SplitRow("Sarapan (30%)", formatRupiah(settings.breakfastAmount))
                    SplitRow("Makan siang (40%)", formatRupiah(settings.lunchAmount))
                    SplitRow("Makan malam (30%)", formatRupiah(settings.dinnerAmount))
                }
            }

            Spacer(Modifier.height(PangoraSpace.Md))
            Surface(
                shape = PangoraRadius.ShapeLg,
                color = Neutral0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Mode Hemat Akhir Bulan",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                        Text(
                            "Budget otomatis diperketat mulai tanggal 25.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                    PangoraToggle(
                        checked = settings.endOfMonthMode,
                        onCheckedChange = { onUpdate(settings.copy(endOfMonthMode = it)) }
                    )
                }
            }
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Lanjut", onClick = onNextClick)
        }
    }
}

@Composable
private fun SplitRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Neutral500)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
    }
}
