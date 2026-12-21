package com.pangora.app.roles.user.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.model.IngredientItem
import com.pangora.app.core.model.RecipeItem

/** Figma 8.6 Resep dari Bahanmu */
@Composable
fun MatchedRecipesScreen(
    ingredients: List<IngredientItem>,
    recipes: List<RecipeItem>,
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
        PangoraTopBar(title = "Resep dari Bahanmu", onBackClick = onBackClick)
        LazyRow(
            contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ingredients, key = { it.id }) { ing ->
                PangoraBadge(text = ing.name, tone = BadgeTone.Green)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Text(
                    "${recipes.size} resep cocok dengan bahan yang kamu punya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(recipes, key = { it.id }) { recipe ->
                PangoraMenuCard(
                    title = recipe.title,
                    priceFormatted = formatRupiah(recipe.costPerPortion, approx = true),
                    metaText = "${recipe.durationMinutes} mnt · Hemat ${formatRupiah(recipe.savingsVsBuy)}",
                    badgeText = "${recipe.matchedIngredientsCount}/${recipe.totalIngredientsCount} bahan cocok",
                    badgeTone = if (recipe.matchedIngredientsCount == recipe.totalIngredientsCount) BadgeTone.Green else BadgeTone.Yellow,
                    imageRes = recipe.imageRes,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }
}
