package com.pangora.app.roles.guest.auth

import androidx.compose.runtime.saveable.rememberSaveable
import com.pangora.app.core.util.isValidEmail
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraCheckboxRow
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700

/** Figma 2.1 Daftar */
@Composable
fun RegisterScreen(
    onBackClick: () -> Unit,
    isBusy: Boolean,
    onLoginClick: () -> Unit,
    onRegisterSubmit: (name: String, email: String, password: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val emailError = email.isNotBlank() && !isValidEmail(email)
    var agreed by remember { mutableStateOf(false) }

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
            text = "Buat akun Pangora",
            style = MaterialTheme.typography.headlineMedium,
            color = Neutral900
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Gratis. Daftar dulu supaya menu dan budgetmu tersimpan.",
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500
        )
        Spacer(Modifier.height(PangoraSpace.Xl))

        PangoraTextField(
            value = name,
            onValueChange = { name = it },
            label = "Nama lengkap",
            placeholder = "Masukkan nama lengkap",
            leadingIcon = PangoraIcons.UserRound
        )
        Spacer(Modifier.height(PangoraSpace.Md))
        PangoraTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            placeholder = "contoh@email.com",
            leadingIcon = PangoraIcons.Mail,
            isError = emailError,
            helperText = if (emailError) "Format email belum benar" else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(PangoraSpace.Md))
        PangoraTextField(
            value = password,
            onValueChange = { password = it },
            label = "Kata sandi",
            placeholder = "Minimal 8 karakter",
            leadingIcon = PangoraIcons.Lock,
            isPassword = true,
            helperText = "Minimal 8 karakter"
        )
        Spacer(Modifier.height(PangoraSpace.Md))

        PangoraCheckboxRow(
            checked = agreed,
            onCheckedChange = { agreed = it },
            text = "Saya setuju dengan Syarat & Ketentuan dan Kebijakan Privasi Pangora."
        )
        Spacer(Modifier.height(PangoraSpace.Xl))

        PangoraPrimaryButton(
            text = if (isBusy) "Membuat akun…" else "Daftar",
            enabled = name.trim().length >= 2 && isValidEmail(email) && password.length >= 8 && agreed && !isBusy,
            onClick = { onRegisterSubmit(name.trim(), email.trim(), password) }
        )

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(PangoraSpace.Xl))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = PangoraSpace.Lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sudah punya akun? ",
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500
            )
            Text(
                text = "Masuk",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Primary700,
                modifier = Modifier.clickable(onClick = onLoginClick)
            )
        }
    }
}
