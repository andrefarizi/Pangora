package com.pangora.app.roles.user.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraBudgetRing
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.model.MenuItem

/** Figma 5.5 Info Gizi */
@Composable
fun NutritionInfoScreen(
    menu: MenuItem,
    onBackClick: () -> Unit
) {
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
            Text(menu.title, style = MaterialTheme.typography.titleLarge, color = Neutral900)
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
                ) {
                    PangoraBudgetRing(
                        percentage = ((menu.calories / 2000f) * 100).toInt(),
                        size = 110.dp,
                        progressColor = Primary600
                    )
                    Column {
                        Text("${menu.calories}", style = MaterialTheme.typography.headlineLarge, color = Neutral900)
                        Text("kkal per porsi", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                        Text("≈ ${(menu.calories * 100) / 2000}% kebutuhan harian", style = MaterialTheme.typography.labelSmall, color = Primary600)
                    }
                }
            }

            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Text("Rincian Makronutrisi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    MacroRow("Karbohidrat", "${menu.carbsG} g · 51%", 0.51f, Accent500)
                    MacroRow("Protein", "${menu.proteinG} g · 23%", 0.23f, Primary500)
                    MacroRow("Lemak", "${menu.fatG} g · 26%", 0.26f, SemanticInfo)
                    MacroRow("Serat", "${menu.fiberG} g", 0.28f, Primary600)
                }
            }

            PangoraInfoBanner(
                text = "Komposisi protein dan serat menu ini cocok untuk menjaga kenyang lebih lama dengan biaya hemat."
            )
            Spacer(Modifier.height(PangoraSpace.Lg))
        }
    }
}

@Composable
private fun MacroRow(label: String, value: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
            color = color,
            trackColor = Neutral100,
            strokeCap = StrokeCap.Round
        )
    }
}
