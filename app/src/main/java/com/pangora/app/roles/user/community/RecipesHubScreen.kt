package com.pangora.app.roles.user.community

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraCollectionCard
import com.pangora.app.core.designsystem.components.PangoraFab
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraMenuTile
import com.pangora.app.core.designsystem.components.PangoraPromoBanner
import com.pangora.app.core.designsystem.components.PangoraRecipeFeedCard
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.designsystem.theme.SemanticInfoSoft
import com.pangora.app.core.model.CreatorItem
import com.pangora.app.core.model.RecipeItem

/** Figma 9.1 Resep */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipesHubScreen(
    recipes: List<RecipeItem>,
    creators: List<CreatorItem>,
    bookmarkedRecipeIds: Set<String>,
    onCollectionsClick: () -> Unit,
    onScanBannerClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onWriteRecipeClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val trending = listOf("tumis kangkung", "telur dadar", "tempe orek", "nasi goreng", "sayur sop", "ayam kecap")

    val filtered = remember(recipes, query) {
        if (query.isBlank()) recipes else recipes.filter {
            it.title.lowercase().contains(query.lowercase()) || it.description.lowercase().contains(query.lowercase())
        }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, top = PangoraSpace.Sm, bottom = 164.dp + navBottom),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Resep", style = MaterialTheme.typography.headlineMedium, color = Neutral900)
                        Text("Masak sendiri, lebih hemat", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                    PangoraCircleIconButton(
                        icon = PangoraIcons.Bookmark,
                        contentDescription = "Koleksi resep",
                        onClick = onCollectionsClick
                    )
                }
            }

            item {
                PangoraSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari resep atau bahan",
                    onFilterClick = {}
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pencarian populer hari ini",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        trending.forEach { term ->
                            Text(
                                text = term,
                                style = MaterialTheme.typography.bodySmall,
                                color = Neutral900,
                                modifier = Modifier
                                    .clip(PangoraRadius.ShapePill)
                                    .background(Neutral0)
                                    .border(1.dp, Neutral200, PangoraRadius.ShapePill)
                                    .clickable { query = term }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                PangoraPromoBanner(
                    title = "Masak dari bahan yang ada",
                    subtitle = "Pilih atau scan bahan, lihat resep yang cocok.",
                    ctaText = "Scan bahan",
                    imageRes = R.drawable.img_onboarding_kangkung,
                    backgroundColor = Secondary100,
                    onClick = onScanBannerClick
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader("Jelajahi koleksi", "Lihat semua", onCollectionsClick)
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Di bawah\nRp10rb",
                            subtitle = "46 resep",
                            imageRes = R.drawable.img_cari_under10k,
                            backgroundColor = Primary100,
                            onClick = onCollectionsClick,
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "15 menit\njadi",
                            subtitle = "32 resep",
                            imageRes = R.drawable.img_cari_15min,
                            backgroundColor = Accent100,
                            onClick = onCollectionsClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Tanpa\nkompor",
                            subtitle = "18 resep",
                            imageRes = R.drawable.img_cari_no_cook,
                            backgroundColor = Secondary100,
                            onClick = onCollectionsClick,
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Tinggi\nprotein",
                            subtitle = "27 resep",
                            imageRes = R.drawable.img_cari_protein,
                            backgroundColor = SemanticInfoSoft,
                            onClick = onCollectionsClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                PangoraSectionHeader("Dari kreator yang kamu ikuti", "Lihat semua", onCollectionsClick)
            }
            items(filtered.take(2), key = { it.id }) { recipe ->
                PangoraRecipeFeedCard(
                    title = recipe.title,
                    authorName = recipe.author.name,
                    authorInitials = recipe.author.initials,
                    timeAgo = recipe.timeAgo,
                    durationText = "${recipe.durationMinutes} mnt",
                    costFormatted = formatRupiah(recipe.costPerPortion, approx = true),
                    rating = recipe.rating,
                    reviewCount = recipe.reviewCount,
                    recookCount = recipe.recookCount,
                    commentCount = recipe.commentCount,
                    imageRes = recipe.imageRes,
                    bookmarked = recipe.id in bookmarkedRecipeIds,
                    onBookmarkClick = { onToggleBookmark(recipe.id) },
                    onAuthorClick = { onCreatorClick(recipe.author.id) },
                    onClick = { onRecipeClick(recipe.id) }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader("Kreator pilihan")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Md)) {
                        items(creators, key = { it.id }) { c ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onCreatorClick(c.id) }
                            ) {
                                Box(
                                    modifier = Modifier.size(58.dp).clip(CircleShape).background(Primary100),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(c.initials, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(c.name.removePrefix("Dapur "), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, textAlign = TextAlign.Center)
                                Text("${c.recipeCount} resep", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader("Populer minggu ini")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        items(recipes.drop(1), key = { it.id }) { recipe ->
                            PangoraMenuTile(
                                title = recipe.title,
                                priceFormatted = formatRupiah(recipe.costPerPortion),
                                metaText = "${recipe.durationMinutes} mnt · ${recipe.rating}",
                                imageRes = recipe.imageRes,
                                onClick = { onRecipeClick(recipe.id) }
                            )
                        }
                    }
                }
            }
        }

        PangoraFab(
            text = "Tulis Resep",
            icon = PangoraIcons.Pencil,
            onClick = onWriteRecipeClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = PangoraSpace.Lg, bottom = 96.dp)
        )
    }
}
