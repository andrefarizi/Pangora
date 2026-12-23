package com.pangora.app.roles.user.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.components.PangoraUploadBox
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary700

/** Figma 5.7 Tulis Ulasan */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WriteReviewScreen(
    menuTitle: String,
    onBackClick: () -> Unit,
    isBusy: Boolean,
    photoUrl: String?,
    onPickPhoto: () -> Unit,
    onSubmitReview: (rating: Int, comment: String, tags: List<String>) -> Unit
) {
    var stars by remember { mutableIntStateOf(0) }
    var selectedTags by remember { mutableStateOf(emptySet<String>()) }
    var comment by remember { mutableStateOf("") }
    val ratingLabel = when (stars) {
        5 -> "Enak banget!"
        4 -> "Enak"
        3 -> "Lumayan"
        2 -> "Kurang"
        1 -> "Perlu perbaikan"
        else -> "Ketuk bintang untuk menilai"
    }
    val tags = listOf("Enak", "Hemat", "Porsi pas", "Bersih", "Cepat", "Sayur segar")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        PangoraTopBar(title = "Tulis Ulasan", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            Text(menuTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Bagaimana rasanya?", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Spacer(Modifier.height(PangoraSpace.Sm))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { value ->
                        PangoraIcon(
                            icon = PangoraIcons.Star,
                            contentDescription = "$value bintang",
                            tint = if (value <= stars) Accent500 else Neutral200,
                            size = 44.dp,
                            modifier = Modifier.clickable { stars = value }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(ratingLabel, style = MaterialTheme.typography.labelLarge, color = Primary700)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    PangoraChip(
                        text = tag,
                        selected = tag in selectedTags,
                        onClick = {
                            selectedTags = if (tag in selectedTags) selectedTags - tag else selectedTags + tag
                        }
                    )
                }
            }

            PangoraTextField(
                value = comment,
                onValueChange = { comment = it },
                label = "Ceritakan pengalamanmu",
                placeholder = "Rasa, porsi, atau kesegaran bahannya...",
                singleLine = false,
                minLines = 3,
                helperText = if (comment.trim().length < 3) "Tulis minimal 3 huruf" else null
            )

            Text("Tambah foto (opsional)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            PangoraUploadBox(
                label = "Unggah foto makanan",
                subtitle = "Pilih dari galeri",
                photoUrl = photoUrl,
                onClick = onPickPhoto
            )
            Spacer(Modifier.height(PangoraSpace.Md))
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = if (isBusy) "Mengirim…" else "Kirim Ulasan",
                enabled = stars > 0 && comment.trim().length >= 3 && !isBusy,
                onClick = { onSubmitReview(stars, comment.trim(), selectedTags.toList()) }
            )
        }
    }
}
