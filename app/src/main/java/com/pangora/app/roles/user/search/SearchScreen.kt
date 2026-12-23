package com.pangora.app.roles.user.search

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.model.MenuItem
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraCollectionCard
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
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

/** Figma 5.1 Cari */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    recent: List<String>,
    menus: List<MenuItem>,
    onRecentChange: (List<String>) -> Unit,
    onBackClick: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val submit = { if (query.isNotBlank()) onSearchSubmit(query.trim()) }
    fun countFor(term: String) = "${menus.count { it.matchesSearch(term) }} menu"
    val popular = listOf("Ayam geprek", "Nasi goreng", "Bubur ayam", "Mie ayam", "Gado-gado", "Soto")

    // Keyboard langsung terbuka saat halaman ini pertama kali dibuka, tidak saat kembali dari hasil.
    val searchFocus = remember { FocusRequester() }
    var focusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focusedOnce) {
            focusedOnce = true
            searchFocus.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Cari", onBackClick = onBackClick)
        PangoraSearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Cari menu, bahan, atau warung",
            onFilterClick = onFilterClick,
            onSearch = submit,
            modifier = Modifier.padding(horizontal = PangoraSpace.Md).focusRequester(searchFocus)
        )

        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
        ) {
            if (recent.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pencarian terakhir",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Neutral900
                            )
                            Text(
                                "Hapus",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Primary700,
                                modifier = Modifier
                                    .clip(PangoraRadius.ShapePill)
                                    .clickable { onRecentChange(emptyList()) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = PangoraRadius.ShapeLg,
                            color = Neutral0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
                                recent.forEachIndexed { idx, term ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSearchSubmit(term) }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                                    ) {
                                        PangoraIcon(PangoraIcons.Clock, contentDescription = null, tint = Neutral500, size = 18.dp)
                                        Text(
                                            term,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Neutral900,
                                            modifier = Modifier.weight(1f)
                                        )
                                        PangoraIcon(
                                            icon = PangoraIcons.X,
                                            contentDescription = "Hapus",
                                            tint = Neutral500,
                                            size = 16.dp,
                                            modifier = Modifier.clickable { onRecentChange(recent - term) }
                                        )
                                    }
                                    if (idx < recent.lastIndex) {
                                        HorizontalDivider(color = Neutral100)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (query.isNotBlank()) {
                item {
                    PangoraPrimaryButton(text = "Cari \"${query.trim()}\"", onClick = submit)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Text(
                        "Sedang populer",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        popular.forEach { term ->
                            Text(
                                text = term,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Neutral900,
                                modifier = Modifier
                                    .clip(PangoraRadius.ShapePill)
                                    .background(Neutral0)
                                    .border(1.dp, Neutral200, PangoraRadius.ShapePill)
                                    .clickable { onSearchSubmit(term) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Text(
                        "Cari berdasarkan",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Di bawah\nRp10rb",
                            subtitle = countFor(SEARCH_UNDER_10K),
                            imageRes = R.drawable.img_cari_under10k,
                            backgroundColor = Primary100,
                            onClick = { onSearchSubmit(SEARCH_UNDER_10K) },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Tinggi\nProtein",
                            subtitle = countFor("Tinggi Protein"),
                            imageRes = R.drawable.img_cari_protein,
                            backgroundColor = Secondary100,
                            onClick = { onSearchSubmit("Tinggi Protein") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Tanpa\nMasak",
                            subtitle = countFor("Tanpa Masak"),
                            imageRes = R.drawable.img_cari_no_cook,
                            backgroundColor = Accent100,
                            onClick = { onSearchSubmit("Tanpa Masak") },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Sarapan\nCepat",
                            subtitle = countFor("Sarapan"),
                            imageRes = R.drawable.img_cari_breakfast,
                            backgroundColor = SemanticInfoSoft,
                            onClick = { onSearchSubmit("Sarapan") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
