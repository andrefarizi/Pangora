package com.pangora.app.roles.guest.splash

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPageDots
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextButton
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral300
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
import kotlinx.coroutines.launch

private data class FlowStep(
    @param:DrawableRes val icon: Int,
    val label: String
)

private data class OnboardingPageData(
    val title: String,
    val description: String,
    val steps: List<FlowStep>,
    val hero: @Composable () -> Unit
)

/**
 * Implements Figma frames:
 * - 1.6 Kenalan · Budget
 * - 1.7 Kenalan · Scan Bahan
 * - 1.8 Kenalan · Rencana Makan
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onBackClick: () -> Unit = onFinished,
    onLoginClick: () -> Unit = onFinished
) {
    val pages = listOf(
        OnboardingPageData(
            title = "Budget aman,\nmakan teratur",
            description = "Isi budget harianmu sekali saja. Pangora membaginya untuk sarapan, makan siang, dan makan malam.",
            steps = listOf(
                FlowStep(PangoraIcons.Wallet, "Atur budget"),
                FlowStep(PangoraIcons.Utensils, "Pilih menu"),
                FlowStep(PangoraIcons.Bell, "Dipantau")
            ),
            hero = { BudgetHero() }
        ),
        OnboardingPageData(
            title = "Masak dari bahan\ndi rumah",
            description = "Foto bahan yang kamu punya. Pangora mengenali bahannya, lalu mencarikan resep yang bisa langsung dimasak.",
            steps = listOf(
                FlowStep(PangoraIcons.Camera, "Foto bahan"),
                FlowStep(PangoraIcons.CircleCheck, "Cek bahan"),
                FlowStep(PangoraIcons.ChefHat, "Masak")
            ),
            hero = { ScanHero() }
        ),
        OnboardingPageData(
            title = "Rencana makan\nseminggu beres",
            description = "Susun menu otomatis sesuai budget dan selera, lengkap dengan daftar belanja mingguan.",
            steps = listOf(
                FlowStep(PangoraIcons.CalendarDays, "Susun 7 hari"),
                FlowStep(PangoraIcons.ShoppingBasket, "Daftar belanja"),
                FlowStep(PangoraIcons.PiggyBank, "Lebih hemat")
            ),
            hero = { MealPlanHero() }
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = PangoraSpace.Lg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = PangoraSpace.Sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PangoraCircleIconButton(
                icon = PangoraIcons.ArrowLeft,
                contentDescription = "Kembali",
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    } else {
                        onBackClick()
                    }
                }
            )
            Text(
                text = "Lewati",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Primary700,
                modifier = Modifier
                    .clip(PangoraRadius.ShapePill)
                    .clickable(onClick = onFinished)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(PangoraSpace.Sm))
                page.hero()
                Spacer(Modifier.height(PangoraSpace.Lg))

                PangoraPageDots(total = pages.size, current = pagerState.currentPage)
                Spacer(Modifier.height(PangoraSpace.Md))

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Neutral900,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(PangoraSpace.Xs))
                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = PangoraSpace.Xs)
                )
                Spacer(Modifier.height(PangoraSpace.Lg))

                FlowStepsCard(steps = page.steps)
                Spacer(Modifier.height(PangoraSpace.Md))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = PangoraSpace.Md, top = PangoraSpace.Xs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PangoraPrimaryButton(
                text = if (isLast) "Buat Akun Gratis" else "Lanjut",
                onClick = {
                    if (isLast) {
                        onFinished()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                }
            )
            if (isLast) {
                Spacer(Modifier.height(PangoraSpace.Xxs))
                PangoraTextButton(
                    text = "Aku sudah punya akun",
                    onClick = onLoginClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FloatingMiniChip(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(48.dp)
            .shadow(6.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun BudgetHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(276.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(214.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_budget),
                contentDescription = "Ilustrasi budget makan",
                modifier = Modifier.size(172.dp),
                contentScale = ContentScale.Fit
            )
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_koin,
            contentDescription = "Koin",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 26.dp, top = 18.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_target,
            contentDescription = "Target",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 22.dp, top = 46.dp)
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.92f)
                .shadow(8.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
            shape = PangoraRadius.ShapeLg,
            color = Neutral0
        ) {
            Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sisa hari ini", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    Text(
                        "Rp17.000",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Primary700
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0.32f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(PangoraRadius.ShapePill),
                    color = Accent500,
                    trackColor = Neutral100,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }
    }
}

@Composable
private fun ScanHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(276.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(226.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_kangkung),
                contentDescription = "Ilustrasi scan bahan",
                modifier = Modifier.size(172.dp),
                contentScale = ContentScale.Fit
            )
            // Green corner scan brackets
            Canvas(modifier = Modifier.size(176.dp)) {
                val stroke = 3.5.dp.toPx()
                val len = 24.dp.toPx()
                val w = size.width
                val h = size.height
                val c = Primary600
                // Top-left
                drawLine(c, Offset(0f, len), Offset(0f, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(0f, 0f), Offset(len, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                // Top-right
                drawLine(c, Offset(w - len, 0f), Offset(w, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(w, 0f), Offset(w, len), strokeWidth = stroke, cap = StrokeCap.Round)
                // Bottom-left
                drawLine(c, Offset(0f, h - len), Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(0f, h), Offset(len, h), strokeWidth = stroke, cap = StrokeCap.Round)
                // Bottom-right
                drawLine(c, Offset(w - len, h), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(w, h - len), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_telur,
            contentDescription = "Telur",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 26.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_tempe,
            contentDescription = "Tempe",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 30.dp, bottom = 26.dp)
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Bayam", "Tempe", "Telur").forEach { item ->
                Surface(
                    shape = PangoraRadius.ShapePill,
                    color = Neutral0,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Primary600),
                            contentAlignment = Alignment.Center
                        ) {
                            PangoraIcon(PangoraIcons.Check, contentDescription = null, tint = Neutral0, size = 11.dp)
                        }
                        Text(
                            text = item,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealPlanHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(276.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(214.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_calendar),
                contentDescription = "Ilustrasi rencana makan",
                modifier = Modifier.size(172.dp),
                contentScale = ContentScale.Fit
            )
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_pagi,
            contentDescription = "Pagi",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 20.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_malam,
            contentDescription = "Malam",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 22.dp, top = 46.dp)
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.92f)
                .shadow(8.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
            shape = PangoraRadius.ShapeLg,
            color = Neutral0
        ) {
            Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("S", "S", "R", "K", "J", "S", "M").forEachIndexed { idx, d ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(PangoraRadius.ShapeMd)
                                .background(if (idx == 4) Primary600 else Primary50),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (idx == 4) Neutral0 else Primary700
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Belanja seminggu", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    Text(
                        "Rp142.000",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Primary700
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowStepsCard(steps: List<FlowStep>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeXl,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { idx, step ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Primary50),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(step.icon, contentDescription = null, tint = Primary600, size = 20.dp)
                    }
                    Text(
                        text = step.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = Neutral900,
                        textAlign = TextAlign.Center
                    )
                }
                if (idx < steps.lastIndex) {
                    PangoraIcon(
                        icon = PangoraIcons.ChevronRight,
                        contentDescription = null,
                        tint = Neutral300,
                        size = 16.dp
                    )
                }
            }
        }
    }
}
