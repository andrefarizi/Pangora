package com.pangora.app.roles.user.home

import androidx.compose.ui.text.style.TextOverflow
import com.pangora.app.navigation.PangoraRoutes
import com.pangora.app.core.model.HomeBanner
import com.pangora.app.core.util.formatDistance
import com.pangora.app.roles.user.search.applyFilter
import com.pangora.app.navigation.SearchFilter
import com.pangora.app.navigation.PangoraAppState
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.model.ChallengeProgress
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pangora.app.R
import com.pangora.app.core.data.PangoraMockData
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBudgetHeroCard
import com.pangora.app.core.designsystem.components.PangoraCategoryTile
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraInfoBanner
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraMenuTile
import com.pangora.app.core.designsystem.components.PangoraRecipeFeedCard
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.components.PangoraStoreCard
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary500
import com.pangora.app.core.designsystem.theme.Secondary700
import com.pangora.app.core.designsystem.theme.ShadowColorSmall
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.model.UserProfile
import com.pangora.app.core.model.WarungItem
import com.pangora.app.roles.guest.setup.HomeTourOverlay

/**
 * Implements Figma frames:
 * - 4.1 Beranda
 * - 3.7, 3.8, 3.9 Tur Beranda 1-3 (optional spotlight overlay)
 */
@Composable
fun HomeScreen(
    profile: UserProfile,
    dailyBudget: Int,
    spentToday: Int,
    mealsLoggedCount: Int,
    unreadNotificationCount: Int,
    menus: List<MenuItem>,
    warungs: List<WarungItem>,
    recipes: List<RecipeItem>,
    bookmarkedRecipeIds: Set<String>,
    followedCreatorIds: Set<String>,
    challenge: ChallengeProgress?,
    banners: List<HomeBanner>,
    onBannerClick: (String) -> Unit,
    showTourStep: Int?,
    onTourNext: () -> Unit,
    onTourSkip: () -> Unit,
    onLocationClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    onBudgetDetailClick: () -> Unit,
    onScanClick: () -> Unit,
    onPlanClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onMenuClick: (String) -> Unit,
    onSeeAllMenus: () -> Unit,
    onWarungMapClick: () -> Unit,
    onWarungClick: (String) -> Unit,
    onRecipeClick: (String) -> Unit,
    onSeeAllRecipes: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onCreatorClick: (String) -> Unit,
    onChallengeDetailClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("") }
    val remaining = dailyBudget - spentToday
    val recommended = remember(menus.toList(), remaining) { menus.applyFilter(SearchFilter(), remaining) }
    val progress = if (dailyBudget > 0) (spentToday.toFloat() / dailyBudget).coerceAtMost(1f) else 0f
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp + navBottom),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PangoraSpace.Md, vertical = PangoraSpace.Xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_anak_kos),
                        contentDescription = "Foto profil",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, Primary600.copy(alpha = 0.25f), CircleShape)
                            .clickable(onClick = onProfileClick),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onLocationClick)
                    ) {
                        Text(
                            text = "Lokasi kamu",
                            style = MaterialTheme.typography.labelSmall,
                            color = Neutral500
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PangoraIcon(
                                icon = PangoraIcons.MapPin,
                                contentDescription = null,
                                tint = Primary600,
                                size = 16.dp
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = profile.addressLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Neutral900,
                                maxLines = 1
                            )
                            PangoraIcon(
                                icon = PangoraIcons.ChevronDown,
                                contentDescription = "Pilih lokasi",
                                tint = Neutral900,
                                size = 18.dp
                            )
                        }
                    }
                    PangoraCircleIconButton(
                        icon = PangoraIcons.Bell,
                        contentDescription = "Notifikasi",
                        onClick = onNotificationClick,
                        showBadge = unreadNotificationCount > 0
                    )
                }
            }

            // Search bar
            item {
                PangoraSearchBar(
                    query = "",
                    onQueryChange = {},
                    placeholder = "Cari menu, bahan, atau warung",
                    readOnly = true,
                    onClick = onSearchClick,
                    onFilterClick = onFilterClick,
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md)
                )
            }

            // Green Budget Hero Card
            item {
                PangoraBudgetHeroCard(
                    title = if (remaining < 0) "Melebihi budget hari ini" else "Sisa budget hari ini",
                    remainingFormatted = formatRupiah(kotlin.math.abs(remaining)),
                    dailyTargetFormatted = formatRupiah(dailyBudget),
                    usedFormatted = formatRupiah(spentToday),
                    mealsLoggedText = "$mealsLoggedCount dari 3 kali makan",
                    progressFraction = progress,
                    onDetailClick = onBudgetDetailClick,
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md)
                )
            }

            // Quick Actions: Scan Bahan & Rencana
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PangoraSpace.Md),
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    QuickActionCard(
                        icon = PangoraIcons.ScanLine,
                        label = "Scan Bahan",
                        onClick = onScanClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = PangoraIcons.CalendarDays,
                        label = "Rencana",
                        onClick = onPlanClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Horizontal Promo Banners
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
                    horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    item {
                        HomePromoCard(
                            title = "Paket hemat\nanak kos",
                            subtitle = "Mulai ${formatRupiah(menus.minOfOrNull { it.price } ?: 0)} per porsi",
                            ctaText = "Lihat menu",
                            bgColor = Primary600,
                            ctaBgColor = Neutral0,
                            ctaTextColor = Primary700,
                            imageRes = R.drawable.img_onboarding_bowl,
                            onClick = { onCategoryClick("Hemat") }
                        )
                    }
                    item {
                        HomePromoCard(
                            title = "Masak dari\nbahan di kos",
                            subtitle = "Scan bahan & dapat resep",
                            ctaText = "Scan sekarang",
                            bgColor = Secondary500,
                            ctaBgColor = Neutral0,
                            ctaTextColor = Secondary700,
                            imageRes = R.drawable.img_onboarding_kangkung,
                            onClick = onScanClick
                        )
                    }
                    items(banners, key = { it.id }) { banner ->
                        HomePromoCard(
                            title = banner.title,
                            subtitle = banner.subtitle,
                            ctaText = banner.ctaLabel,
                            bgColor = bannerColor(banner.bgColorHex),
                            ctaBgColor = Neutral0,
                            ctaTextColor = Primary700,
                            imageRes = if (banner.targetRoute == PangoraRoutes.SCAN_GUIDE) R.drawable.img_onboarding_kangkung else R.drawable.img_onboarding_bowl,
                            onClick = { onBannerClick(banner.targetRoute) }
                        )
                    }
                }
            }

            // Kategori
            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader(
                        title = "Kategori",
                        actionText = "Lihat semua",
                        onActionClick = onSeeAllMenus,
                        modifier = Modifier.padding(horizontal = PangoraSpace.Md)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(PangoraMockData.categories, key = { it.id }) { cat ->
                            PangoraCategoryTile(
                                title = cat.title,
                                imageRes = cat.imageRes,
                                selected = selectedCategory == cat.id,
                                onClick = {
                                    selectedCategory = cat.id
                                    onCategoryClick(cat.title)
                                }
                            )
                        }
                    }
                }
            }

            // Rekomendasi siang ini
            item {
                Column(
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    PangoraSectionHeader(
                        title = "Rekomendasi ${mealTimeLabel()} ini",
                        actionText = "Lihat semua",
                        onActionClick = onSeeAllMenus
                    )
                    recommended.take(2).forEach { menu ->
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
            }

            // Populer di sekitarmu
            item {
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    PangoraSectionHeader(
                        title = "Populer di sekitarmu",
                        actionText = "Lihat semua",
                        onActionClick = onSeeAllMenus,
                        modifier = Modifier.padding(horizontal = PangoraSpace.Md)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = PangoraSpace.Md),
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        items(menus.sortedByDescending { it.reviewCount }.take(5), key = { it.id }) { menu ->
                            PangoraMenuTile(
                                title = menu.title,
                                priceFormatted = formatRupiah(menu.price),
                                metaText = "${menu.rating} · ${formatDistance(menu.distanceMeters)}",
                                imageRes = menu.imageRes,
                                onClick = { onMenuClick(menu.id) }
                            )
                        }
                    }
                }
            }

            // Warung terdekat
            item {
                Column(
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    PangoraSectionHeader(
                        title = "Warung terdekat",
                        actionText = "Lihat peta",
                        onActionClick = onWarungMapClick
                    )
                    warungs.take(2).forEach { warung ->
                        PangoraStoreCard(
                            name = warung.name,
                            rating = warung.rating,
                            reviewCount = warung.reviewCount,
                            distance = formatDistance(warung.distanceMeters),
                            subtitle = "${warung.openStatus} · ${warung.categories}",
                            imageRes = warung.imageRes,
                            onClick = { onWarungClick(warung.id) }
                        )
                    }
                }
            }

            // Dari kreator yang kamu ikuti
            item {
                val followed = recipes.firstOrNull { it.author.id in followedCreatorIds }
                val featured = followed ?: recipes.firstOrNull()
                if (featured != null) {
                    Column(
                        modifier = Modifier.padding(horizontal = PangoraSpace.Md),
                        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        PangoraSectionHeader(
                            title = if (followed != null) "Dari kreator yang kamu ikuti" else "Resep dari komunitas",
                            actionText = "Lihat semua",
                            onActionClick = onSeeAllRecipes
                        )
                        PangoraRecipeFeedCard(
                            title = featured.title,
                            authorName = featured.author.name,
                            authorInitials = featured.author.initials,
                            timeAgo = featured.timeAgo,
                            durationText = "${featured.durationMinutes} mnt",
                            costFormatted = formatRupiah(featured.costPerPortion, approx = true),
                            rating = featured.rating,
                            reviewCount = featured.reviewCount,
                            recookCount = featured.recookCount,
                            commentCount = featured.commentCount,
                            imageRes = featured.imageRes,
                            photoUrl = featured.photoUrl,
                            bookmarked = featured.id in bookmarkedRecipeIds,
                            onBookmarkClick = { onToggleBookmark(featured.id) },
                            onAuthorClick = { onCreatorClick(featured.author.id) },
                            onClick = { onRecipeClick(featured.id) }
                        )
                    }
                }
            }

            // Tantangan minggu ini
            if (challenge != null) item {
                Column(
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md),
                    verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                ) {
                    PangoraSectionHeader(
                        title = "Tantangan minggu ini",
                        actionText = "Detail",
                        onActionClick = onChallengeDetailClick
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall)
                            .clickable(onClick = onChallengeDetailClick),
                        shape = PangoraRadius.ShapeLg,
                        color = Neutral0
                    ) {
                        Row(
                            modifier = Modifier.padding(PangoraSpace.Md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ilustrasi_target),
                                contentDescription = "Tantangan",
                                modifier = Modifier.size(52.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    challenge.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Neutral900
                                )
                                Text(
                                    "${challenge.daysDone} dari ${challenge.targetDays} hari · ${formatRupiah(challenge.spent)} terpakai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Neutral500
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { if (challenge.targetDays > 0) (challenge.daysDone.toFloat() / challenge.targetDays).coerceIn(0f, 1f) else 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(PangoraRadius.ShapePill),
                                    color = Accent500,
                                    trackColor = Neutral100,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            // Daily tip banner
            item {
                PangoraInfoBanner(
                    text = "Tips hari ini: tambah 1 porsi sayur di makan siang supaya serat harianmu tercukupi.",
                    modifier = Modifier.padding(horizontal = PangoraSpace.Md)
                )
            }
        }

        // Home Tour overlay (3.7 - 3.9)
        if (showTourStep != null) {
            HomeTourOverlay(
                step = showTourStep,
                onNext = onTourNext,
                onSkip = onTourSkip
            )
        }
    }
}

private fun mealTimeLabel(): String = when (PangoraAppState.currentMealSlot()) {
    MealSlotType.BREAKFAST -> "pagi"
    MealSlotType.LUNCH -> "siang"
    MealSlotType.SNACK -> "sore"
    MealSlotType.DINNER -> "malam"
}

@Composable
private fun QuickActionCard(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(
            modifier = Modifier.padding(vertical = PangoraSpace.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(PangoraRadius.ShapeMd)
                    .background(Primary50),
                contentAlignment = Alignment.Center
            ) {
                PangoraIcon(icon, contentDescription = label, tint = Primary700, size = 22.dp)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900
            )
        }
    }
}

private fun bannerColor(hex: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Primary600)

@Composable
private fun HomePromoCard(
    title: String,
    subtitle: String,
    ctaText: String,
    bgColor: Color,
    ctaBgColor: Color,
    ctaTextColor: Color,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(292.dp)
            .height(142.dp)
            .clip(PangoraRadius.ShapeXl)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(PangoraSpace.Md)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.62f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral0,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Neutral0.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                // Teks dari panel admin bisa panjang; tombol di bawahnya tidak boleh ikut terjepit.
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(PangoraRadius.ShapePill)
                    .background(ctaBgColor)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = ctaText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ctaTextColor
                )
            }
        }
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .size(96.dp)
                .align(Alignment.CenterEnd),
            contentScale = ContentScale.Fit
        )
    }
}
