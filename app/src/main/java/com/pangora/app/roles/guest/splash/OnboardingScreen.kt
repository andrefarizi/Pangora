package com.pangora.app.roles.guest.splash

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraPageDots
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Accent500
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
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val title: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val previewContent: @Composable () -> Unit
)

/**
 * Implements Figma frames:
 * - 1.6 Kenalan · Budget
 * - 1.7 Kenalan · Scan Bahan
 * - 1.8 Kenalan · Rencana Makan
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            title = "Budget aman,\nmakan teratur",
            description = "Isi budget harianmu sekali saja. Pangora membaginya untuk sarapan, makan siang, dan makan malam.",
            imageRes = R.drawable.img_onboarding_budget,
            previewContent = { BudgetPreviewCard() }
        ),
        OnboardingPage(
            title = "Masak dari bahan\ndi rumah",
            description = "Foto bahan yang kamu punya. Pangora mengenali bahannya, lalu mencarikan resep yang bisa langsung dimasak.",
            imageRes = R.drawable.img_onboarding_kangkung,
            previewContent = { ScanPreviewCard() }
        ),
        OnboardingPage(
            title = "Rencana makan\nseminggu beres",
            description = "Susun menu otomatis sesuai budget dan selera, lengkap dengan daftar belanja mingguan.",
            imageRes = R.drawable.img_onboarding_calendar,
            previewContent = { MealPlanPreviewCard() }
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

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
            horizontalArrangement = Arrangement.End
        ) {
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
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .background(Primary100.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = page.imageRes),
                        contentDescription = page.title,
                        modifier = Modifier.size(175.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(PangoraSpace.Md))

                page.previewContent()

                Spacer(Modifier.height(PangoraSpace.Xl))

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
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = PangoraSpace.Lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PangoraPageDots(total = pages.size, current = pagerState.currentPage)
            Spacer(Modifier.height(PangoraSpace.Lg))
            val isLast = pagerState.currentPage == pages.lastIndex
            PangoraPrimaryButton(
                text = if (isLast) "Lanjut Atur Profil" else "Lanjut",
                onClick = {
                    if (isLast) {
                        onFinished()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                }
            )
        }
    }
}

@Composable
private fun BudgetPreviewCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .shadow(4.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(modifier = Modifier.padding(PangoraSpace.Md)) {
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
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PangoraBadge("Pagi 8rb", BadgeTone.Green)
                PangoraBadge("Siang 15rb", BadgeTone.Yellow)
                PangoraBadge("Malam 2rb", BadgeTone.Neutral)
            }
        }
    }
}

@Composable
private fun ScanPreviewCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .shadow(4.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(
            modifier = Modifier.padding(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PangoraBadge("Bayam", BadgeTone.Green)
                PangoraBadge("Tempe", BadgeTone.Yellow)
                PangoraBadge("Telur", BadgeTone.Orange)
            }
            Text(
                "1. Foto bahan di dapur   →   2. Cek bahan terbaca",
                style = MaterialTheme.typography.labelSmall,
                color = Neutral500
            )
        }
    }
}

@Composable
private fun MealPlanPreviewCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .shadow(4.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(modifier = Modifier.padding(PangoraSpace.Md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("S", "S", "R", "K", "J", "S", "M").forEachIndexed { idx, d ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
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
            Spacer(Modifier.height(10.dp))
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
