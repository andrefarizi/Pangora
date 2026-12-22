package com.pangora.app.data.mapper

import androidx.annotation.DrawableRes
import com.pangora.app.R
import com.pangora.app.core.data.PangoraMockData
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
    "img_warung_bu_sri" -> R.drawable.img_warung_bu_sri
    "img_warung_kantin_teknik" -> R.drawable.img_warung_kantin_teknik
    else -> R.drawable.img_menu_nasi_ayam_bakar_kangkung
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
    rating = rating,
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
    ingredients = PangoraMockData.defaultRecipeIngredients,
    steps = PangoraMockData.defaultSteps
)

fun WarungDto.toDomain(): WarungItem = WarungItem(
    id = id,
    name = name,
    rating = rating,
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
    hours = listOf("Senin – Minggu" to "07.00 – 21.00"),
    imageRes = resolveDrawableKey(drawableKey),
    mapXFraction = mapXFraction,
    mapYFraction = mapYFraction,
    menuIds = menuIds
)

fun ExpenseDto.toDomain(allocation: Int = 10_000): ExpenseItem = ExpenseItem(
    id = id,
    title = title,
    amount = amount,
    mealSlot = when (mealSlot.uppercase()) {
        "SARAPAN" -> MealSlotType.BREAKFAST
        "MALAM" -> MealSlotType.DINNER
        "CAMILAN" -> MealSlotType.SNACK
        else -> MealSlotType.LUNCH
    },
    mode = if (mode.uppercase() == "MASAK_SENDIRI") EatingMode.COOK else EatingMode.BUY,
    dateLabel = dateLabel,
    timeLabel = timeLabel,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    budgetAllocation = allocation,
    note = note,
    imageRes = resolveDrawableKey(drawableKey)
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
        joinedYear = "2024",
        recipeCount = 12,
        followerCountLabel = "1,2rb",
        recookCount = recookCount
    ),
    timeAgo = "Baru-baru ini",
    durationMinutes = durationMinutes,
    costPerPortion = costPerPortion,
    savingsVsBuy = savingsVsBuy,
    difficulty = difficulty,
    portions = portions,
    rating = rating,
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
    viewsLabel = if (viewsCount >= 1000) "${"%.1f".format(viewsCount / 1000.0)}rb" else viewsCount.toString(),
    savesCount = savesCount,
    imageRes = resolveDrawableKey(drawableKey),
    ingredients = if (ingredients.isNotEmpty()) {
        ingredients.map { IngredientItem(it.id, it.name, it.amount, it.estimatedPrice, it.group) }
    } else PangoraMockData.defaultRecipeIngredients,
    steps = if (steps.isNotEmpty()) {
        steps.map { CookingStep(it.number, it.instruction, it.prepSummary, it.timerLabel, it.durationSeconds) }
    } else PangoraMockData.defaultSteps
)

fun MealPlanDayDto.toDomain(): MealPlanDay = MealPlanDay(
    id = id,
    dayShort = dayShort,
    dateNumber = dateNumber,
    fullDateLabel = fullDateLabel,
    breakfast = breakfast?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) },
    lunch = lunch?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) },
    dinner = dinner?.let { PlannedMeal(it.menuId, it.title, it.price, it.calories, it.isDone, resolveDrawableKey(it.drawableKey)) }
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
    type = type
)

fun DetectedIngredientDto.toDomain(): IngredientItem = IngredientItem(
    id = id,
    name = name,
    amount = amount,
    estimatedPrice = estimatedPrice,
    confidencePercent = confidencePercent,
    isManual = isManual
)
