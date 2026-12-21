package com.pangora.app.roles.guest.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BannerTone
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace

/** Figma 2.4 Lupa Kata Sandi */
@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit,
    onSendResetLink: (String) -> Unit
) {
    var email by remember { mutableStateOf("raka@email.com") }
    var linkSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = PangoraSpace.Lg)
    ) {
        Spacer(Modifier.height(PangoraSpace.Sm))
        PangoraCircleIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Kembali",
            onClick = onBackClick
        )
        Spacer(Modifier.height(PangoraSpace.Lg))

        Text(
            text = "Lupa kata sandi?",
            style = MaterialTheme.typography.headlineMedium,
            color = Neutral900
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Masukkan email akunmu. Kami kirim link untuk membuat kata sandi baru.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500
        )
        Spacer(Modifier.height(PangoraSpace.Xl))

        PangoraTextField(
            value = email,
            onValueChange = {
                email = it
                linkSent = false
            },
            label = "Email",
            placeholder = "contoh@email.com",
            leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(PangoraSpace.Lg))

        if (linkSent) {
            PangoraInfoBanner(
                text = "Link reset kata sandi telah dikirim ke $email. Cek kotak masuk atau folder spam kamu.",
                tone = BannerTone.Success
            )
            Spacer(Modifier.height(PangoraSpace.Lg))
        }

        PangoraPrimaryButton(
            text = if (linkSent) "Kirim Ulang Link" else "Kirim Link Reset",
            enabled = email.isNotBlank(),
            onClick = {
                linkSent = true
                onSendResetLink(email.trim())
            }
        )
    }
}
