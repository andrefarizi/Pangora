package com.pangora.app.roles.user.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraCollectionCard
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.designsystem.theme.SemanticInfoSoft

/** Figma 5.1 Cari */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val recent = listOf("ayam bakar", "nasi goreng telur", "menu di bawah 10rb")
    val popular = listOf("soto ayam", "gado-gado", "tempe orek", "bubur ayam", "ayam geprek", "rendang")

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
                placeholder = "Cari menu, bahan, atau warung",
                onFilterClick = onFilterClick,
                onSearch = { onSearchSubmit(query.ifBlank { "ayam bakar" }) },
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Text(
                        "Pencarian terakhir",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    recent.forEach { term ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(PangoraRadius.ShapeMd)
                                .clickable { onSearchSubmit(term) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = Neutral500, modifier = Modifier.size(18.dp))
                            Text(term, style = MaterialTheme.typography.bodyMedium, color = Neutral900, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Text(
                        "Jelajahi cepat",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Di bawah\nRp10rb",
                            subtitle = "24 menu",
                            imageRes = R.drawable.img_cari_under10k,
                            backgroundColor = Primary100,
                            onClick = { onSearchSubmit("Hemat") },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Tinggi\nProtein",
                            subtitle = "18 menu",
                            imageRes = R.drawable.img_cari_protein,
                            backgroundColor = Secondary100,
                            onClick = { onSearchSubmit("Protein") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraCollectionCard(
                            title = "Tanpa\nMasak",
                            subtitle = "14 menu",
                            imageRes = R.drawable.img_cari_no_cook,
                            backgroundColor = Accent100,
                            onClick = { onSearchSubmit("Tanpa Masak") },
                            modifier = Modifier.weight(1f)
                        )
                        PangoraCollectionCard(
                            title = "Sarapan\nCepat",
                            subtitle = "12 menu",
                            imageRes = R.drawable.img_cari_breakfast,
                            backgroundColor = SemanticInfoSoft,
                            onClick = { onSearchSubmit("Sarapan") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = Neutral900, modifier = Modifier.size(18.dp))
                        Text(
                            "Pencarian populer",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Neutral900
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        popular.forEach { term ->
                            Text(
                                text = term,
                                style = MaterialTheme.typography.bodySmall,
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
        }
    }
}
