package com.pangora.app.roles.user.community

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraReactionPill
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.components.PangoraUploadBox
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.model.RecipeItem

/** Figma 9.3 Kirim Recook */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmitRecookScreen(
    recipe: RecipeItem,
    onBackClick: () -> Unit,
    onSubmit: () -> Unit
) {
    var hasPhoto by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf("Enak banget") }
    var note by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf(recipe.costPerPortion.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        PangoraTopBar(title = "Kirim Recook", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Text(recipe.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            PangoraUploadBox(
                label = if (hasPhoto) "Foto hasil masak dipilih" else "Unggah foto hasil masakmu",
                subtitle = "Biar makin menginspirasi teman lain",
                onClick = { hasPhoto = !hasPhoto }
            )
            Text("Bagaimana hasilnya?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("😋" to "Enak banget", "👍" to "Pas di budget", "⚡" to "Gampang dibuat", "🔥" to "Bikin nagih").forEach { (emoji, label) ->
                    PangoraReactionPill(emoji, label, selected = selectedMood == label, onClick = { selectedMood = label })
                }
            }
            PangoraTextField(
                value = cost,
                onValueChange = { cost = it.filter { c -> c.isDigit() } },
                label = "Total biaya yang kamu keluarkan",
                prefix = "Rp ",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            PangoraTextField(
                value = note,
                onValueChange = { note = it },
                label = "Cerita / modifikasi (opsional)",
                placeholder = "Misalnya: bayam aku ganti kangkung, tetap enak!",
                singleLine = false,
                minLines = 3
            )
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Kirim Recook", onClick = onSubmit)
        }
    }
}
