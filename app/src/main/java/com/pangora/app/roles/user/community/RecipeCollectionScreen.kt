package com.pangora.app.roles.user.community

import com.pangora.app.core.designsystem.theme.Neutral500
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraCollectionCard
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.model.CollectionFolder
import com.pangora.app.core.model.RecipeItem

/** Figma 9.5 Koleksi Resep */
@Composable
fun RecipeCollectionScreen(
    folders: List<CollectionFolder>,
    savedRecipes: List<RecipeItem>,
    onBackClick: () -> Unit,
    onRecipeClick: (String) -> Unit
) {
    var openedFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    val openedFolder = folders.find { it.id == openedFolderId }
    val shown = if (openedFolder == null) savedRecipes else savedRecipes.filter { it.id in openedFolder.recipeIds }
    val closeOrBack = { if (openedFolderId != null) openedFolderId = null else onBackClick() }
    BackHandler(enabled = openedFolderId != null) { openedFolderId = null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = openedFolder?.name ?: "Koleksi Resep", onBackClick = closeOrBack)
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            if (openedFolder == null) item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    folders.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                            pair.forEach { folder ->
                                PangoraCollectionCard(
                                    title = folder.name,
                                    subtitle = "${savedRecipes.count { it.id in folder.recipeIds }} resep",
                                    imageRes = folder.imageRes,
                                    backgroundColor = Color(folder.colorHex),
                                    onClick = { openedFolderId = folder.id },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            item {
                Text("${shown.size} resep tersimpan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            }
            if (shown.isEmpty()) {
                item {
                    Text(
                        "Belum ada resep di sini. Ketuk ikon simpan pada resep yang kamu suka.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500
                    )
                }
            }
            items(shown, key = { it.id }) { recipe ->
                PangoraMenuCard(
                    title = recipe.title,
                    priceFormatted = formatRupiah(recipe.costPerPortion, approx = true),
                    metaText = "${recipe.durationMinutes} mnt · ${recipe.author.name}",
                    badgeText = "Tersimpan",
                    badgeTone = BadgeTone.Green,
                    imageRes = recipe.imageRes,
                    photoUrl = recipe.photoUrl,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}
