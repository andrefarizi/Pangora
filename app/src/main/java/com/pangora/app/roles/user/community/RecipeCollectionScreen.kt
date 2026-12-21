package com.pangora.app.roles.user.community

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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Koleksi Resep", onBackClick = onBackClick)
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    folders.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                            pair.forEach { folder ->
                                PangoraCollectionCard(
                                    title = folder.name,
                                    subtitle = "${folder.recipeCount} resep",
                                    imageRes = folder.imageRes,
                                    backgroundColor = Color(folder.colorHex),
                                    onClick = {},
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
            item {
                Text("Resep tersimpan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            }
            items(savedRecipes, key = { it.id }) { recipe ->
                PangoraMenuCard(
                    title = recipe.title,
                    priceFormatted = formatRupiah(recipe.costPerPortion, approx = true),
                    metaText = "${recipe.durationMinutes} mnt · ${recipe.author.name}",
                    badgeText = "Tersimpan",
                    badgeTone = BadgeTone.Green,
                    imageRes = recipe.imageRes,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}
