package com.pangora.app.data.mapper

import com.pangora.app.core.util.PangoraDates
import androidx.annotation.DrawableRes
import com.pangora.app.R
import com.pangora.app.core.model.*
import com.pangora.app.data.remote.dto.*

@DrawableRes
fun resolveDrawableKey(key: String?): Int = when (key) {
    "img_menu_nasi_ayam_bakar_kangkung" -> R.drawable.img_menu_nasi_ayam_bakar_kangkung
    "img_menu_nasi_telur_balado_sop" -> R.drawable.img_menu_nasi_telur_balado_sop
    "img_menu_ayam_geprek" -> R.drawable.img_menu_ayam_geprek
    "img_menu_soto_ayam" -> R.drawable.img_menu_soto_ayam
    "img_menu_gado_gado" -> R.drawable.img_menu_gado_gado
    "img_menu_bubur_ayam" -> R.drawable.img_menu_bubur_ayam
    "img_menu_mie_kuah_telur_sawi" -> R.drawable.img_menu_mie_kuah_telur_sawi
    "img_menu_nasi_ikan_goreng_lalapan" -> R.drawable.img_menu_nasi_ikan_goreng_lalapan
    "img_menu_nasi_tempe_orek_bayam" -> R.drawable.img_menu_nasi_tempe_orek_bayam
    "img_menu_nasi_telur_ceplok" -> R.drawable.img_menu_nasi_telur_ceplok
    "img_menu_telur_dadar_sayur" -> R.drawable.img_menu_telur_dadar_sayur
    "img_menu_semur_daging" -> R.drawable.img_menu_semur_daging
    "img_menu_ayam_bumbu_rendang" -> R.drawable.img_menu_ayam_bumbu_rendang
    "img_menu_tumis_bayam_tempe_telur" -> R.drawable.img_menu_tumis_bayam_tempe_telur
    "img_menu_nasi_goreng_telur" -> R.drawable.img_menu_nasi_goreng_telur
    "img_menu_sayur_sop_ayam" -> R.drawable.img_menu_sayur_sop_ayam
    "img_menu_cah_kangkung_bawang" -> R.drawable.img_menu_cah_kangkung_bawang
    "img_pengingat_sarapan" -> R.drawable.img_pengingat_sarapan
    "img_pengingat_siang" -> R.drawable.img_pengingat_siang
    "img_pengingat_malam" -> R.drawable.img_pengingat_malam
    "img_pengingat_catat" -> R.drawable.img_pengingat_catat
    "img_onboarding_kangkung" -> R.drawable.img_onboarding_kangkung
    "img_ilustrasi_api" -> R.drawable.img_ilustrasi_api
    "img_ilustrasi_koki" -> R.drawable.img_ilustrasi_koki
    "img_ilustrasi_piala" -> R.drawable.img_ilustrasi_piala
    "img_ilustrasi_sayur" -> R.drawable.img_ilustrasi_sayur
    "img_ilustrasi_target" -> R.drawable.img_ilustrasi_target
    "img_ilustrasi_uang" -> R.drawable.img_ilustrasi_uang
    "img_cari_under10k" -> R.drawable.img_cari_under10k
    "img_cari_15min" -> R.drawable.img_cari_15min
    "img_cari_no_cook" -> R.drawable.img_cari_no_cook
    "img_cari_protein" -> R.drawable.img_cari_protein
    "img_warung_bu_sri" -> R.drawable.img_warung_bu_sri
    "img_warung_kantin_teknik" -> R.drawable.img_warung_kantin_teknik
    else -> R.drawable.img_menu_tanpa_foto
}

/** Pilih foto dari nama menu; nama yang tidak dikenali memakai ilustrasi waktu makannya. */
fun drawableKeyForMeal(title: String, slot: MealSlotType): String = drawableKeyForTitle(title) ?: when (slot) {
    MealSlotType.BREAKFAST -> "img_pengingat_sarapan"
    MealSlotType.LUNCH -> "img_pengingat_siang"
    MealSlotType.DINNER -> "img_pengingat_malam"
    MealSlotType.SNACK -> "img_pengingat_catat"
}

/** Foto yang cocok dengan nama masakan, atau null kalau belum ada fotonya. */
fun drawableKeyForTitle(title: String): String? {
    val t = title.lowercase()
    fun word(w: String) = Regex("\\b$w\\b").containsMatchIn(t)
    return when {
        "ayam bakar" in t -> "img_menu_nasi_ayam_bakar_kangkung"
        "geprek" in t -> "img_menu_ayam_geprek"
        "bubur ayam" in t -> "img_menu_bubur_ayam"
        word("soto") -> "img_menu_soto_ayam"
        "gado" in t -> "img_menu_gado_gado"
        word("mie") -> "img_menu_mie_kuah_telur_sawi"
        "nasi goreng" in t -> "img_menu_nasi_goreng_telur"
        "ikan goreng" in t -> "img_menu_nasi_ikan_goreng_lalapan"
        "semur" in t -> "img_menu_semur_daging"
        "rendang" in t -> "img_menu_ayam_bumbu_rendang"
        "balado" in t -> "img_menu_nasi_telur_balado_sop"
        word("orek") -> "img_menu_nasi_tempe_orek_bayam"
        "tumis bayam" in t -> "img_menu_tumis_bayam_tempe_telur"
        "telur dadar" in t -> "img_menu_telur_dadar_sayur"
        "ceplok" in t -> "img_menu_nasi_telur_ceplok"
        word("sop") -> "img_menu_sayur_sop_ayam"
        "kangkung" in t -> "img_menu_cah_kangkung_bawang"
        else -> null
    }
}

fun MenuDto.toDomain(): MenuItem = MenuItem(
    id = id,
    title = title,
    price = price,
    cookCost = cookCost,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    fiberG = fiberG,
    rating = roundRating(rating),
    reviewCount = reviewCount,
    distanceMeters = distanceMeters,
    prepMinutes = prepMinutes,
    category = category,
    warungId = warungId,
    warungName = warungName,
    openUntil = openUntil,
    badgeLabel = badgeLabel,
    isHemat = isHemat,
    imageRes = resolveDrawableKey(drawableKey),
    tags = tags,
    linkedRecipeId = linkedRecipeId
)

fun WarungDto.toDomain(): WarungItem = WarungItem(
    id = id,
    name = name,
    rating = roundRating(rating),
    reviewCount = reviewCount,
    distanceMeters = distanceMeters,
    walkMinutes = walkMinutes,
    motorMinutes = motorMinutes,
    address = address,
    description = description.ifBlank { address },
    priceRange = priceRange,
    lowestPrice = lowestPrice,
    categories = categories,
    openStatus = openStatus,
    isOpen = isOpen,
    hours = hours.mapNotNull { row -> if (row.size >= 2) row[0] to row[1] else null },
    imageRes = resolveDrawableKey(drawableKey),
    mapXFraction = mapXFraction,
    mapYFraction = mapYFraction,
    menuIds = menuIds
)

fun mealSlotFromApi(value: String): MealSlotType = when (value.uppercase()) {
    "SARAPAN" -> MealSlotType.BREAKFAST
    "MALAM" -> MealSlotType.DINNER
    "CAMILAN" -> MealSlotType.SNACK
    else -> MealSlotType.LUNCH
}

fun MealSlotType.toApi(): String = when (this) {
    MealSlotType.BREAKFAST -> "SARAPAN"
    MealSlotType.LUNCH -> "SIANG"
    MealSlotType.DINNER -> "MALAM"
    MealSlotType.SNACK -> "CAMILAN"
}

fun EatingMode.toApi(): String = if (this == EatingMode.COOK) "MASAK_SENDIRI" else "BELI_JADI"

fun ExpenseDto.toDomain(budget: BudgetSettings = BudgetSettings()): ExpenseItem = ExpenseItem(
    id = id,
    title = title,
    amount = amount,
    mealSlot = mealSlotFromApi(mealSlot),
    mode = if (mode.uppercase() == "MASAK_SENDIRI") EatingMode.COOK else EatingMode.BUY,
    dateLabel = if (spentDate.isBlank()) dateLabel else PangoraDates.relativeLabel(spentDate),
    timeLabel = timeLabel,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    budgetAllocation = budget.allocationFor(mealSlotFromApi(mealSlot)),
    note = note,
    imageRes = resolveDrawableKey(drawableKey),
    date = spentDate,
    isPending = isPending
)

fun RecipeDto.toDomain(): RecipeItem = RecipeItem(
    id = id,
    title = title,
    description = description,
    author = CreatorItem(
        id = author.id,
        name = author.name,
        handle = author.handle,
        initials = author.initials,
        bio = author.bio,
        joinedYear = "",
        recipeCount = 0,
        followerCountLabel = "0",
        recookCount = 0
    ),
    timeAgo = timeAgo.ifBlank { "Baru-baru ini" },
    durationMinutes = durationMinutes,
    costPerPortion = costPerPortion,
    savingsVsBuy = savingsVsBuy,
    difficulty = difficulty,
    portions = portions,
    rating = roundRating(rating),
    reviewCount = reviewCount,
    recookCount = recookCount,
    commentCount = commentCount,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    status = when (status.uppercase()) {
        "PUBLISHED" -> "Terbit"
        "IN_REVIEW" -> "Ditinjau"
        "REJECTED" -> "Revisi"
        else -> "Draf"
    },
    viewsLabel = if (viewsCount >= 1000) "${"%.1f".format(viewsCount / 1000.0).replace('.', ',')}rb" else viewsCount.toString(),
    savesCount = savesCount,
    imageRes = resolveDrawableKey(drawableKey),
    ingredients = ingredients.map { IngredientItem(it.id, it.name, it.amount, it.estimatedPrice, it.group) },
    steps = steps.map { CookingStep(it.number, it.instruction, it.prepSummary, it.timerLabel, it.durationSeconds) },
    photoUrl = coverPhotoUrl,
    viewsCount = viewsCount,
    category = category
)

fun MealPlanDayDto.toDomain(): MealPlanDay = MealPlanDay(
    id = id,
    dayShort = dayShort,
    dateNumber = dateNumber,
    fullDateLabel = fullDateLabel,
    breakfast = breakfast?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) },
    lunch = lunch?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) },
    dinner = dinner?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) },
    date = date
)

fun ShoppingItemDto.toDomain(): ShoppingItem = ShoppingItem(
    id = id,
    name = name,
    qty = qty,
    estimatedPrice = estimatedPrice,
    category = category,
    isChecked = isChecked
)

fun NotificationDto.toDomain(): NotificationEntry = NotificationEntry(
    id = id,
    group = group,
    title = title,
    body = body,
    timeLabel = timeLabel,
    isUnread = isUnread,
    type = type,
    refId = refId
)

fun DetectedIngredientDto.toDomain(): IngredientItem = IngredientItem(
    id = id,
    name = name,
    amount = amount,
    estimatedPrice = estimatedPrice,
    confidencePercent = confidencePercent,
    isManual = isManual
)

fun CommentDto.toDomain(): CommentItem = CommentItem(
    id = id,
    authorName = authorName,
    handle = handle,
    initials = initials,
    timeAgo = timeAgo,
    text = text,
    likes = likes,
    isLiked = isLiked,
    replies = replies.map { it.toDomain() }
)

fun ReviewDto.toDomain(): ReviewItem = ReviewItem(id, userName, initials, rating.coerceIn(1, 5), dateLabel, comment, tags)

fun CreatorDto.toDomain(): CreatorItem = CreatorItem(
    id = id,
    name = name,
    handle = handle.orEmpty(),
    initials = initials,
    bio = bio.orEmpty(),
    joinedYear = joinedYear,
    recipeCount = recipeCount,
    followerCountLabel = followerCountLabel,
    recookCount = recookCount,
    isFollowed = isFollowed
)

fun CollectionDto.toDomain(): CollectionFolder = CollectionFolder(
    id = id,
    name = name,
    recipeCount = recipeIds.size,
    colorHex = 0xFF000000L or (colorHex.removePrefix("#").toLongOrNull(16) ?: 0xD6F2E9L),
    imageRes = resolveDrawableKey(drawableKey),
    recipeIds = recipeIds.toSet()
)

fun AchievementsDto.toDomain(): AchievementSummary = AchievementSummary(
    streakDays = streakDays,
    loggedDates = loggedDates.toSet(),
    challenge = activeChallenge?.let {
        ChallengeProgress(it.title, it.description, it.targetDays, it.budgetCapIdr, it.daysDone, it.spentIdr)
    },
    badges = badges.map {
        AchievementEntry(
            id = it.id,
            title = it.title,
            description = it.description,
            unlocked = it.unlocked,
            progressLabel = it.progressLabel,
            imageRes = if (it.drawableKey.isNullOrBlank()) R.drawable.img_ilustrasi_piala else resolveDrawableKey(it.drawableKey)
        )
    }
)

fun CreatorKpisDto.toDomain(): CreatorStats =
    CreatorStats(totalRecipes, publishedRecipes, inReviewRecipes, totalViews, totalSaves, totalRecooks, followers)

fun CreatorActivityDto.toDomain(): CreatorActivityEntry =
    CreatorActivityEntry(id, title, description, timeAgo, isUnread, isRecook)

/** Rata-rata ulasan ditampilkan satu angka di belakang koma. */
private fun roundRating(value: Double): Double = kotlin.math.round(value * 10) / 10
