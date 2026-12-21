package com.pangora.app.roles.user.search

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.model.MenuItem

/**
 * Implements Figma frames:
 * - 5.2 Hasil Cari
 * - 5.8 Hasil Cari Kosong (when query has no matches)
 */
@Composable
fun SearchResultsScreen(
    initialQuery: String,
    menus: List<MenuItem>,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit,
    onMenuClick: (String) -> Unit
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var activeFilter by remember { mutableStateOf("Semua") }
    val filters = listOf("Semua", "≤ Rp10rb", "Tinggi Protein", "Terdekat", "Rating 4.7+")

    val results = remember(query, activeFilter, menus) {
        menus.filter { menu ->
            val q = query.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                q == "semua" ||
                q == "hemat" && menu.price <= 12_000 ||
                q == "protein" && menu.proteinG >= 18 ||
                menu.title.lowercase().contains(q) ||
                menu.category.lowercase().contains(q) ||
                menu.warungName.lowercase().contains(q) ||
                menu.tags.any { it.lowercase().contains(q) }
            val matchesChip = when (activeFilter) {
                "≤ Rp10rb" -> menu.price <= 10_000
                "Tinggi Protein" -> menu.proteinG >= 20
                "Terdekat" -> menu.distanceMeters <= 300
                "Rating 4.7+" -> menu.rating >= 4.7
                else -> true
            }
            matchesQuery && matchesChip
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            PangoraCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBackClick
            )
            PangoraSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Cari menu atau warung",
                onFilterClick = onFilterClick,
                modifier = Modifier.weight(1f)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { f ->
                PangoraChip(
                    text = f,
                    selected = activeFilter == f,
                    onClick = { activeFilter = f }
                )
            }
        }
        Spacer(Modifier.height(PangoraSpace.Sm))

        if (results.isEmpty()) {
            // 5.8 Hasil Cari Kosong
            LazyColumn(
                contentPadding = PaddingValues(PangoraSpace.Md),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = PangoraSpace.Md),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(PangoraRadius.ShapeXl)
                                .background(Accent100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SearchOff, contentDescription = null, tint = Neutral900, modifier = Modifier.size(36.dp))
                        }
                        Spacer(Modifier.height(PangoraSpace.Sm))
                        Text("Belum ketemu menu \"$query\"", style = MaterialTheme.typography.titleLarge, color = Neutral900, textAlign = TextAlign.Center)
                        Text("Tenang, kamu bisa coba beberapa langkah ini.", style = MaterialTheme.typography.bodySmall, color = Neutral500, textAlign = TextAlign.Center)
                    }
                }
                item {
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(PangoraSpace.Md),
                            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Text("Coba langkah ini", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            TipLine("Pakai kata yang lebih umum", "Misalnya “rendang” atau “daging”")
                            TipLine("Longgarkan filter harga", "Sekarang ≤ Rp15.000, coba ≤ Rp25.000")
                            TipLine("Masak sendiri", "Ada 2 resep rendang hemat di tab Resep")
                        }
                    }
                }
                item {
                    Text("Mirip & sesuai budget", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                }
                items(menus.take(3), key = { it.id }) { menu ->
                    PangoraMenuCard(
                        title = menu.title,
                        priceFormatted = formatRupiah(menu.price, approx = true),
                        metaText = "${menu.calories} kkal · ${menu.proteinG} g protein",
                        badgeText = menu.badgeLabel,
                        badgeTone = if (menu.isHemat) BadgeTone.Yellow else BadgeTone.Green,
                        imageRes = menu.imageRes,
                        onClick = { onMenuClick(menu.id) }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(PangoraSpace.Md),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                item {
                    Text(
                        "${results.size} menu ditemukan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500
                    )
                }
                items(results, key = { it.id }) { menu ->
                    PangoraMenuCard(
                        title = menu.title,
                        priceFormatted = formatRupiah(menu.price, approx = true),
                        metaText = "${menu.warungName} · ${menu.distanceMeters} m · ${menu.calories} kkal",
                        badgeText = menu.badgeLabel,
                        badgeTone = if (menu.isHemat) BadgeTone.Yellow else BadgeTone.Green,
                        imageRes = menu.imageRes,
                        onClick = { onMenuClick(menu.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TipLine(title: String, subtitle: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(PangoraRadius.ShapeSm)
                .background(Primary50),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Primary600, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
        }
    }
}
