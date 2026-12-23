package com.pangora.app.roles.user.scan

import com.pangora.app.core.designsystem.components.PangoraPhoto
import androidx.compose.runtime.saveable.rememberSaveable
import android.media.ToneGenerator
import android.media.AudioManager
import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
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
import com.pangora.app.core.designsystem.theme.Primary400
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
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
                            if (step.durationSeconds > 0) PangoraBadge("${step.timerLabel} · ${step.durationSeconds / 60} mnt", BadgeTone.Green)
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Masuk Mode Masak", enabled = recipe.steps.isNotEmpty(), onClick = onEnterCookingMode)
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
    var soundOn by remember { mutableStateOf(true) }

    // Keep screen awake during hands-free cooking mode (Blueprint Section 4.2)
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Foto per langkah baru tersedia untuk Tumis Bayam Tempe; resep lain memakai foto masakannya sendiri.
    val stepPhotoRes = if (recipe.title.startsWith("Tumis Bayam Tempe")) {
        when (step.number) {
            1 -> R.drawable.img_cooking_step_1
            2 -> R.drawable.img_cooking_step_2
            3 -> R.drawable.img_cooking_step_3
            else -> R.drawable.img_cooking_step_4
        }
    } else recipe.imageRes

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                timerRunning = false
                if (soundOn) playTimerAlarm()
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val totalMins = step.durationSeconds / 60
    val totalSecs = step.durationSeconds % 60
    val timerProgress = if (step.durationSeconds > 0) {
        (1f - remainingSeconds.toFloat() / step.durationSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header: X · Langkah X dari 4 · Volume2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PangoraCircleIconButton(
                icon = PangoraIcons.X,
                contentDescription = "Tutup mode masak",
                onClick = onBackClick,
                size = 40.dp
            )
            Text(
                text = "Langkah ${step.number} dari ${recipe.steps.size}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
            PangoraCircleIconButton(
                icon = PangoraIcons.Volume2,
                contentDescription = if (soundOn) "Matikan suara timer" else "Nyalakan suara timer",
                iconTint = if (soundOn) Primary600 else Neutral500,
                onClick = { soundOn = !soundOn },
                size = 40.dp
            )
        }

        // 4-segment progress bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(recipe.steps.size) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(PangoraRadius.ShapePill)
                        .background(if (idx <= stepIndex) Primary600 else Neutral200)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Sm),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            // Real Figma cooking step photo + floating "Langkah X" pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(PangoraRadius.ShapeXl)
            ) {
                Image(
                    painter = painterResource(id = stepPhotoRes),
                    contentDescription = "Foto langkah ${step.number}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = PangoraRadius.ShapePill,
                    color = Primary600
                ) {
                    Text(
                        text = "Langkah ${step.number}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral0,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Instruction text
            Text(
                text = step.instruction,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                ),
                color = Neutral900
            )

            // Prep chips with Figma illustrations
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step.prepSummary.isNotBlank()) PrepChip(R.drawable.img_ilustrasi_koki, step.prepSummary)
            }

            // Dark #1B2A21 timer card matching Figma 8.9b
            if (step.durationSeconds > 0) Surface(
                shape = PangoraRadius.ShapeXl,
                color = Color(0xFF1B2A21),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PangoraIcon(PangoraIcons.Timer, contentDescription = null, tint = Primary400, size = 18.dp)
                            Text(
                                text = if (remainingSeconds == 0) "Waktu habis!" else step.timerLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Primary400
                            )
                        }
                        Text(
                            text = "dari ${totalMins.toString().padStart(2, '0')}:${totalSecs.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Neutral0.copy(alpha = 0.7f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Neutral0
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            IconButton(
                                onClick = {
                                    timerRunning = false
                                    remainingSeconds = step.durationSeconds
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Neutral0.copy(alpha = 0.16f))
                            ) {
                                PangoraIcon(PangoraIcons.RotateCcw, contentDescription = "Ulangi timer", tint = Neutral0, size = 20.dp)
                            }
                            IconButton(
                                onClick = {
                                    if (remainingSeconds == 0) remainingSeconds = step.durationSeconds
                                    timerRunning = !timerRunning
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Neutral0)
                            ) {
                                PangoraIcon(
                                    icon = if (timerRunning) PangoraIcons.Pause else PangoraIcons.Play,
                                    contentDescription = if (timerRunning) "Jeda" else "Mulai",
                                    tint = Color(0xFF1B2A21),
                                    size = 20.dp
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(PangoraRadius.ShapePill),
                        color = Primary400,
                        trackColor = Neutral0.copy(alpha = 0.16f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            PangoraInfoBanner(
                text = "Tips: jangan terlalu sering diaduk supaya bumbu meresap dan bahan tidak hancur."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PangoraIcon(PangoraIcons.SunDim, contentDescription = null, tint = Neutral500, size = 16.dp)
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "Layar tetap menyala selama mode masak",
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraOutlinedButton(
                text = "Sebelumnya",
                enabled = stepIndex > 0,
                onClick = { if (stepIndex > 0) stepIndex -= 1 },
                modifier = Modifier.weight(1f)
            )
            val isLast = stepIndex == recipe.steps.lastIndex
            PangoraPrimaryButton(
                text = if (isLast) "Selesai" else "Lanjut",
                onClick = {
                    if (isLast) onFinished() else stepIndex += 1
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Nada pendek saat timer selesai, memakai volume alarm supaya terdengar dari dapur. */
private suspend fun playTimerAlarm() {
    val tone = runCatching { ToneGenerator(AudioManager.STREAM_ALARM, 90) }.getOrNull() ?: return
    try {
        repeat(3) {
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
            delay(700)
        }
    } finally {
        tone.release()
    }
}

@Composable
private fun PrepChip(imageRes: Int, label: String) {
    Surface(
        shape = PangoraRadius.ShapePill,
        color = Primary50
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = label,
                modifier = Modifier.size(18.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Primary700,
                maxLines = 1
            )
        }
    }
}

/** Figma 8.10 Selesai Masak */
@Composable
fun CookingCompleteScreen(
    recipe: RecipeItem,
    onLogExpenseClick: () -> Unit,
    onSendRecookClick: (rating: Int) -> Unit,
    onCookAgainClick: () -> Unit,
    onBackHomeClick: () -> Unit
) {
    var recordExpense by remember { mutableStateOf(true) }
    var rating by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top-left X
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Xs)
        ) {
            PangoraCircleIconButton(
                icon = PangoraIcons.X,
                contentDescription = "Tutup",
                onClick = onBackHomeClick,
                size = 40.dp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(PangoraSpace.Sm))
            // Circular dish photo with floating party illustration
            Box(modifier = Modifier.size(154.dp)) {
                PangoraPhoto(
                    photoUrl = recipe.photoUrl,
                    imageRes = recipe.imageRes,
                    contentDescription = recipe.title,
                    modifier = Modifier
                        .size(144.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .shadow(4.dp, CircleShape),
                    shape = CircleShape,
                    color = Neutral0
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ilustrasi_pesta),
                            contentDescription = "Selesai",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(Modifier.height(PangoraSpace.Md))
            Text(
                text = "Masakanmu sudah jadi!",
                style = MaterialTheme.typography.headlineMedium,
                color = Neutral900,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${recipe.title} siap disantap.",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(PangoraSpace.Lg))

            // Unified 3-col white stat card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = PangoraSpace.Md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UnifiedStatColumn("${recipe.durationMinutes} mnt", "Waktu masak", Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(34.dp), color = Neutral100)
                    UnifiedStatColumn(formatRupiah(recipe.costPerPortion), "Biaya bahan", Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(34.dp), color = Neutral100)
                    UnifiedStatColumn(formatRupiah(recipe.savingsVsBuy), "Lebih hemat", Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(PangoraSpace.Md))

            // Unified toggle + rating card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = PangoraRadius.ShapeXl,
                color = Neutral0
            ) {
                Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Primary50),
                            contentAlignment = Alignment.Center
                        ) {
                            PangoraIcon(PangoraIcons.Receipt, contentDescription = null, tint = Primary600, size = 18.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Catat ${formatRupiah(recipe.costPerPortion)} ke budget",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Neutral900
                            )
                            Text(
                                text = "Kamu bisa cek nominalnya sebelum disimpan",
                                style = MaterialTheme.typography.labelSmall,
                                color = Neutral500
                            )
                        }
                        PangoraToggle(
                            checked = recordExpense,
                            onCheckedChange = { recordExpense = it }
                        )
                    }
                    HorizontalDivider(color = Neutral100, modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = "Gimana rasanya?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { value ->
                            PangoraIcon(
                                icon = PangoraIcons.Star,
                                contentDescription = "$value bintang",
                                tint = if (value <= rating) Accent500 else Neutral200,
                                size = 34.dp,
                                modifier = Modifier
                                    .clickable { rating = value }
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(PangoraSpace.Md))

            // Soft-green "Kirim foto recook" card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PangoraRadius.ShapeXl)
                    .clickable { onSendRecookClick(rating) },
                shape = PangoraRadius.ShapeXl,
                color = Primary50
            ) {
                Row(
                    modifier = Modifier.padding(PangoraSpace.Md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Primary100),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(PangoraIcons.Camera, contentDescription = null, tint = Primary700, size = 20.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kirim foto recook",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Primary700
                        )
                        Text(
                            text = "Bagikan hasil masakanmu ke komunitas",
                            style = MaterialTheme.typography.labelSmall,
                            color = Neutral500
                        )
                    }
                    PangoraIcon(PangoraIcons.ChevronRight, contentDescription = null, tint = Primary700, size = 20.dp)
                }
            }
            Spacer(Modifier.height(PangoraSpace.Md))
        }

        // Bottom dual CTAs: "Masak Lagi" + "Selesai"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraOutlinedButton(
                text = "Masak Lagi",
                onClick = onCookAgainClick,
                modifier = Modifier.weight(1f)
            )
            PangoraPrimaryButton(
                text = "Selesai",
                onClick = {
                    if (recordExpense) onLogExpenseClick() else onBackHomeClick()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun UnifiedStatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Primary700
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Neutral500,
            textAlign = TextAlign.Center
        )
    }
}
