package com.pangora.app.core.designsystem.components

import com.pangora.app.core.util.resolvePhotoUrl
import coil3.compose.AsyncImage
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral200
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary50
import com.pangora.app.core.designsystem.theme.Primary500
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Primary800
import com.pangora.app.core.designsystem.theme.Secondary500
import com.pangora.app.core.designsystem.theme.SemanticInfo
import com.pangora.app.core.designsystem.theme.ShadowColorSmall

@Composable
fun PangoraBudgetHeroCard(
    remainingFormatted: String,
    dailyTargetFormatted: String,
    usedFormatted: String,
    mealsLoggedText: String,
    progressFraction: Float,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Sisa budget hari ini"
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(PangoraRadius.ShapeXl)
            .background(Primary600)
    ) {
        PangoraDecoCircles(
            modifier = Modifier.matchParentSize(),
            topRightColor = Primary500.copy(alpha = 0.5f),
            bottomLeftColor = Primary800.copy(alpha = 0.25f)
        )
        Column(modifier = Modifier.padding(PangoraSpace.Lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral0.copy(alpha = 0.85f)
                )
                Row(
                    modifier = Modifier
                        .clip(PangoraRadius.ShapePill)
                        .background(Primary800.copy(alpha = 0.55f))
                        .clickable(onClick = onDetailClick)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detail",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Neutral0
                    )
                    PangoraIcon(
                        iconRes = PangoraIcons.ChevronRight,
                        contentDescription = null,
                        tint = Neutral0,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = remainingFormatted,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                    color = Neutral0
                )
                Text(
                    text = "dari $dailyTargetFormatted",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral0.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(PangoraRadius.ShapePill),
                color = Accent500,
                trackColor = Primary800.copy(alpha = 0.5f),
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = usedFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral0.copy(alpha = 0.85f)
                )
                Text(
                    text = mealsLoggedText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral0.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun PangoraMenuCard(
    title: String,
    priceFormatted: String,
    metaText: String,
    badgeText: String,
    badgeTone: BadgeTone,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoUrl: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            PangoraPhoto(
                photoUrl = photoUrl,
                    imageRes = imageRes,
                contentDescription = title,
                modifier = Modifier
                    .size(84.dp)
                    .clip(PangoraRadius.ShapeMd),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Neutral900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = priceFormatted,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Primary700
                    )
                    PangoraBadge(text = badgeText, tone = badgeTone)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PangoraMenuTile(
    title: String,
    priceFormatted: String,
    metaText: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoUrl: String? = null
) {
    Surface(
        modifier = modifier
            .width(164.dp)
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            PangoraPhoto(
                photoUrl = photoUrl,
                imageRes = imageRes,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(PangoraRadius.ShapeMd),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = priceFormatted,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Primary700
            )
            Text(
                text = metaText,
                style = MaterialTheme.typography.labelSmall,
                color = Neutral500,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PangoraStoreCard(
    name: String,
    rating: Double,
    reviewCount: Int,
    distance: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingPrice: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Row(
            modifier = Modifier.padding(PangoraSpace.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                modifier = Modifier
                    .size(58.dp)
                    .clip(PangoraRadius.ShapeMd)
                    .background(Primary50),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Neutral900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PangoraIcon(
                        iconRes = PangoraIcons.Star,
                        contentDescription = null,
                        tint = Accent500,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "$rating ($reviewCount) · $distance",
                        style = MaterialTheme.typography.labelSmall,
                        color = Neutral500
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingPrice != null) {
                Text(
                    text = trailingPrice,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Neutral900
                )
            } else {
                PangoraIcon(
                    iconRes = PangoraIcons.ChevronRight,
                    contentDescription = null,
                    tint = Neutral500,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PangoraRecipeFeedCard(
    title: String,
    authorName: String,
    authorInitials: String,
    timeAgo: String,
    durationText: String,
    costFormatted: String,
    rating: Double,
    reviewCount: Int,
    recookCount: Int,
    commentCount: Int,
    @DrawableRes imageRes: Int,
    bookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoUrl: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(PangoraRadius.ShapeMd)
            ) {
                PangoraPhoto(
                    photoUrl = photoUrl,
                    imageRes = imageRes,
                    contentDescription = title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Neutral0)
                        .clickable(onClick = onBookmarkClick),
                    contentAlignment = Alignment.Center
                ) {
                    PangoraIcon(
                        iconRes = PangoraIcons.Bookmark,
                        contentDescription = "Simpan resep",
                        tint = if (bookmarked) Primary600 else Neutral900,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaOverlayPill(icon = PangoraIcons.Clock, text = durationText)
                    MetaOverlayPill(icon = PangoraIcons.Wallet, text = costFormatted)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Neutral900,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clickable(onClick = onAuthorClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Primary100),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = authorInitials,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = Primary700
                    )
                }
                Text(
                    text = "$authorName · $timeAgo",
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    PangoraIcon(PangoraIcons.Star, null, Modifier.size(13.dp), Accent500)
                    Text(if (reviewCount > 0) "$rating ($reviewCount)" else "Baru", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    PangoraIcon(PangoraIcons.Camera, null, Modifier.size(13.dp), Neutral500)
                    Text("$recookCount recook", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    PangoraIcon(PangoraIcons.MessageCircle, null, Modifier.size(13.dp), Neutral500)
                    Text("$commentCount", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                }
            }
        }
    }
}

@Composable
private fun MetaOverlayPill(@DrawableRes icon: Int, text: String) {
    Row(
        modifier = Modifier
            .clip(PangoraRadius.ShapePill)
            .background(Neutral0.copy(alpha = 0.94f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PangoraIcon(icon, null, Modifier.size(12.dp), Neutral900)
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Neutral900
        )
    }
}

@Composable
fun PangoraNutritionStatTile(
    label: String,
    value: String,
    barColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .clip(PangoraRadius.ShapeLg)
            .border(1.dp, Neutral200.copy(alpha = 0.7f), PangoraRadius.ShapeLg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(modifier = Modifier.padding(PangoraSpace.Sm)) {
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(4.dp)
                    .clip(PangoraRadius.ShapePill)
                    .background(barColor)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral900,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Neutral500,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PangoraNutritionStatRow(
    calories: Int,
    proteinG: Int,
    carbsG: Int,
    fatG: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PangoraNutritionStatTile("Kalori", "$calories", Secondary500, Modifier.weight(1f), onClick)
        PangoraNutritionStatTile("Protein", "$proteinG g", Primary500, Modifier.weight(1f), onClick)
        PangoraNutritionStatTile("Karbo", "$carbsG g", Accent500, Modifier.weight(1f), onClick)
        PangoraNutritionStatTile("Lemak", "$fatG g", SemanticInfo, Modifier.weight(1f), onClick)
    }
}

@Composable
fun PangoraSettingsRow(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = Neutral900,
    iconTint: Color = Neutral900,
    iconBg: Color = Neutral100,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PangoraSpace.Md, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(PangoraRadius.ShapeMd)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            PangoraIcon(
                iconRes = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = titleColor,
            modifier = Modifier.weight(1f)
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            PangoraIcon(
                iconRes = PangoraIcons.ChevronRight,
                contentDescription = null,
                tint = Neutral500,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun PangoraCollectionCard(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(106.dp)
            .clip(PangoraRadius.ShapeLg)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Neutral900,
                maxLines = 2
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Neutral500,
            modifier = Modifier.align(Alignment.BottomStart)
        )
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .size(66.dp)
                .align(Alignment.BottomEnd),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun PangoraUploadBox(
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes previewImage: Int? = null,
    photoUrl: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(PangoraRadius.ShapeLg)
            .background(if (previewImage != null) Neutral0 else Primary50)
            .border(1.5.dp, Primary500.copy(alpha = 0.5f), PangoraRadius.ShapeLg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl != null) {
            AsyncImage(
                model = resolvePhotoUrl(photoUrl),
                contentDescription = label,
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentScale = ContentScale.Crop
            )
        } else if (previewImage != null) {
            Image(
                painter = painterResource(id = previewImage),
                contentDescription = label,
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Neutral0),
                    contentAlignment = Alignment.Center
                ) {
                    PangoraIcon(
                        iconRes = PangoraIcons.ImagePlus,
                        contentDescription = null,
                        tint = Primary600,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Primary700
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500
                )
            }
        }
    }
}

@Composable
fun PangoraStatCard(
    value: String,
    label: String,
    @DrawableRes imageRes: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, PangoraRadius.ShapeLg, ambientColor = ShadowColorSmall, spotColor = ShadowColorSmall)
            .clip(PangoraRadius.ShapeLg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = PangoraRadius.ShapeLg,
        color = Neutral0
    ) {
        Column(
            modifier = Modifier.padding(PangoraSpace.Sm),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = label,
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Neutral900,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Neutral500,
                maxLines = 2
            )
        }
    }
}

/** Foto unggahan pengguna; kalau tidak ada atau gagal dimuat, memakai gambar bawaan [imageRes]. */
@Composable
fun PangoraPhoto(
    photoUrl: String?,
    @DrawableRes imageRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallback = painterResource(id = imageRes)
    if (photoUrl.isNullOrBlank()) {
        Image(painter = fallback, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale)
    } else {
        AsyncImage(
            model = resolvePhotoUrl(photoUrl),
            contentDescription = contentDescription,
            modifier = modifier,
            placeholder = fallback,
            error = fallback,
            contentScale = contentScale
        )
    }
}
