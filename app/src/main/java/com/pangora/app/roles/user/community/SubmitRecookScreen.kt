package com.pangora.app.roles.user.community

import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Accent500
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
    initialRating: Int,
    photoUrl: String?,
    isBusy: Boolean,
    onPickPhoto: () -> Unit,
    onBackClick: () -> Unit,
    onSubmit: (caption: String, rating: Int) -> Unit
) {
    var rating by rememberSaveable { mutableIntStateOf(initialRating) }
    var selectedMood by rememberSaveable { mutableStateOf("Enak banget") }
    var note by rememberSaveable { mutableStateOf("") }
    var cost by rememberSaveable { mutableStateOf(recipe.costPerPortion.toString()) }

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
                label = "Unggah foto hasil masakmu",
                subtitle = "Wajib ada foto supaya recook bisa dikirim",
                photoUrl = photoUrl,
                onClick = onPickPhoto
            )
            Text("Bagaimana hasilnya?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { value ->
                    PangoraIcon(
                        icon = PangoraIcons.Star,
                        contentDescription = "$value bintang",
                        tint = if (value <= rating) Accent500 else Neutral200,
                        size = 36.dp,
                        modifier = Modifier.clickable { rating = value }
                    )
                }
            }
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
            PangoraPrimaryButton(
                text = when {
                    isBusy -> "Mengirim…"
                    photoUrl == null -> "Tambahkan foto dulu"
                    rating == 0 -> "Pilih bintang dulu"
                    else -> "Kirim Recook"
                },
                enabled = photoUrl != null && rating > 0 && !isBusy,
                onClick = {
                    val spent = cost.toIntOrNull()?.takeIf { it > 0 }?.let { "Biaya ${formatRupiah(it)}" }
                    onSubmit(listOfNotNull(selectedMood, spent, note.trim().ifBlank { null }).joinToString(" · "), rating)
                }
            )
        }
    }
}
