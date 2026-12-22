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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextButton
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral300
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary500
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
            title = "Budget aman, makan teratur",
            description = "Isi budget harianmu sekali saja. Pangora membaginya untuk sarapan, makan siang, dan makan malam.",
            steps = listOf(
                FlowStep(PangoraIcons.Wallet, "1. Isi budget\nharian"),
                FlowStep(PangoraIcons.Utensils, "2. Dibagi per\nwaktu makan"),
                FlowStep(PangoraIcons.Bell, "3. Diingatkan\nsaat hampir\nhabis")
            ),
            hero = { BudgetHero() }
        ),
        OnboardingPageData(
            title = "Masak dari bahan di rumah",
            description = "Foto bahan yang kamu punya. Pangora mengenali bahannya, lalu mencarikan resep yang bisa langsung dimasak.",
            steps = listOf(
                FlowStep(PangoraIcons.Camera, "1. Foto bahan di\ndapur"),
                FlowStep(PangoraIcons.CircleCheck, "2. Cek bahan\nyang terbaca"),
                FlowStep(PangoraIcons.ChefHat, "3. Pilih resep\nlalu masak")
            ),
            hero = { ScanHero() }
        ),
        OnboardingPageData(
            title = "Rencana makan seminggu",
            description = "Susun menu untuk 7 hari, lalu dapatkan daftar belanja yang pas dengan budget.",
            steps = listOf(
                FlowStep(PangoraIcons.CalendarDays, "1. Susun menu\nseminggu"),
                FlowStep(PangoraIcons.ShoppingBasket, "2. Dapat daftar\nbelanja"),
                FlowStep(PangoraIcons.PiggyBank, "3. Belanja sekali,\nlebih hemat")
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
                Spacer(Modifier.height(PangoraSpace.Xs))
                page.hero()
                Spacer(Modifier.height(PangoraSpace.Lg))

                // Exact Figma page dots: 22x7 green pill + 7dp grey circles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { dotIdx ->
                        val active = dotIdx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(7.dp)
                                .width(if (active) 22.dp else 7.dp)
                                .clip(PangoraRadius.ShapePill)
                                .background(if (active) Primary500 else Neutral200)
                        )
                    }
                }

                Spacer(Modifier.height(PangoraSpace.Md))

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Neutral900,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(PangoraSpace.Xs))
                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    ),
                    color = Neutral500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = PangoraSpace.Xxs)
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
            .size(54.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = ShadowColorSmall),
        shape = RoundedCornerShape(16.dp),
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

/** Figma 1.6 Kenalan · Budget */
@Composable
private fun BudgetHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(294.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_budget),
                contentDescription = "Ilustrasi budget makan",
                modifier = Modifier.size(210.dp),
                contentScale = ContentScale.Fit
            )
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_koin,
            contentDescription = "Koin",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 40.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_target,
            contentDescription = "Target",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp, top = 30.dp)
        )
        // Bottom-right aligned white card matching Figma 1.6
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 12.dp)
                .width(226.dp)
                .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = ShadowColorSmall),
            shape = RoundedCornerShape(16.dp),
            color = Neutral0
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sisa hari ini",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Neutral500
                    )
                    Text(
                        text = "Rp17.000",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Primary600
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0.48f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(PangoraRadius.ShapePill),
                    color = Primary500,
                    trackColor = Neutral200,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
                Spacer(Modifier.height(9.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pagi 8rb",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Neutral900
                    )
                    Text(
                        text = "Siang 15rb",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Neutral900
                    )
                    Text(
                        text = "Malam 2rb",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Neutral900
                    )
                }
            }
        }
    }
}

/** Figma 1.7 Kenalan · Scan Bahan */
@Composable
private fun ScanHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(294.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_kangkung),
                contentDescription = "Ilustrasi scan bahan",
                modifier = Modifier.size(215.dp),
                contentScale = ContentScale.Fit
            )
        }
        // Rounded green corner scan brackets outside CircleShape clip matching Figma 1.7
        Canvas(
            modifier = Modifier
                .padding(top = 34.dp)
                .size(196.dp)
        ) {
                val stroke = 4.dp.toPx()
                val arcR = 14.dp.toPx()
                val arm = 22.dp.toPx()
                val w = size.width
                val h = size.height
                val c = Primary500
                val style = Stroke(width = stroke, cap = StrokeCap.Round)

                // Top-left
                drawArc(c, 180f, 90f, false, Offset(0f, 0f), Size(arcR * 2, arcR * 2), style = style)
                drawLine(c, Offset(arcR, 0f), Offset(arcR + arm, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(0f, arcR), Offset(0f, arcR + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                // Top-right
                drawArc(c, 270f, 90f, false, Offset(w - arcR * 2, 0f), Size(arcR * 2, arcR * 2), style = style)
                drawLine(c, Offset(w - arcR - arm, 0f), Offset(w - arcR, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(w, arcR), Offset(w, arcR + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                // Bottom-left
                drawArc(c, 90f, 90f, false, Offset(0f, h - arcR * 2), Size(arcR * 2, arcR * 2), style = style)
                drawLine(c, Offset(0f, h - arcR - arm), Offset(0f, h - arcR), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(arcR, h), Offset(arcR + arm, h), strokeWidth = stroke, cap = StrokeCap.Round)
                // Bottom-right
                drawArc(c, 0f, 90f, false, Offset(w - arcR * 2, h - arcR * 2), Size(arcR * 2, arcR * 2), style = style)
                drawLine(c, Offset(w - arcR - arm, h), Offset(w - arcR, h), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(c, Offset(w, h - arcR - arm), Offset(w, h - arcR), strokeWidth = stroke, cap = StrokeCap.Round)
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_telur,
            contentDescription = "Telur",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 40.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_tempe,
            contentDescription = "Tempe",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp, top = 30.dp)
        )
        // 3 bottom-right stacked white pills with outlined green CircleCheck
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 26.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            listOf("Bayam", "Tempe", "Telur").forEach { item ->
                Surface(
                    shape = PangoraRadius.ShapePill,
                    color = Neutral0,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PangoraIcon(
                            icon = PangoraIcons.CircleCheck,
                            contentDescription = null,
                            tint = Primary600,
                            size = 16.dp
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Neutral900
                        )
                    }
                }
            }
        }
    }
}

/** Figma 1.8 Kenalan · Rencana Makan */
@Composable
private fun MealPlanHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(294.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(Primary100.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_calendar),
                contentDescription = "Ilustrasi rencana makan",
                modifier = Modifier
                    .size(215.dp)
                    .offset(y = (-8).dp),
                contentScale = ContentScale.Fit
            )
        }
        FloatingMiniChip(
            imageRes = R.drawable.img_float_pagi,
            contentDescription = "Pagi",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 40.dp)
        )
        FloatingMiniChip(
            imageRes = R.drawable.img_float_malam,
            contentDescription = "Malam",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp, top = 30.dp)
        )
        // Centered bottom white card matching Figma 1.8
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .width(258.dp)
                .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = ShadowColorSmall),
            shape = RoundedCornerShape(16.dp),
            color = Neutral0
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("S", "S", "R", "K", "J", "S", "M").forEachIndexed { idx, d ->
                        val isActive = idx == 0
                        val hasPlan = idx in 1..3
                        Column(
                            modifier = Modifier
                                .width(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isActive) Primary500 else Neutral100)
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isActive) Neutral0 else Neutral900
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> Neutral0
                                            hasPlan -> Primary500
                                            else -> Neutral300
                                        }
                                    )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PangoraIcon(
                            icon = PangoraIcons.ShoppingBasket,
                            contentDescription = null,
                            tint = Primary600,
                            size = 14.dp
                        )
                        Text(
                            text = "Belanja seminggu",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = Neutral500
                        )
                    }
                    Text(
                        text = "Rp142.000",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Primary600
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
            .shadow(6.dp, PangoraRadius.ShapeXl, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeXl,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { idx, step ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Primary50),
                        contentAlignment = Alignment.Center
                    ) {
                        PangoraIcon(
                            icon = step.icon,
                            contentDescription = null,
                            tint = Primary600,
                            size = 22.dp
                        )
                    }
                    Text(
                        text = step.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        ),
                        color = Neutral900,
                        textAlign = TextAlign.Center
                    )
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier.height(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
}
