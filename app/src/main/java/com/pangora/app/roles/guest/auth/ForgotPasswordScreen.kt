package com.pangora.app.roles.guest.auth

import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraOtpInput
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.saveable.rememberSaveable
import com.pangora.app.core.util.isValidEmail
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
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
import com.pangora.app.core.designsystem.components.PangoraIcons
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
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onRequestCode: (email: String, onSent: () -> Unit) -> Unit,
    onResetPassword: (email: String, code: String, newPassword: String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var codeSent by rememberSaveable { mutableStateOf(false) }
    var code by rememberSaveable { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    val emailError = email.isNotBlank() && !isValidEmail(email)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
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
            text = "Lupa kata sandi?",
            style = MaterialTheme.typography.headlineMedium,
            color = Neutral900
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Masukkan email akunmu. Kami kirim kode untuk membuat kata sandi baru.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500
        )
        Spacer(Modifier.height(PangoraSpace.Xl))

        PangoraTextField(
            value = email,
            onValueChange = {
                email = it
                codeSent = false
            },
            label = "Email",
            placeholder = "contoh@email.com",
            leadingIcon = PangoraIcons.Mail,
            isError = emailError,
            helperText = if (emailError) "Format email belum benar" else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(PangoraSpace.Lg))

        if (codeSent) {
            PangoraInfoBanner(
                text = "Kalau $email terdaftar, kode 4 digit sudah dikirim ke sana. Cek juga folder spam.",
                tone = BannerTone.Success
            )
            Spacer(Modifier.height(PangoraSpace.Lg))
            PangoraOtpInput(code = code, onCodeChange = { code = it }, length = 4)
            Spacer(Modifier.height(PangoraSpace.Lg))
            PangoraTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "Kata sandi baru",
                placeholder = "Minimal 8 karakter",
                leadingIcon = PangoraIcons.Lock,
                isPassword = true,
                helperText = "Minimal 8 karakter"
            )
            Spacer(Modifier.height(PangoraSpace.Lg))
            PangoraPrimaryButton(
                text = if (isBusy) "Menyimpan…" else "Simpan Kata Sandi Baru",
                enabled = code.length == 4 && newPassword.length >= 8 && !isBusy,
                onClick = { onResetPassword(email.trim(), code, newPassword) }
            )
            Spacer(Modifier.height(PangoraSpace.Xs))
            PangoraOutlinedButton(
                text = "Kirim Ulang Kode",
                enabled = !isBusy,
                onClick = { onRequestCode(email.trim()) { code = "" } }
            )
        } else {
            PangoraPrimaryButton(
                text = if (isBusy) "Mengirim…" else "Kirim Kode Reset",
                enabled = isValidEmail(email) && !isBusy,
                onClick = { onRequestCode(email.trim()) { codeSent = true } }
            )
        }
        Spacer(Modifier.height(PangoraSpace.Lg))
    }
}
