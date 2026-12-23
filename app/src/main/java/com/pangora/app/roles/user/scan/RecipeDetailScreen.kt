package com.pangora.app.roles.user.scan

import com.pangora.app.core.designsystem.components.PangoraPhoto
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
import androidx.compose.foundation.shape.CircleShape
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
import com.pangora.app.core.designsystem.components.PangoraCircleIconButton
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSectionHeader
import com.pangora.app.core.designsystem.components.PangoraStepper
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.RecipeItem

/** Figma 8.7 Detail Resep */
@Composable
fun RecipeDetailScreen(
    recipe: RecipeItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onShareClick: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onCommentsClick: () -> Unit,
    onRecookClick: () -> Unit,
    onStartCookingClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var portions by remember(recipe.id, recipe.portions) { mutableIntStateOf(recipe.portions) }

    Box(modifier = Modifier.fillMaxSize().background(Neutral50)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(264.dp)) {
                PangoraPhoto(
                    photoUrl = recipe.photoUrl,
                    imageRes = recipe.imageRes,
                    contentDescription = recipe.title,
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PangoraCircleIconButton(
                            icon = PangoraIcons.Share2,
                            contentDescription = "Bagikan",
                            onClick = onShareClick
                        )
                        PangoraCircleIconButton(
                            icon = PangoraIcons.Bookmark,
                            contentDescription = "Simpan",
                            iconTint = if (isBookmarked) Primary600 else Neutral900,
                            onClick = onToggleBookmark
                        )
                    }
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
                    Text(recipe.title, style = MaterialTheme.typography.headlineMedium, color = Neutral900)
                    Text(recipe.description, style = MaterialTheme.typography.bodyMedium, color = Neutral500)

                    // 3 stat chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecipeMetaBox("${recipe.durationMinutes} menit", "Waktu masak", Modifier.weight(1f))
                        RecipeMetaBox(formatRupiah(recipe.costPerPortion, approx = true), "Per porsi", Modifier.weight(1f))
                        RecipeMetaBox(recipe.difficulty, "Tingkat", Modifier.weight(1f))
                    }

                    // Author Row
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(PangoraRadius.ShapeLg)
                            .clickable { onAuthorClick(recipe.author.id) },
                        shape = PangoraRadius.ShapeLg,
                        color = Neutral0
                    ) {
                        Row(
                            modifier = Modifier.padding(PangoraSpace.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(Primary100),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(recipe.author.initials, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recipe.author.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                                Text(recipe.author.handle.ifBlank { "Kreator Pangora" }, style = MaterialTheme.typography.labelSmall, color = Neutral500)
                            }
                            Text("Profil", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
                        }
                    }

                    // Portion stepper & ingredients
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bahan-bahan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        PangoraStepper(value = portions, onValueChange = { portions = it })
                    }
                    Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(PangoraSpace.Md),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            recipe.ingredients.forEach { ing ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PangoraIcon(PangoraIcons.CircleCheck, contentDescription = null, tint = Primary600, size = 18.dp)
                                    Text(ing.name, style = MaterialTheme.typography.bodyMedium, color = Neutral900, modifier = Modifier.weight(1f))
                                    Text(scaleAmount(ing.amount, portions, recipe.portions), style = MaterialTheme.typography.bodySmall, color = Neutral500)
                                }
                            }
                        }
                    }

                    // Langkah preview
                    PangoraSectionHeader("Langkah memasak", "${recipe.steps.size} langkah", onStartCookingClick)
                    recipe.steps.take(2).forEach { step ->
                        Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(PangoraSpace.Md), horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Primary600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${step.number}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Neutral0)
                                }
                                Text(step.instruction, style = MaterialTheme.typography.bodySmall, color = Neutral900, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Recook & Comments links
                    Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                        PangoraOutlinedButton(
                            text = "Kirim Recook (${recipe.recookCount})",
                            onClick = onRecookClick,
                            modifier = Modifier.weight(1f)
                        )
                        PangoraOutlinedButton(
                            text = "Komentar (${recipe.commentCount})",
                            onClick = onCommentsClick,
                            modifier = Modifier.weight(1f)
                        )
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
                PangoraPrimaryButton(text = "Mulai Masak", enabled = recipe.steps.isNotEmpty(), onClick = onStartCookingClick)
            }
        }
    }
}

/** Menyesuaikan angka di awal takaran dengan jumlah porsi, misalnya "2 butir" untuk 2 porsi menjadi "4 butir" untuk 4. */
private fun scaleAmount(amount: String, portions: Int, basePortions: Int): String {
    if (portions == basePortions || basePortions <= 0) return amount
    val match = Regex("^(\\d+)(?:/(\\d+)|[.,](\\d+))?(?![\\d–-])").find(amount) ?: return amount
    val (whole, denominator, decimals) = match.destructured
    val base = when {
        denominator.isNotEmpty() -> whole.toDouble() / (denominator.toDouble().takeIf { it > 0 } ?: return amount)
        decimals.isNotEmpty() -> "$whole.$decimals".toDouble()
        else -> whole.toDouble()
    }
    val scaled = Math.round(base * portions / basePortions * 100) / 100.0
    val label = if (scaled % 1.0 == 0.0) scaled.toLong().toString() else scaled.toString().replace('.', ',')
    return label + amount.removeRange(match.range)
}

@Composable
private fun RecipeMetaBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = PangoraRadius.ShapeLg, color = Neutral0) {
        Column(modifier = Modifier.padding(PangoraSpace.Sm), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Neutral500)
        }
    }
}
