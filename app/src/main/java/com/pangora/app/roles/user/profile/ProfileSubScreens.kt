package com.pangora.app.roles.user.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pangora.app.R
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.designsystem.components.BadgeTone
import com.pangora.app.core.designsystem.components.PangoraBadge
import com.pangora.app.core.designsystem.components.PangoraChip
import com.pangora.app.core.designsystem.components.PangoraIcon
import com.pangora.app.core.designsystem.components.PangoraIcons
import com.pangora.app.core.designsystem.components.PangoraMenuCard
import com.pangora.app.core.designsystem.components.PangoraOutlinedButton
import com.pangora.app.core.designsystem.components.PangoraPrimaryButton
import com.pangora.app.core.designsystem.components.PangoraSearchBar
import com.pangora.app.core.designsystem.components.PangoraSegmentedControl
import com.pangora.app.core.designsystem.components.PangoraStoreCard
import com.pangora.app.core.designsystem.components.PangoraTextField
import com.pangora.app.core.designsystem.components.PangoraToggle
import com.pangora.app.core.designsystem.components.PangoraTopBar
import com.pangora.app.core.designsystem.theme.Accent100
import com.pangora.app.core.designsystem.theme.Accent500
import com.pangora.app.core.designsystem.theme.Neutral0
import com.pangora.app.core.designsystem.theme.Neutral100
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral900
import com.pangora.app.core.designsystem.theme.PangoraRadius
import com.pangora.app.core.designsystem.theme.PangoraSpace
import com.pangora.app.core.designsystem.theme.Primary100
import com.pangora.app.core.designsystem.theme.Primary600
import com.pangora.app.core.designsystem.theme.Primary700
import com.pangora.app.core.designsystem.theme.Secondary100
import com.pangora.app.core.designsystem.theme.SemanticInfoSoft
import com.pangora.app.core.model.AchievementEntry
import com.pangora.app.core.model.FaqEntry
import com.pangora.app.core.model.MealReminderEntry
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.model.UserProfile
import com.pangora.app.core.model.WarungItem

/** Figma 11.2 Edit Profil */
@Composable
fun EditProfileScreen(
    profile: UserProfile,
    onBackClick: () -> Unit,
    onSave: (name: String, email: String, phone: String, livingPlace: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var email by remember { mutableStateOf(profile.email) }
    var phone by remember { mutableStateOf(profile.phone) }
    var livingPlace by remember { mutableStateOf(profile.livingPlace) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Edit Profil", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_anak_kos),
                contentDescription = name,
                modifier = Modifier.size(92.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Text("Ganti foto", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
            PangoraTextField(value = name, onValueChange = { name = it }, label = "Nama lengkap")
            PangoraTextField(value = email, onValueChange = { email = it }, label = "Email")
            PangoraTextField(value = phone, onValueChange = { phone = it }, label = "Nomor HP")
            PangoraTextField(value = livingPlace, onValueChange = { livingPlace = it }, label = "Tempat tinggal")
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = "Simpan Perubahan",
                onClick = { onSave(name.trim(), email.trim(), phone.trim(), livingPlace.trim()) }
            )
        }
    }
}

/** Figma 11.3 Preferensi Makan */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EatingPreferencesScreen(
    selectedRestrictions: Set<String>,
    selectedAllergies: Set<String>,
    spiceLevel: String,
    onSave: (Set<String>, Set<String>, String) -> Unit,
    onBackClick: () -> Unit
) {
    var restrictions by remember { mutableStateOf(selectedRestrictions) }
    var allergies by remember { mutableStateOf(selectedAllergies) }
    var spice by remember { mutableStateOf(spiceLevel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Preferensi Makan", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Lg)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pantangan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Halal", "Vegetarian", "Vegan", "Rendah Gula", "Rendah Garam").forEach { item ->
                        PangoraChip(item, item in restrictions, {
                            restrictions = if (item in restrictions) restrictions - item else restrictions + item
                        })
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Alergi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Kacang", "Seafood", "Telur", "Susu", "Gluten").forEach { item ->
                        PangoraChip(item, item in allergies, {
                            allergies = if (item in allergies) allergies - item else allergies + item
                        })
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tingkat pedas", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tidak pedas", "Sedang", "Pedas", "Super pedas").forEach { item ->
                        PangoraChip(item, spice == item, { spice = item })
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = "Simpan Preferensi", onClick = { onSave(restrictions, allergies, spice) })
        }
    }
}

/** Figma 11.4 Favorit */
@Composable
fun FavoritesScreen(
    favoriteMenus: List<MenuItem>,
    savedRecipes: List<RecipeItem>,
    warungs: List<WarungItem>,
    onMenuClick: (String) -> Unit,
    onRecipeClick: (String) -> Unit,
    onWarungClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Favorit", onBackClick = onBackClick)
        Box(modifier = Modifier.padding(horizontal = PangoraSpace.Md)) {
            PangoraSegmentedControl(listOf("Menu", "Resep", "Warung"), tabIndex, { tabIndex = it })
        }
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            when (tabIndex) {
                0 -> items(favoriteMenus, key = { it.id }) { m ->
                    PangoraMenuCard(
                        m.title, formatRupiah(m.price), "${m.calories} kkal · ${m.warungName}",
                        m.badgeLabel, if (m.isHemat) BadgeTone.Yellow else BadgeTone.Green, m.imageRes,
                        { onMenuClick(m.id) }
                    )
                }
                1 -> items(savedRecipes, key = { it.id }) { r ->
                    PangoraMenuCard(
                        r.title, formatRupiah(r.costPerPortion, approx = true), "${r.durationMinutes} mnt · ${r.author.name}",
                        "Disimpan", BadgeTone.Green, r.imageRes,
                        { onRecipeClick(r.id) }
                    )
                }
                else -> items(warungs.take(3), key = { it.id }) { w ->
                    PangoraStoreCard(w.name, w.rating, w.reviewCount, "${w.distanceMeters} m", w.categories, w.imageRes, { onWarungClick(w.id) })
                }
            }
        }
    }
}

/** Figma 11.5 Pencapaian */
@Composable
fun AchievementsScreen(
    achievements: List<AchievementEntry>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Pencapaian", onBackClick = onBackClick)
        LazyColumn(
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
        ) {
            item {
                // Green #0A835D hero streak card matching Figma 11.5
                Surface(
                    shape = PangoraRadius.ShapeXl,
                    color = Color(0xFF0A835D),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(PangoraSpace.Lg),
                        verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Neutral0.copy(alpha = 0.16f),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                    Image(
                                        painterResource(R.drawable.img_ilustrasi_api),
                                        contentDescription = "Streak",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                            Column {
                                Text(
                                    "Streak 9 hari",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Neutral0
                                )
                                Text(
                                    "Makan sesuai budget 9 hari berturut-turut!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Neutral0.copy(alpha = 0.85f)
                                )
                            }
                        }
                        // 7 day circles: 6 yellow checks + 1 dark green
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("S", "S", "R", "K", "J", "S", "M").forEachIndexed { idx, day ->
                                val done = idx < 6
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (done) Accent500 else Color(0xFF065E42)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) {
                                            PangoraIcon(PangoraIcons.Check, contentDescription = null, tint = Neutral900, size = 16.dp)
                                        }
                                    }
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Neutral0.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tantangan minggu ini", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        Text("7 hari makan sehat di bawah Rp150.000", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        LinearProgressIndicator(
                            progress = { 5f / 7f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
                            color = Accent500,
                            trackColor = Neutral100,
                            strokeCap = StrokeCap.Round
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("5 dari 7 hari", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            Text("Rp98.000 terpakai", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lencana", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text("3 dari 6", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
                }
            }
            item {
                // 3-col × 2-row badge grid matching Figma 11.5
                val gridBadges = listOf(
                    Triple("Master Hemat", true, R.drawable.img_ilustrasi_uang),
                    Triple("Pejuang Sayur", true, R.drawable.img_ilustrasi_sayur),
                    Triple("Koki Kos", true, R.drawable.img_ilustrasi_koki),
                    Triple("Sarapan Rajin", false, R.drawable.img_pengingat_sarapan),
                    Triple("Streak 30 Hari", false, R.drawable.img_ilustrasi_api),
                    Triple("Juara Budget", false, R.drawable.img_ilustrasi_piala)
                )
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    gridBadges.chunked(3).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                            rowItems.forEach { (title, unlocked, imgRes) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = PangoraRadius.ShapeLg,
                                    color = if (unlocked) Neutral0 else Neutral100
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(CircleShape)
                                                .background(if (unlocked) Primary100.copy(alpha = 0.6f) else Neutral0.copy(alpha = 0.6f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (unlocked) {
                                                Image(
                                                    painterResource(imgRes),
                                                    contentDescription = title,
                                                    modifier = Modifier.size(34.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                            } else {
                                                PangoraIcon(PangoraIcons.Lock, contentDescription = "Terkunci", tint = Neutral500, size = 20.dp)
                                            }
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = if (unlocked) Neutral900 else Neutral500,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Figma 11.6 Pusat Bantuan */
@Composable
fun HelpCenterScreen(
    faqs: List<FaqEntry>,
    onBackClick: () -> Unit,
    onContactSupportClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf(faqs.firstOrNull()?.id) }
    val filtered = if (query.isBlank()) faqs else faqs.filter {
        it.question.lowercase().contains(query.lowercase()) || it.answer.lowercase().contains(query.lowercase())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Pusat Bantuan", onBackClick = onBackClick)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(PangoraSpace.Md),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            item {
                Text("Hai Raka, ada yang bisa dibantu?", style = MaterialTheme.typography.headlineSmall, color = Neutral900)
                Text("Cari jawaban atau pilih topik di bawah.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                Spacer(Modifier.height(PangoraSpace.Sm))
                PangoraSearchBar(query, { query = it }, "Cari pertanyaan...", showFilterButton = false)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    TopicTile("Budget", "6 artikel", Primary100, Modifier.weight(1f)) { query = "budget" }
                    TopicTile("Scan Bahan", "5 artikel", Secondary100, Modifier.weight(1f)) { query = "scan" }
                }
                Spacer(Modifier.height(PangoraSpace.Xs))
                Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    TopicTile("Rencana", "4 artikel", Accent100, Modifier.weight(1f)) { query = "rencana" }
                    TopicTile("Akun & Kreator", "4 artikel", SemanticInfoSoft, Modifier.weight(1f)) { query = "kreator" }
                }
            }
            item {
                Text("Pertanyaan umum", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            }
            items(filtered, key = { it.id }) { faq ->
                val expanded = expandedId == faq.id
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(PangoraRadius.ShapeLg).clickable { expandedId = if (expanded) null else faq.id },
                    shape = PangoraRadius.ShapeLg,
                    color = Neutral0
                ) {
                    Column(modifier = Modifier.padding(PangoraSpace.Md)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(faq.question, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900, modifier = Modifier.weight(1f))
                            PangoraIcon(
                                icon = PangoraIcons.ChevronDown,
                                contentDescription = null,
                                tint = Neutral500,
                                size = 18.dp,
                                modifier = Modifier.rotate(if (expanded) 180f else 0f)
                            )
                        }
                        if (expanded) {
                            Spacer(Modifier.height(8.dp))
                            Text(faq.answer, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraOutlinedButton(
                text = "Hubungi Tim Pangora",
                leadingIcon = PangoraIcons.Headset,
                onClick = onContactSupportClick
            )
        }
    }
}

@Composable
private fun TopicTile(title: String, subtitle: String, bg: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.clip(PangoraRadius.ShapeLg).clickable(onClick = onClick), shape = PangoraRadius.ShapeLg, color = bg) {
        Column(modifier = Modifier.padding(PangoraSpace.Md)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Neutral500)
        }
    }
}

/** Figma 11.7 Pengingat Makan */
@Composable
fun MealRemindersScreen(
    masterEnabled: Boolean,
    reminders: List<MealReminderEntry>,
    onToggleMaster: (Boolean) -> Unit,
    onToggleReminder: (String) -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PangoraTopBar(title = "Pengingat Makan", onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PangoraSpace.Lg),
            verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
        ) {
            Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(PangoraSpace.Md), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aktifkan pengingat", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        Text("Matikan untuk menghentikan semua notifikasi", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                    }
                    PangoraToggle(checked = masterEnabled, onCheckedChange = onToggleMaster)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Waktu makan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral500)
            reminders.forEach { rm ->
                val imgRes = when (rm.id) {
                    "rm1" -> R.drawable.img_pengingat_sarapan
                    "rm2" -> R.drawable.img_pengingat_siang
                    "rm3" -> R.drawable.img_pengingat_malam
                    else -> R.drawable.img_pengingat_catat
                }
                Surface(shape = PangoraRadius.ShapeLg, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(PangoraSpace.Md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(PangoraRadius.ShapeMd)
                                .background(Primary100.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = imgRes),
                                contentDescription = rm.title,
                                modifier = Modifier.size(32.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rm.title} · ${rm.time}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                            Text(rm.subtitle, style = MaterialTheme.typography.bodySmall, color = Neutral500)
                        }
                        PangoraToggle(
                            checked = masterEnabled && rm.enabled,
                            onCheckedChange = { onToggleReminder(rm.id) }
                        )
                    }
                }
            }
        }
    }
}
