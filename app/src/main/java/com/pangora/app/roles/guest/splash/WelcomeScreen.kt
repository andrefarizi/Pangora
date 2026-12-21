package com.pangora.app.roles.guest.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraBudgetChipSmall
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextButton
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

/** Figma 1.5 Selamat Datang */
@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = PangoraSpace.Lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.6f))

        Box(
            modifier = Modifier
                .size(310.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(258.dp)
                    .clip(CircleShape)
                    .background(Primary100.copy(alpha = 0.7f))
            )
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_bowl),
                contentDescription = "Ilustrasi semangkuk nasi lauk sehat",
                modifier = Modifier.size(240.dp),
                contentScale = ContentScale.Fit
            )
            FloatingIconChip(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 24.dp, start = 4.dp),
                icon = { Icon(Icons.Rounded.Eco, contentDescription = null, tint = Primary600, modifier = Modifier.size(24.dp)) }
            )
            FloatingIconChip(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 2.dp),
                icon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Primary600, modifier = Modifier.size(24.dp)) }
            )
            FloatingIconChip(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 24.dp, start = 14.dp),
                icon = { Icon(Icons.Rounded.Egg, contentDescription = null, tint = Accent500, modifier = Modifier.size(24.dp)) }
            )
            PangoraBudgetChipSmall(
                priceText = "≈ Rp15.000",
                badgeText = "Hemat",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 18.dp, end = 4.dp)
            )
        }

        Spacer(Modifier.height(PangoraSpace.Xl))

        Text(
            text = "Makan sehat,\nnggak harus mahal",
            style = MaterialTheme.typography.headlineLarge,
            color = Neutral900,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(PangoraSpace.Sm))

        Text(
            text = "Pangora bantu kamu pilih menu bergizi yang pas dengan budget harianmu, mau masak sendiri atau beli jadi.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = PangoraSpace.Xs)
        )

        Spacer(Modifier.weight(1f))

        PangoraPrimaryButton(
            text = "Mulai Sekarang",
            onClick = onStartClick
        )
        Spacer(Modifier.height(PangoraSpace.Xs))
        PangoraTextButton(
            text = "Aku sudah punya akun",
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(PangoraSpace.Md))
    }
}

@Composable
private fun FloatingIconChip(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .size(52.dp)
            .shadow(4.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
