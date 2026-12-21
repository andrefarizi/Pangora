package com.pangora.app.roles.creator.dashboard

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
    recipes: List<RecipeItem>,
    activities: List<CreatorActivityEntry>,
    onBackClick: () -> Unit,
    onPublicProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onWriteRecipeClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val filteredRecipes = when (tabIndex) {
        0 -> recipes.filter { it.status == "Terbit" }
        1 -> recipes.filter { it.status == "Draf" }
        else -> recipes
    }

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
                        icon = Icons.Rounded.Settings,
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
                            Text("RP", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(creatorName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text("Kreator · 4 resep terbit", style = MaterialTheme.typography.bodySmall, color = Neutral500)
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
                        PangoraNutritionStatTile("Dilihat", "4,3rb", Primary500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Disimpan", "290", Accent500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Recook", "52", Secondary500, Modifier.weight(1f))
                        PangoraNutritionStatTile("Pengikut", "118", SemanticInfo, Modifier.weight(1f))
                    }
                }

                // 7-day views bar chart
                item {
                    Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Dilihat 7 hari terakhir", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text("Naik 18%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            }
                            Spacer(Modifier.height(PangoraSpace.Md))
                            PangoraWeeklyBarChart(
                                labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"),
                                values = listOf(42f, 55f, 38f, 64f, 72f, 94f, 68f),
                                highlightedIndex = 5
                            )
                        }
                    }
                }

                // Tabs: Terbit / Draf / Recook
                item {
                    PangoraSegmentedControl(
                        options = listOf("Terbit (3)", "Draf (1)", "Recook (5)"),
                        selectedIndex = tabIndex,
                        onOptionSelected = { tabIndex = it }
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
                            Image(
                                painter = painterResource(id = recipe.imageRes),
                                contentDescription = recipe.title,
                                modifier = Modifier.size(64.dp).clip(PangoraRadius.ShapeMd),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(recipe.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, maxLines = 2)
                                PangoraBadge(recipe.status, if (recipe.status == "Terbit") BadgeTone.Green else BadgeTone.Neutral)
                                Text(
                                    if (recipe.status == "Terbit") "${recipe.viewsLabel} dilihat · ${recipe.savesCount} disimpan · ${recipe.recookCount} recook"
                                    else "Terakhir diedit kemarin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Neutral500
                                )
                            }
                            Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = Neutral500)
                        }
                    }
                }

                // Recent activity
                item {
                    PangoraSectionHeader("Aktivitas terbaru", "Lihat semua", onPublicProfileClick)
                }
                items(activities, key = { it.id }) { act ->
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
                                Icon(
                                    imageVector = if (act.isRecook) Icons.Rounded.PhotoCamera else Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (act.isUnread) Primary600 else Neutral500,
                                    modifier = Modifier.size(18.dp)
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
            icon = Icons.Rounded.Edit,
            onClick = onWriteRecipeClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(PangoraSpace.Lg)
        )
    }
}
