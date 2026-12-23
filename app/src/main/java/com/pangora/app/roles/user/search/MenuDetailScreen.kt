package com.pangora.app.roles.user.search

import androidx.compose.runtime.saveable.rememberSaveable
import com.pangora.app.core.util.formatDistance
import com.pangora.app.core.model.RecipeItem
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraNutritionStatRow
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraStepper
import com.pangora.app.core.designsystem.components.PangoraStoreCard
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.SemanticError
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.WarungItem

/**
 * Implements Figma frames:
 * - 5.4 Detail Menu (Beli Jadi)
 * - 5.4b Detail Menu · Masak Sendiri
 */
@Composable
fun MenuDetailScreen(
    menu: MenuItem,
    warung: WarungItem?,
    linkedRecipe: RecipeItem?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBackClick: () -> Unit,
    onNutritionClick: () -> Unit,
    onReviewsClick: () -> Unit,
    onWarungMapClick: () -> Unit,
    onWarungClick: (String) -> Unit,
    onLogPurchaseClick: (Int) -> Unit,
    onStartCookingClick: () -> Unit,
    onBrowseRecipesClick: () -> Unit
) {
    var modeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Beli Jadi, 1 = Masak Sendiri
    var portions by rememberSaveable { mutableIntStateOf(1) }
    val unitCost = if (modeIndex == 0) menu.price else menu.cookCost
    val totalCost = unitCost * portions
    val savings = (menu.price - menu.cookCost).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(276.dp)) {
                Image(
                    painter = painterResource(id = menu.imageRes),
                    contentDescription = menu.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Sm),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PangoraCircleIconButton(
                        icon = PangoraIcons.ArrowLeft,
                        contentDescription = "Kembali",
                        onClick = onBackClick
                    )
                    PangoraCircleIconButton(
                        icon = PangoraIcons.Heart,
                        contentDescription = "Favorit",
                        iconTint = if (isFavorite) SemanticError else Neutral900,
                        onClick = onToggleFavorite
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Neutral50
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Lg),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PangoraBadge(
                            text = if (modeIndex == 0) menu.badgeLabel else "${menu.prepMinutes} menit · Hemat ${formatRupiah(savings)}",
                            tone = BadgeTone.Green
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.clickable(onClick = onReviewsClick)
                        ) {
                            PangoraIcon(PangoraIcons.Star, contentDescription = null, tint = Accent500, size = 16.dp)
                            Text("${menu.rating} (${menu.reviewCount})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        }
                        if (modeIndex == 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                PangoraIcon(PangoraIcons.MapPin, contentDescription = null, tint = Neutral500, size = 14.dp)
                                Text("${formatDistance(menu.distanceMeters)} dari lokasimu", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                        }
                    }

                    Text(
                        text = menu.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Neutral900
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = formatRupiah(unitCost, approx = true),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Primary700
                            )
                            Text(
                                text = "/ porsi",
                                style = MaterialTheme.typography.bodySmall,
                                color = Neutral500,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        PangoraStepper(value = portions, onValueChange = { portions = it })
                    }

                    PangoraNutritionStatRow(
                        calories = menu.calories * portions,
                        proteinG = menu.proteinG * portions,
                        carbsG = menu.carbsG * portions,
                        fatG = menu.fatG * portions,
                        onClick = onNutritionClick
                    )

                    PangoraSegmentedControl(
                        options = listOf("Beli Jadi", "Masak Sendiri"),
                        selectedIndex = modeIndex,
                        onOptionSelected = { modeIndex = it }
                    )

                    if (modeIndex == 0) {
                        PangoraSectionHeader(
                            title = "Tempat beli",
                            actionText = "Lihat peta",
                            onActionClick = onWarungMapClick
                        )
                        if (warung != null) {
                            PangoraStoreCard(
                                name = warung.name,
                                rating = warung.rating,
                                reviewCount = warung.reviewCount,
                                distance = formatDistance(warung.distanceMeters),
                                subtitle = warung.openStatus,
                                imageRes = warung.imageRes,
                                trailingPrice = formatRupiah(menu.price),
                                onClick = { onWarungClick(warung.id) }
                            )
                        } else {
                            Text("${menu.warungName} · ${formatDistance(menu.distanceMeters)}", style = MaterialTheme.typography.bodyMedium, color = Neutral500)
                        }
                    } else {
                        PangoraSectionHeader(
                            title = "Bahan yang dibutuhkan",
                            actionText = linkedRecipe?.let { "${it.ingredients.size} bahan" }
                        )
                        if (linkedRecipe == null) {
                            Text(
                                "Resep untuk menu ini belum tersedia. Kamu bisa memilih resep lain di tab Resep.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Neutral500
                            )
                        } else Surface(
                            shape = PangoraRadius.ShapeLg,
                            color = Neutral0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(PangoraSpace.Md),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Dari resep ${linkedRecipe.title}", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                linkedRecipe.ingredients.forEach { ing ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PangoraIcon(PangoraIcons.CircleCheck, contentDescription = null, tint = Primary600, size = 18.dp)
                                        Text(ing.name, style = MaterialTheme.typography.bodyMedium, color = Neutral900, modifier = Modifier.weight(1f))
                                        Text(ing.amount, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PangoraRadius.ShapeLg)
                            .background(Neutral0)
                            .clickable(onClick = onReviewsClick)
                            .padding(PangoraSpace.Md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Ulasan (${menu.reviewCount})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text("Rata-rata ${menu.rating} dari 5 bintang", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                        Text("Lihat semua", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = Neutral50,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = PangoraSpace.Lg, vertical = PangoraSpace.Sm)
            ) {
                if (modeIndex == 0) {
                    PangoraPrimaryButton(
                        text = "Sudah Beli, Catat ${formatRupiah(totalCost)}",
                        onClick = { onLogPurchaseClick(totalCost) }
                    )
                } else if (linkedRecipe == null) {
                    PangoraPrimaryButton(text = "Cari Resep Lain", onClick = onBrowseRecipesClick)
                } else {
                    PangoraPrimaryButton(
                        text = "Mulai Masak · ${formatRupiah(totalCost)}",
                        onClick = onStartCookingClick
                    )
                }
            }
        }
    }
}
