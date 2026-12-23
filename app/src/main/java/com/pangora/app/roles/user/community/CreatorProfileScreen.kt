package com.pangora.app.roles.user.community

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.model.CreatorItem
import com.pangora.app.core.model.RecipeItem

/**
 * Implements Figma frames:
 * - 9.4 Profil Kreator
 * - 9.4b Profil Kreator · Diikuti
 * - 9.4s Sheet · Kirim Pesan
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorProfileScreen(
    creator: CreatorItem,
    isOwnProfile: Boolean,
    isBusy: Boolean,
    isFollowed: Boolean,
    recipes: List<RecipeItem>,
    onToggleFollow: () -> Unit,
    onSendMessage: (text: String, onSuccess: () -> Unit) -> Unit,
    onRecipeClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val shown = when (tabIndex) {
        1 -> recipes.sortedByDescending { it.recookCount }
        else -> recipes
    }
    var showMessageSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Profil Kreator", onBackClick = onBackClick)
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(PangoraSpace.Lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier.size(76.dp).clip(CircleShape).background(Primary100),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(creator.initials, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = Primary700)
                        }
                        Text(creator.name, style = MaterialTheme.typography.headlineSmall, color = Neutral900)
                        Text(listOfNotNull(creator.handle.ifBlank { null }, creator.joinedYear.ifBlank { null }?.let { "Kreator sejak $it" }).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        if (creator.bio.isNotBlank()) Text(creator.bio, style = MaterialTheme.typography.bodySmall, color = Neutral500, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            CreatorStat("${maxOf(creator.recipeCount, recipes.size)}", "Resep")
                            CreatorStat(creator.followerCountLabel, "Pengikut")
                            CreatorStat("${creator.recookCount}", "Recook")
                        }
                        Spacer(Modifier.height(4.dp))
                        if (!isOwnProfile) Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                            if (isFollowed) {
                                PangoraOutlinedButton(
                                    text = "Diikuti",
                                    onClick = onToggleFollow,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                PangoraPrimaryButton(
                                    text = "Ikuti",
                                    onClick = onToggleFollow,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            PangoraOutlinedButton(
                                text = "Kirim Pesan",
                                onClick = { showMessageSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            item {
                PangoraSegmentedControl(
                    options = listOf("Terbaru", "Populer"),
                    selectedIndex = tabIndex,
                    onOptionSelected = { tabIndex = it }
                )
            }
            if (shown.isEmpty()) {
                item { Text("Belum ada resep yang terbit.", style = MaterialTheme.typography.bodyMedium, color = Neutral500) }
            }
            items(shown, key = { it.id }) { recipe ->
                PangoraMenuCard(
                    title = recipe.title,
                    priceFormatted = formatRupiah(recipe.costPerPortion, approx = true),
                    metaText = "${recipe.durationMinutes} mnt · ${recipe.recookCount} recook",
                    badgeText = recipe.category.ifBlank { "Resep" },
                    badgeTone = BadgeTone.Green,
                    imageRes = recipe.imageRes,
                    photoUrl = recipe.photoUrl,
                    onClick = { onRecipeClick(recipe.id) }
                )
            }
        }
    }

    // 9.4s Sheet · Kirim Pesan
    if (showMessageSheet) {
        var msg by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showMessageSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Neutral0, shape = PangoraRadius.ShapeXl) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Kirim pesan ke kreator", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                Text("Pesanmu akan masuk ke kotak pesan ${creator.name}.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                PangoraTextField(value = msg, onValueChange = { msg = it }, placeholder = "Halo kak, mau tanya soal resep...", singleLine = false, minLines = 3)
                PangoraPrimaryButton(
                    text = "Kirim Pesan",
                    enabled = msg.isNotBlank() && !isBusy,
                    onClick = { onSendMessage(msg.trim()) { showMessageSheet = false } }
                )
            }
        }
    }
}

@Composable
private fun CreatorStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Neutral900)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Neutral500)
    }
}
