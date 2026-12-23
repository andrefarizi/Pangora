package com.pangora.app.roles.user.profile

import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import com.pangora.app.core.util.matchesAllWords
import com.pangora.app.core.util.isValidEmail
import com.pangora.app.core.util.formatDistance
import com.pangora.app.core.util.PangoraDates
import com.pangora.app.core.model.AchievementSummary
import com.pangora.app.core.model.TasteOptions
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
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onSave: (name: String, email: String, phone: String, livingPlace: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var email by remember { mutableStateOf(profile.email) }
    var phone by remember { mutableStateOf(profile.phone) }
    var livingPlace by remember { mutableStateOf(profile.livingPlace) }
    val nameError = "Nama minimal 2 huruf".takeIf { name.trim().length < 2 }
    val emailError = "Format email belum benar".takeIf { !isValidEmail(email) }
    val phoneError = "Isi 9–15 angka, boleh diawali +".takeIf { phone.isNotBlank() && !Regex("^\\+?\\d{9,15}$").matches(phone.filterNot { it == ' ' || it == '-' }) }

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
            PangoraTextField(value = name, onValueChange = { name = it }, label = "Nama lengkap", helperText = nameError, isError = nameError != null)
            PangoraTextField(value = email, onValueChange = { email = it }, label = "Email", helperText = emailError, isError = emailError != null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            PangoraTextField(value = phone, onValueChange = { phone = it }, label = "Nomor HP", helperText = phoneError, isError = phoneError != null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            PangoraTextField(value = livingPlace, onValueChange = { livingPlace = it }, label = "Tempat tinggal")
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(
                text = if (isBusy) "Menyimpan…" else "Simpan Perubahan",
                enabled = nameError == null && emailError == null && phoneError == null && !isBusy,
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
    isBusy: Boolean,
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
                    TasteOptions.restrictions.forEach { item ->
                        PangoraChip(item, item in restrictions, {
                            restrictions = if (item in restrictions) restrictions - item else restrictions + item
                        })
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Alergi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TasteOptions.allergies.forEach { item ->
                        PangoraChip(item, item in allergies, {
                            allergies = TasteOptions.toggleAllergy(allergies, item)
                        })
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tingkat pedas", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TasteOptions.spiceLevels.forEach { item ->
                        PangoraChip(item, spice == item, { spice = item })
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(PangoraSpace.Lg)) {
            PangoraPrimaryButton(text = if (isBusy) "Menyimpan…" else "Simpan Preferensi", enabled = !isBusy, onClick = { onSave(restrictions, allergies, spice) })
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
            val emptyText = when {
                tabIndex == 0 && favoriteMenus.isEmpty() -> "Belum ada menu favorit. Ketuk ikon hati di halaman menu."
                tabIndex == 1 && savedRecipes.isEmpty() -> "Belum ada resep tersimpan. Ketuk ikon simpan di halaman resep."
                tabIndex == 2 && warungs.isEmpty() -> "Warung dari menu favoritmu akan muncul di sini."
                else -> null
            }
            if (emptyText != null) {
                item { Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = Neutral500) }
            }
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
                        { onRecipeClick(r.id) },
                        photoUrl = r.photoUrl
                    )
                }
                else -> items(warungs, key = { it.id }) { w ->
                    PangoraStoreCard(w.name, w.rating, w.reviewCount, formatDistance(w.distanceMeters), w.categories, w.imageRes, { onWarungClick(w.id) })
                }
            }
        }
    }
}

/** Figma 11.5 Pencapaian */
@Composable
fun AchievementsScreen(
    summary: AchievementSummary,
    dailyBudget: Int,
    onBackClick: () -> Unit
) {
    val today = PangoraDates.today()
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
                                    "Streak ${summary.streakDays} hari",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Neutral0
                                )
                                Text(
                                    if (summary.streakDays > 0) "Makan sesuai budget ${summary.streakDays} hari berturut-turut!" else "Catat makanmu dan jaga di bawah ${formatRupiah(dailyBudget)} untuk memulai streak.",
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
                            PangoraDates.weekOf(today).forEach { date ->
                                val done = date in summary.loggedDates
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
                                        text = PangoraDates.dayShort(date),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Neutral0.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            summary.challenge?.let { challenge -> item {
                Surface(shape = PangoraRadius.ShapeXl, color = Neutral0, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(PangoraSpace.Lg), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tantangan minggu ini", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        Text(challenge.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                        LinearProgressIndicator(
                            progress = { (challenge.daysDone.toFloat() / challenge.targetDays.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(PangoraRadius.ShapePill),
                            color = Accent500,
                            trackColor = Neutral100,
                            strokeCap = StrokeCap.Round
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${challenge.daysDone} dari ${challenge.targetDays} hari", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Primary700)
                            Text("${formatRupiah(challenge.spent)} terpakai", style = MaterialTheme.typography.labelSmall, color = Neutral500)
                        }
                    }
                }
            } }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lencana", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
                    Text("${summary.badges.count { it.unlocked }} dari ${summary.badges.size}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Primary700)
                }
            }
            item {
                // 3-col × 2-row badge grid matching Figma 11.5
                Column(verticalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    summary.badges.chunked(3).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                            rowItems.forEach { badge ->
                                val title = badge.title
                                val unlocked = badge.unlocked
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
                                                    painterResource(badge.imageRes),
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
                                        if (!unlocked && badge.progressLabel.isNotBlank()) {
                                            Text(badge.progressLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Neutral500, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

/** Figma 11.6 Pusat Bantuan */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    firstName: String,
    faqs: List<FaqEntry>,
    isBusy: Boolean,
    onBackClick: () -> Unit,
    onSubmitTicket: (subject: String, message: String, onSuccess: () -> Unit) -> Unit
) {
    var showContactSheet by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf(faqs.firstOrNull()?.id) }
    val filtered = faqs.filter { matchesAllWords(query, it.topic, it.question, it.answer) }
    fun articles(topic: String) = "${faqs.count { it.topic == topic }} artikel"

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
                Text(if (firstName.isBlank()) "Hai, ada yang bisa dibantu?" else "Hai $firstName, ada yang bisa dibantu?", style = MaterialTheme.typography.headlineSmall, color = Neutral900)
                Text("Cari jawaban atau pilih topik di bawah.", style = MaterialTheme.typography.bodySmall, color = Neutral500)
                Spacer(Modifier.height(PangoraSpace.Sm))
                PangoraSearchBar(query, { query = it }, "Cari pertanyaan...", showFilterButton = false)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    TopicTile("Budget", articles("Budget"), Primary100, Modifier.weight(1f)) { query = if (query == "Budget") "" else "Budget" }
                    TopicTile("Scan Bahan", articles("Scan Bahan"), Secondary100, Modifier.weight(1f)) { query = if (query == "Scan Bahan") "" else "Scan Bahan" }
                }
                Spacer(Modifier.height(PangoraSpace.Xs))
                Row(horizontalArrangement = Arrangement.spacedBy(PangoraSpace.Sm)) {
                    TopicTile("Rencana", articles("Rencana"), Accent100, Modifier.weight(1f)) { query = if (query == "Rencana") "" else "Rencana" }
                    TopicTile("Akun & Kreator", articles("Akun"), SemanticInfoSoft, Modifier.weight(1f)) { query = if (query == "Akun") "" else "Akun" }
                }
            }
            item {
                Text("Pertanyaan umum", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Neutral900)
            }
            if (filtered.isEmpty()) {
                item { Text("Belum ada jawaban yang cocok. Tulis pertanyaanmu ke tim kami di bawah.", style = MaterialTheme.typography.bodyMedium, color = Neutral500) }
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
                onClick = { showContactSheet = true }
            )
        }
    }

    if (showContactSheet) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showContactSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Neutral0,
            shape = PangoraRadius.ShapeXl
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = PangoraSpace.Lg).padding(bottom = PangoraSpace.Lg),
                verticalArrangement = Arrangement.spacedBy(PangoraSpace.Md)
            ) {
                Text("Hubungi Tim Pangora", style = MaterialTheme.typography.titleLarge, color = Neutral900)
                PangoraTextField(value = subject, onValueChange = { subject = it }, label = "Judul", placeholder = "Contoh: Budget tidak berubah")
                PangoraTextField(value = message, onValueChange = { message = it }, label = "Ceritakan masalahnya", placeholder = "Apa yang terjadi, dan di halaman mana?", singleLine = false, minLines = 3)
                PangoraPrimaryButton(
                    text = if (isBusy) "Mengirim…" else "Kirim",
                    enabled = subject.trim().length >= 3 && message.trim().length >= 5 && !isBusy,
                    onClick = { onSubmitTicket(subject.trim(), message.trim()) { showContactSheet = false } }
                )
            }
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
                            onCheckedChange = { if (masterEnabled) onToggleReminder(rm.id) else onToggleMaster(true) }
                        )
                    }
                }
            }
        }
    }
}
