package com.pangora.app.roles.user.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.sp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.RecipeItem
import kotlinx.coroutines.delay

/** Figma 8.8 Cara Masak */
@Composable
fun CookingOverviewScreen(
    recipe: RecipeItem,
    onBackClick: () -> Unit,
    onEnterCookingMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Cara Masak", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Text(recipe.title, style = MaterialTheme.typography.titleLarge, color = Neutral900)
            Text("${recipe.steps.size} langkah · ± ${recipe.durationMinutes} menit", style = MaterialTheme.typography.bodySmall, color = Neutral500)
            Spacer(Modifier.height(4.dp))
            recipe.steps.forEach { step ->
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(Primary600),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${step.number}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral0)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(step.instruction, style = MaterialTheme.typography.bodyMedium, color = Neutral900)
                            PangoraBadge("${step.timerLabel} · ${step.durationSeconds / 60} mnt", BadgeTone.Green)
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Masuk Mode Masak", onClick = onEnterCookingMode)
        }
    }
}

/**
 * Implements Figma frames:
 * - 8.9a Mode Masak · Langkah 1
 * - 8.9b Mode Masak · Langkah 2
 * - 8.9c Mode Masak · Langkah 3
 * - 8.9d Mode Masak · Langkah 4
 */
@Composable
fun CookingModeScreen(
    recipe: RecipeItem,
    onBackClick: () -> Unit,
    onFinished: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val step = recipe.steps.getOrElse(stepIndex) { recipe.steps.first() }
    var remainingSeconds by remember(stepIndex) { mutableIntStateOf(step.durationSeconds) }
    var timerRunning by remember(stepIndex) { mutableStateOf(false) }

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val totalMins = step.durationSeconds / 60
    val totalSecs = step.durationSeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(
            title = "Langkah ${step.number} dari ${recipe.steps.size}",
            onBackClick = onBackClick
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
        ) {
            LinearProgressIndicator(
                progress = { (stepIndex + 1).toFloat() / recipe.steps.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
                color = Primary600,
                trackColor = Neutral100,
                strokeCap = StrokeCap.Round
            )

            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraBadge("Langkah ${step.number}", BadgeTone.Green)
                    Text(
                        text = step.instruction,
                        style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 30.sp),
                        color = Neutral900
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Siapkan untuk langkah ini", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                    Row(
                        modifier = Modifier
                            .clip(PangoraRadius.ShapeMd)
                            .background(Primary50)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(step.prepSummary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Primary700)
                    }
                }
            }

            // Countdown timer card
            Surface(shape = PangoraRadius.ShapeXl, color = Accent100.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(step.timerLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text(
                        text = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                        color = Neutral900
                    )
                    Text(
                        "dari ${totalMins.toString().padStart(2, '0')}:${totalSecs.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        IconButton(
                            onClick = { timerRunning = !timerRunning },
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Primary600)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (timerRunning) "Jeda" else "Mulai",
                                tint = Neutral0
                            )
                        }
                        IconButton(
                            onClick = {
                                timerRunning = false
                                remainingSeconds = step.durationSeconds
                            },
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Neutral0)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = Neutral900)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PangoraSpace.Lg),
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            if (stepIndex > 0) {
                PangoraOutlinedButton(
                    text = "Sebelumnya",
                    onClick = { stepIndex -= 1 },
                    modifier = Modifier.weight(1f)
                )
            }
            val isLast = stepIndex == recipe.steps.lastIndex
            PangoraPrimaryButton(
                text = if (isLast) "Selesai Masak" else "Langkah Berikutnya",
                onClick = {
                    if (isLast) onFinished() else stepIndex += 1
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Figma 8.10 Selesai Masak */
@Composable
fun CookingCompleteScreen(
    recipe: RecipeItem,
    onLogExpenseClick: () -> Unit,
    onSendRecookClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(PangoraSpace.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.8f))
        Box(
            modifier = Modifier.size(104.dp).clip(CircleShape).background(Primary100),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Primary600, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(PangoraSpace.Lg))
        Text("Masakanmu sudah jadi!", style = MaterialTheme.typography.headlineMedium, color = Neutral900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "${recipe.title} siap disantap. Ini ringkasan masakmu hari ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(PangoraSpace.Lg))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompleteStatTile("${recipe.durationMinutes} mnt", "Waktu masak", Modifier.weight(1f))
            CompleteStatTile(formatRupiah(recipe.costPerPortion), "Biaya bahan", Modifier.weight(1f))
            CompleteStatTile(formatRupiah(recipe.savingsVsBuy), "Lebih hemat", Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        PangoraPrimaryButton(text = "Catat Pengeluaran", onClick = onLogExpenseClick)
        Spacer(Modifier.height(PangoraSpace.Xs))
        PangoraOutlinedButton(text = "Kirim Foto Recook", onClick = onSendRecookClick)
        Spacer(Modifier.height(PangoraSpace.Xs))
        Text(
            text = "Kembali ke Beranda",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Primary700,
            modifier = Modifier
                .clickable(onClick = onBackHomeClick)
                .padding(8.dp)
        )
    }
}

@Composable
private fun CompleteStatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = PangoraRadius.ShapeLg, color = Neutral0) {
        Column(modifier = Modifier.padding(PangoraSpace.Sm), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Neutral500, textAlign = TextAlign.Center)
        }
    }
}
