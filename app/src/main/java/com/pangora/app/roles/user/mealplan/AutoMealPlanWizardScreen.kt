package com.pangora.app.roles.user.mealplan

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraBudgetRing
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import kotlinx.coroutines.delay

private enum class AutoPlanStep { FORM, GENERATING, PREVIEW }

/**
 * Implements Figma frames:
 * - 10.2 Buat Rencana Otomatis
 * - 10.3 Menyusun Rencana
 * - 10.4 Pratinjau Rencana
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoMealPlanWizardScreen(
    onBackClick: () -> Unit,
    onApplyPlan: () -> Unit
) {
    var step by remember { mutableStateOf(AutoPlanStep.FORM) }
    var daysCount by remember { mutableIntStateOf(7) }
    var usePantry by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(0) }

    LaunchedEffect(step) {
        if (step == AutoPlanStep.GENERATING) {
            progress = 20
            delay(400)
            progress = 55
            delay(450)
            progress = 80
            delay(450)
            progress = 100
            delay(300)
            step = AutoPlanStep.PREVIEW
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = when (step) {
                AutoPlanStep.FORM -> "Buat Rencana Otomatis"
                AutoPlanStep.GENERATING -> "Menyusun Rencana"
                AutoPlanStep.PREVIEW -> "Pratinjau Rencana"
            },
            onBackClick = onBackClick
        )

        when (step) {
            AutoPlanStep.FORM -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Text(
                        "Atur sekali, Pangora susun menunya. Semua bisa diubah lagi setelah rencana jadi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500
                    )
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("1. Untuk berapa hari?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3, 5, 7).forEach { d ->
                                    PangoraChip("$d hari", selected = daysCount == d, onClick = { daysCount = d })
                                }
                            }
                        }
                    }
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(PangoraSpace.Md), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("2. Gunakan bahan di dapur", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text("Telur, tempe, dan bayam dari hasil scan.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                            }
                            PangoraToggle(checked = usePantry, onCheckedChange = { usePantry = it })
                        }
                    }
                }
                Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
                    PangoraPrimaryButton(text = "Susun Rencana ($daysCount hari)", onClick = { step = AutoPlanStep.GENERATING })
                }
            }

            AutoPlanStep.GENERATING -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(PangoraSpace.Lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PangoraBudgetRing(percentage = progress, size = 132.dp, progressColor = Primary600)
                    Spacer(Modifier.height(PangoraSpace.Lg))
                    Text("Menyusun rencanamu…", style = MaterialTheme.typography.headlineSmall, color = Neutral900)
                    Text("Biasanya kurang dari 10 detik.", style = MaterialTheme.typography.bodySmall, color = Neutral500, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(PangoraSpace.Lg))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ChecklistLine("Menyesuaikan budget Rp25.000/hari", progress >= 20)
                        ChecklistLine("Memakai bahan: telur, tempe, bayam", progress >= 55)
                        ChecklistLine("Memilih ${daysCount * 3} menu yang bervariasi", progress >= 80)
                        ChecklistLine("Membuat daftar belanja", progress >= 100)
                    }
                }
            }

            AutoPlanStep.PREVIEW -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PangoraBadge("$daysCount hari · ${daysCount * 3} menu", BadgeTone.Green)
                            Text("Total belanja ≈ Rp142.000", style = MaterialTheme.typography.headlineSmall, color = Primary700)
                            Text("Rata-rata Rp20.300/hari, hemat Rp33.000 dari budget", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                    }
                    listOf(
                        Triple("Senin, 16 November", "Rp19.500", "Bubur Ayam · Telur Balado · Orek Tempe"),
                        Triple("Selasa, 17 November", "Rp20.000", "Telur Dadar · Soto Ayam · Mie Kuah"),
                        Triple("Rabu, 18 November", "Rp21.500", "Bubur Ayam · Gado-gado · Cah Kangkung")
                    ).forEach { (date, cost, summary) ->
                        Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(PangoraSpace.Md),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("$date · $cost", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                    Text(summary, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                }
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Tukar", tint = Primary700)
                            }
                        }
                    }
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(PangoraSpace.Md), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bahan yang perlu dibeli", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text("16 item", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                    }
                }
                Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
                    PangoraPrimaryButton(text = "Terapkan Rencana", onClick = onApplyPlan)
                }
            }
        }
    }
}

@Composable
private fun ChecklistLine(text: String, done: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (done) Primary600 else Neutral100,
            modifier = Modifier.size(20.dp)
        )
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (done) Neutral900 else Neutral500)
    }
}
