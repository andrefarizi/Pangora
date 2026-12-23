package com.pangora.app.roles.user.warung

import com.pangora.app.core.util.matchesAllWords
import com.pangora.app.core.util.formatDistance
import com.pangora.app.core.model.MenuItem
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiahShort
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.components.PangoraStoreCard
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.designsystem.theme.ShadowColorMedium
import com.pangora.app.core.model.WarungItem

/** Figma 6.1 Peta Warung */
@Composable
fun WarungMapScreen(
    warungs: List<WarungItem>,
    menus: List<MenuItem>,
    onBackClick: () -> Unit,
    onWarungDetailClick: (String) -> Unit,
    onRouteClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeChip by remember { mutableStateOf("Semua") }
    var selectedWarungId by remember { mutableStateOf(warungs.firstOrNull()?.id.orEmpty()) }
    val chips = listOf("Semua", "Buka sekarang", "≤ Rp10rb", "Rating 4.7+")

    val filtered = remember(warungs.toList(), menus.toList(), query, activeChip) {
        warungs.filter { w ->
            val menuNames = menus.filter { it.warungId == w.id }.joinToString(" ") { it.title }
            val matchQ = matchesAllWords(query, w.name, w.categories, menuNames)
            val matchC = when (activeChip) {
                "Buka sekarang" -> w.isOpen
                "≤ Rp10rb" -> w.lowestPrice <= 10_000
                "Rating 4.7+" -> w.rating >= 4.7
                else -> true
            }
            matchQ && matchC
        }
    }
    val selectedWarung = filtered.find { it.id == selectedWarungId } ?: filtered.firstOrNull()

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF3EFE3))) {
        // Real Figma base map
        Image(
            painter = painterResource(id = R.drawable.img_peta_dasar),
            contentDescription = "Peta warung sekitar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Interactive Price Pins
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 260.dp)
        ) {
            // User pulsing location dot
            val userX = maxWidth * 0.65f
            val userY = maxHeight * 0.64f
            Box(
                modifier = Modifier
                    .offset(x = userX - 24.dp, y = userY - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SemanticInfo.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SemanticInfo)
                        .border(2.5.dp, Neutral0, CircleShape)
                )
            }

            filtered.forEach { warung ->
                val isSelected = warung.id == selectedWarung?.id
                val pinX = maxWidth * warung.mapXFraction
                val pinY = maxHeight * warung.mapYFraction
                Column(
                    modifier = Modifier
                        .offset(x = pinX - 32.dp, y = pinY - 20.dp)
                        .clickable { selectedWarungId = warung.id },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.shadow(4.dp, PangoraRadius.ShapePill, ambientColor = ShadowColorMedium),
                        shape = PangoraRadius.ShapePill,
                        color = if (isSelected) Primary600 else Neutral0
                    ) {
                        Text(
                            text = formatRupiahShort(warung.lowestPrice),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Neutral0 else Neutral900,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Primary700 else Neutral900)
                    )
                }
            }
        }

        // Top Search & Filter Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = PangoraSpace.Xs),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PangoraSpace.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Xs)
            ) {
                PangoraCircleIconButton(
                    icon = PangoraIcons.ArrowLeft,
                    contentDescription = "Kembali",
                    onClick = onBackClick
                )
                PangoraSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari warung atau menu",
                    showFilterButton = false,
                    modifier = Modifier.weight(1f)
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chips) { chip ->
                    PangoraChip(chip, selected = activeChip == chip, onClick = { activeChip = chip })
                }
            }
        }

        // Recenter Button
        PangoraCircleIconButton(
            icon = PangoraIcons.LocateFixed,
            contentDescription = "Pilih warung terdekat",
            onClick = { selectedWarungId = filtered.minByOrNull { it.distanceMeters }?.id.orEmpty() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = PangoraSpace.Md, bottom = 278.dp)
        )

        // Bottom Sheet Preview
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Neutral0
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Md),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(PangoraRadius.ShapePill)
                        .background(Neutral200)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${filtered.size} warung di sekitarmu",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Neutral900
                    )
                    Text(
                        "Terdekat",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Primary700
                    )
                }
                if (selectedWarung == null) {
                    Text(
                        "Tidak ada warung yang cocok. Coba kata lain atau pilih “Semua”.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500,
                        modifier = Modifier.padding(vertical = PangoraSpace.Md)
                    )
                } else {
                PangoraStoreCard(
                    name = selectedWarung.name,
                    rating = selectedWarung.rating,
                    reviewCount = selectedWarung.reviewCount,
                    distance = "${formatDistance(selectedWarung.distanceMeters)} · ${selectedWarung.walkMinutes} menit jalan",
                    subtitle = "${selectedWarung.openStatus} · ${selectedWarung.categories}",
                    imageRes = selectedWarung.imageRes,
                    onClick = { onWarungDetailClick(selectedWarung.id) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    PangoraOutlinedButton(
                        text = "Lihat Menu",
                        onClick = { onWarungDetailClick(selectedWarung.id) },
                        modifier = Modifier.weight(1f)
                    )
                    PangoraPrimaryButton(
                        text = "Rute",
                        onClick = { onRouteClick(selectedWarung.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                }
            }
        }
    }
}
