package com.pangora.app.roles.user.community

import com.pangora.app.core.util.matchesAllWords
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.LazyListScope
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
    followedCreatorIds: Set<String>,
    bookmarkedRecipeIds: Set<String>,
    onCollectionsClick: () -> Unit,
    onScanBannerClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onWriteRecipeClick: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var collection by rememberSaveable { mutableStateOf<String?>(null) }
    val trending = listOf("tumis kangkung", "telur dadar", "tempe orek", "nasi goreng", "sayur sop", "ayam kecap")

    fun inCollection(recipe: RecipeItem, name: String): Boolean = when (name) {
        "Di bawah Rp10rb" -> recipe.costPerPortion <= 10_000
        "15 menit jadi" -> recipe.durationMinutes <= 15
        "Tanpa kompor" -> matchesAllWords("rice cooker", recipe.title, recipe.description) || matchesAllWords("tanpa kompor", recipe.title, recipe.description)
        else -> recipe.proteinG >= 20 || recipe.category.equals("Tinggi Protein", ignoreCase = true)
    }
    fun countIn(name: String) = "${recipes.count { inCollection(it, name) }} resep"

    val isSearching = query.isNotBlank() || collection != null
    val filtered = recipes.filter { r ->
        matchesAllWords(query, r.title, r.description, r.category, r.author.name, r.ingredients.joinToString(" ") { it.name }) &&
            (collection == null || inCollection(r, collection.orEmpty()))
    }
    val followed = recipes.filter { it.author.id in followedCreatorIds }
    val feed = followed.ifEmpty { recipes }
    val creators = recipes.groupBy { it.author.id }.values.map { it.first().author to it.size }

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
                    showFilterButton = false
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

            if (isSearching) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (filtered.isEmpty()) "Belum ada resep yang cocok" else "${filtered.size} resep" + (collection?.let { " · $it" } ?: " ditemukan"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Hapus filter",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Primary700,
                            modifier = Modifier.clickable {
                                query = ""
                                collection = null
                            }.padding(8.dp)
                        )
                    }
                }
                recipeFeed(filtered, bookmarkedRecipeIds, onToggleBookmark, onCreatorClick, onRecipeClick)
            } else {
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
                    PangoraSectionHeader("Jelajahi koleksi", "Koleksiku", onCollectionsClick)
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Di bawah\nRp10rb",
                            subtitle = countIn("Di bawah Rp10rb"),
                            imageRes = R.drawable.img_cari_under10k,
                            backgroundColor = Primary100,
                            onClick = { collection = "Di bawah Rp10rb" },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "15 menit\njadi",
                            subtitle = countIn("15 menit jadi"),
                            imageRes = R.drawable.img_cari_15min,
                            backgroundColor = Accent100,
                            onClick = { collection = "15 menit jadi" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Tanpa\nkompor",
                            subtitle = countIn("Tanpa kompor"),
                            imageRes = R.drawable.img_cari_no_cook,
                            backgroundColor = Secondary100,
                            onClick = { collection = "Tanpa kompor" },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Tinggi\nprotein",
                            subtitle = countIn("Tinggi protein"),
                            imageRes = R.drawable.img_cari_protein,
                            backgroundColor = SemanticInfoSoft,
                            onClick = { collection = "Tinggi protein" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                PangoraSectionHeader(if (followed.isEmpty()) "Resep terbaru" else "Dari kreator yang kamu ikuti")
            }
            recipeFeed(feed, bookmarkedRecipeIds, onToggleBookmark, onCreatorClick, onRecipeClick)

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader("Kreator pilihan")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Md)) {
                        items(creators, key = { it.first.id }) { (c, count) ->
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
                                Text("$count resep", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader("Paling sering di-recook")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        items(recipes.sortedByDescending { it.recookCount }.take(6), key = { it.id }) { recipe ->
                            PangoraMenuTile(
                                title = recipe.title,
                                priceFormatted = formatRupiah(recipe.costPerPortion),
                                metaText = "${recipe.durationMinutes} mnt · " + if (recipe.reviewCount > 0) recipe.rating.toString() else "Baru",
                                imageRes = recipe.imageRes, photoUrl = recipe.photoUrl,
                                onClick = { onRecipeClick(recipe.id) }
                            )
                        }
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
                .padding(end = PangoraSpace.Lg, bottom = 90.dp)
        )
    }
}

private fun LazyListScope.recipeFeed(
    recipes: List<RecipeItem>,
    bookmarkedRecipeIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onRecipeClick: (String) -> Unit
) {
    items(recipes, key = { "feed_${it.id}" }) { recipe ->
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
            photoUrl = recipe.photoUrl,
            bookmarked = recipe.id in bookmarkedRecipeIds,
            onBookmarkClick = { onToggleBookmark(recipe.id) },
            onAuthorClick = { onCreatorClick(recipe.author.id) },
            onClick = { onRecipeClick(recipe.id) }
        )
    }
}
