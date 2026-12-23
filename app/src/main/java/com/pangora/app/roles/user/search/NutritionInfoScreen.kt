package com.pangora.app.roles.user.search

import kotlin.math.roundToInt
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraMacroDonutChart
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.model.MenuItem

/** Figma 5.5 Info Gizi */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionInfoScreen(
    menu: MenuItem,
    onBackClick: () -> Unit
) {
    // Porsi energi tiap zat gizi: karbohidrat dan protein 4 kkal/g, lemak 9 kkal/g.
    val energy = (menu.carbsG * 4 + menu.proteinG * 4 + menu.fatG * 9).coerceAtLeast(1).toFloat()
    val carbsPct = menu.carbsG * 4 / energy
    val proteinPct = menu.proteinG * 4 / energy
    val fatPct = menu.fatG * 9 / energy
    fun percent(value: Float) = "${(value * 100).roundToInt()}%"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Info Gizi", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            // Top mini menu card matching Figma 5.5
            Surface(
                shape = PangoraRadius.ShapeLg,
                color = Neutral0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Image(
                        painter = painterResource(id = menu.imageRes),
                        contentDescription = menu.title,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(PangoraRadius.ShapeMd),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = menu.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900,
                            maxLines = 1
                        )
                        Text(
                            text = "1 porsi · ${menu.calories} kkal",
                            style = MaterialTheme.typography.bodySmall,
                            color = Neutral500
                        )
                    }
                }
            }

            // 3-segment Macro Donut Chart
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
                ) {
                    PangoraMacroDonutChart(
                        centerValue = "${menu.calories}",
                        centerLabel = "kkal",
                        carbsPercent = carbsPct,
                        proteinPercent = proteinPct,
                        fatPercent = fatPct,
                        size = 128.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        MacroLegendRow(Accent500, "Karbohidrat", "${menu.carbsG} g (${percent(carbsPct)})")
                        MacroLegendRow(Primary600, "Protein", "${menu.proteinG} g (${percent(proteinPct)})")
                        MacroLegendRow(SemanticInfo, "Lemak", "${menu.fatG} g (${percent(fatPct)})")
                    }
                }
            }

            // Dibanding kebutuhan harian
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Text(
                        "Dibanding kebutuhan harian",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    MacroBarRow("Kalori", "${menu.calories} / 2.100 kkal", (menu.calories / 2100f).coerceIn(0f, 1f))
                    MacroBarRow("Protein", "${menu.proteinG} / 60 g", (menu.proteinG / 60f).coerceIn(0f, 1f))
                    MacroBarRow("Karbohidrat", "${menu.carbsG} / 300 g", (menu.carbsG / 300f).coerceIn(0f, 1f))
                    MacroBarRow("Lemak", "${menu.fatG} / 67 g", (menu.fatG / 67f).coerceIn(0f, 1f))
                    MacroBarRow("Serat", "${menu.fiberG} / 30 g", (menu.fiberG / 30f).coerceIn(0f, 1f))
                }
            }

            // Dietary pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                menu.tags.forEach { PangoraBadge(it, BadgeTone.Green) }
            }

            PangoraInfoBanner(
                text = "Angka gizi adalah perkiraan untuk 1 porsi."
            )
            Spacer(Modifier.height(PangoraSpace.Lg))
        }
    }
}

@Composable
private fun MacroLegendRow(color: Color, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Neutral500)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
        }
    }
}

@Composable
private fun MacroBarRow(label: String, value: String, progress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral500)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
            color = Primary600,
            trackColor = Neutral100,
            strokeCap = StrokeCap.Round
        )
    }
}
