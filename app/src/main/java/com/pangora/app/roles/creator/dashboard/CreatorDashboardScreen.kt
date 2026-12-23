package com.pangora.app.roles.creator.dashboard

import androidx.compose.runtime.saveable.rememberSaveable
import com.pangora.app.core.designsystem.components.PangoraPhoto
import com.pangora.app.core.model.RecipeDraft
import com.pangora.app.core.model.CreatorStats
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraFab
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraNutritionStatTile
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.components.PangoraWeeklyBarChart
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary500
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.model.CreatorActivityEntry
import com.pangora.app.core.model.RecipeItem

/** Figma 12.2 Dasbor Kreator */
@Composable
fun CreatorDashboardScreen(
    creatorName: String,
    creatorInitials: String,
    stats: CreatorStats,
    draft: RecipeDraft,
    recipes: List<RecipeItem>,
    activities: List<CreatorActivityEntry>,
    onBackClick: () -> Unit,
    onPublicProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onContinueDraftClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onWriteRecipeClick: () -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val published = recipes.filter { it.status == "Terbit" }
    val unpublished = recipes.filter { it.status != "Terbit" }
    val recooks = activities.filter { it.isRecook }
    val hasLocalDraft = !draft.isEmpty
    val filteredRecipes = when (tabIndex) {
        0 -> published
        1 -> unpublished
        else -> emptyList()
    }
    // Lima resep dengan penayangan terbanyak, dari angka yang tercatat di server.
    val topViewed = published.sortedByDescending { it.viewsCount }.take(5)

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            PangoraTopBar(
                title = "Dasbor Kreator",
                onBackClick = onBackClick,
                trailing = {
                    PangoraCircleIconButton(
                        icon = PangoraIcons.Settings,
                        contentDescription = "Pengaturan",
                        onClick = onSettingsClick
                    )
                }
            )

            LazyColumn(
                contentPadding = PaddingValues(start = PangoraSpace.Md, end = PangoraSpace.Md, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                // Creator Mini Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Primary100),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(creatorInitials, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(creatorName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text("Kreator · ${stats.publishedRecipes} resep terbit", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                        Text(
                            text = "Profil publik",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Primary700,
                            modifier = Modifier.clickable(onClick = onPublicProfileClick)
                        )
                    }
                }

                // 4 Colored-Bar Stat Tiles
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PangoraNutritionStatTile("Dilihat", formatCount(stats.totalViews), Primary500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Disimpan", formatCount(stats.totalSaves), Accent500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Recook", formatCount(stats.totalRecooks), Secondary500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Pengikut", formatCount(stats.followers), SemanticInfo, Modifier.weight(1f))
                    }
                }

                // Resep yang paling banyak dilihat
                if (topViewed.isNotEmpty()) item {
                    Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Paling banyak dilihat", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            }
                            Spacer(Modifier.height(PangoraSpace.Md))
                            PangoraWeeklyBarChart(
                                labels = topViewed.map { it.title.split(" ").take(2).joinToString(" ").take(12) },
                                values = topViewed.map { it.viewsCount.toFloat() },
                                highlightedIndex = 0,
                                topLabels = topViewed.map { formatCount(it.viewsCount) }
                            )
                        }
                    }
                }

                // Tabs: Terbit / Draf / Recook
                item {
                    PangoraSegmentedControl(
                        options = listOf("Terbit (${published.size})", "Draf (${unpublished.size + if (hasLocalDraft) 1 else 0})", "Recook (${recooks.size})"),
                        selectedIndex = tabIndex,
                        onOptionSelected = { tabIndex = it }
                    )
                }

                if (tabIndex == 1 && hasLocalDraft) item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().clip(PangoraRadius.ShapeLg).clickable(onClick = onContinueDraftClick),
                        shape = PangoraRadius.ShapeLg,
                        color = Primary50
                    ) {
                        Column(modifier = Modifier.padding(PangoraSpace.Md), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(draft.title.ifBlank { "Resep tanpa judul" }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text("Draf di HP ini · ketuk untuk melanjutkan", style = MaterialTheme.typography.labelSmall, color = Primary700)
                        }
                    }
                }
                if ((tabIndex == 0 && published.isEmpty()) || (tabIndex == 1 && unpublished.isEmpty() && !hasLocalDraft) || (tabIndex == 2 && recooks.isEmpty())) item {
                    Text(
                        listOf("Belum ada resep yang terbit.", "Tidak ada draf atau resep yang sedang ditinjau.", "Belum ada yang memasak ulang resepmu.")[tabIndex],
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500
                    )
                }
                items(filteredRecipes, key = { it.id }) { recipe ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clip(PangoraRadius.ShapeLg).clickable { onRecipeClick(recipe.id) },
                        shape = PangoraRadius.ShapeLg,
                        color = Neutral0
                    ) {
                        Row(
                            modifier = Modifier.padding(PangoraSpace.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            PangoraPhoto(
                                photoUrl = recipe.photoUrl,
                                imageRes = recipe.imageRes,
                                contentDescription = recipe.title,
                                modifier = Modifier.size(64.dp).clip(PangoraRadius.ShapeMd),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(recipe.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, maxLines = 2)
                                PangoraBadge(recipe.status, when (recipe.status) {
                                    "Terbit" -> BadgeTone.Green
                                    "Ditinjau" -> BadgeTone.Yellow
                                    else -> BadgeTone.Neutral
                                })
                                Text(
                                    if (recipe.status == "Terbit") "${recipe.viewsLabel} dilihat · ${recipe.savesCount} disimpan · ${recipe.recookCount} recook"
                                    else if (recipe.status == "Ditinjau") "Menunggu moderator" else recipe.timeAgo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Neutral500
                                )
                            }
                            PangoraIcon(PangoraIcons.ChevronRight, contentDescription = null, tint = Neutral500, size = 20.dp)
                        }
                    }
                }

                // Recent activity
                item {
                    PangoraSectionHeader(if (tabIndex == 2) "Recook resepmu" else "Aktivitas terbaru")
                    if (activities.isEmpty()) Text("Belum ada aktivitas di resepmu.", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                }
                items(if (tabIndex == 2) recooks else activities, key = { "act_${it.id}" }) { act ->
                    Surface(
                        shape = PangoraRadius.ShapeLg,
                        color = if (act.isUnread) Primary50 else Neutral0,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(PangoraSpace.Md),
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(if (act.isUnread) Neutral0 else Neutral100),
                                contentAlignment = Alignment.Center
                            ) {
                                PangoraIcon(
                                    icon = if (act.isRecook) PangoraIcons.Camera else PangoraIcons.MessageCircle,
                                    contentDescription = null,
                                    tint = if (act.isUnread) Primary600 else Neutral500,
                                    size = 18.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(act.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text(act.description, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                Text(act.timeAgo, style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                            if (act.isUnread) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Primary600))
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
                .padding(PangoraSpace.Lg)
        )
    }
}

private fun formatCount(value: Int): String =
    if (value < 1_000) value.toString() else "%.1frb".format(value / 1_000f).replace('.', ',').replace(",0rb", "rb")
