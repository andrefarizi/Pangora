package com.pangora.app.roles.guest.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOtpInput
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700
import kotlinx.coroutines.delay

/** Figma 2.2 Verifikasi Kode */
@Composable
fun VerifyOtpScreen(
    email: String,
    onBackClick: () -> Unit,
    onVerified: () -> Unit,
    onResendClick: () -> Unit,
    onVerifyCode: ((String) -> Unit)? = null
) {
    var code by remember { mutableStateOf("4829") }
    var secondsLeft by remember { mutableIntStateOf(42) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = PangoraSpace.Lg)
    ) {
        Spacer(Modifier.height(PangoraSpace.Sm))
        PangoraCircleIconButton(
            icon = PangoraIcons.ArrowLeft,
            contentDescription = "Kembali",
            onClick = onBackClick
        )
        Spacer(Modifier.height(PangoraSpace.Lg))

        Text(
            text = "Cek email kamu",
            style = MaterialTheme.typography.headlineMedium,
            color = Neutral900
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Kami kirim kode 4 digit ke $email",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500
        )
        Spacer(Modifier.height(PangoraSpace.Xxl))

        PangoraOtpInput(
            code = code,
            onCodeChange = { code = it },
            length = 4
        )
        Spacer(Modifier.height(PangoraSpace.Lg))

        if (secondsLeft > 0) {
            val formatted = "00:${secondsLeft.toString().padStart(2, '0')}"
            Text(
                text = "Belum terima kode? Kirim ulang dalam $formatted",
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            Text(
                text = "Kirim ulang kode",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Primary700,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        secondsLeft = 42
                        onResendClick()
                    }
            )
        }

        Spacer(Modifier.height(PangoraSpace.Xl))
        PangoraPrimaryButton(
            text = "Verifikasi",
            enabled = code.length == 4,
            onClick = {
                if (onVerifyCode != null) onVerifyCode(code)
                else onVerified()
            }
        )
    }
}
